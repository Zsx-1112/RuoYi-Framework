package com.ruoyi.aiedu.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;
import com.ruoyi.aiedu.constant.AiEduStage;
import com.ruoyi.aiedu.domain.AiEssayRecord;
import com.ruoyi.aiedu.domain.AiQuotaType;
import com.ruoyi.aiedu.domain.dto.AiEssayCorrectDTO;
import com.ruoyi.aiedu.domain.dto.AiEssayUpdateDTO;
import com.ruoyi.aiedu.domain.vo.AiEssayDetailVO;
import com.ruoyi.aiedu.domain.vo.AiEssayProblemVO;
import com.ruoyi.aiedu.domain.vo.AiEssayResultVO;
import com.ruoyi.aiedu.mapper.AiEssayRecordMapper;
import com.ruoyi.aiedu.service.IAiEssayService;
import com.ruoyi.aiedu.util.AiEduUtils;
import com.ruoyi.aiedu.service.IAiQuotaService;
import com.ruoyi.aiedu.service.IAiModelClient;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;

/**
 * AI作文批改业务服务实现。
 *
 * @author ruoyi
 */
@Service
public class AiEssayServiceImpl implements IAiEssayService {
    @Autowired
    private AiEssayRecordMapper essayRecordMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IAiModelClient aiModelClient;

    @Autowired
    private IAiQuotaService aiQuotaService;

    @Autowired
    private TransactionTemplate transactionTemplate;

    /**
     * AI 作文批改核心方法，包含评分计算、AI 点评生成、额度扣减。
     * <p>
     * AI 调用耗时长，不能持有数据库事务；仅入库与扣额度部分放在事务内。
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param dto      批改参数（作文内容、名称、年级、类型）
     * @return 批改结果视图对象
     * @throws ServiceException 内容过短或额度不足
     */
    @Override
    public AiEssayResultVO correct(Long userId, String username, AiEssayCorrectDTO dto) {
        String text = trim(dto.getText());
        if (!StringUtils.hasText(text) || text.length() < 50) {
            throw new ServiceException("作文内容过短，请至少输入50字");
        }

        checkEssayQuota(userId);
        int length = text.length();
        int repeatMei = countMatches(text, "美丽");
        int exclamation = countMatches(text, "！");
        AiEduStage stage = AiEduStage.fromGrade(dto.getGrade());
        int sentenceMarks = countMatches(text, "。") + countMatches(text, "？") + countMatches(text, "，");

        int content;
        int language;
        int structure;
        if (stage.isPreschool()) {
            // 学前段（看图说话/口语表达）：不适用“篇幅+修辞”写作标准，也不惩罚感叹号
            content = Math.min(40, Math.max(26, Math.round(length / 4.0f)));
            language = Math.min(40, Math.max(24, 30 + Math.min(10, sentenceMarks)));
            structure = Math.min(20, Math.max(12, Math.round(length / 12.0f)));
        } else {
            content = Math.min(40, Math.max(24, Math.round(length / 11.0f)));
            language = Math.min(40, Math.max(22, 34 - repeatMei - Math.max(0, exclamation - 2)));
            structure = Math.min(20, Math.max(12, Math.round(length / 35.0f)));
        }
        int total = content + language + structure;

        AiEssayResultVO vo = new AiEssayResultVO();
        vo.setName(StringUtils.hasText(dto.getName()) ? trim(dto.getName()) : "未命名学生");
        vo.setGrade(dto.getGrade());
        vo.setType(dto.getType());
        vo.setTotal(total);
        vo.setDetail(buildDetail(content, language, structure));
        vo.setProblems(stage.isPreschool()
                ? buildPreschoolProblems(length, sentenceMarks)
                : buildProblems(length, repeatMei, exclamation));

        String teacherRole = stage.isPreschool()
                ? "你是一名幼儿园语言教师，擅长评价幼儿的口语表达与看图说话"
                : "你是一名语文作文老师";
        String context = "年级：" + trim(dto.getGrade())
                + "；体裁：" + trim(dto.getType())
                + "；内容：" + text;
        String fallbackHighlights = stage.isPreschool()
                ? "小朋友愿意开口表达，能用简单的句子说清楚自己看到的内容。"
                : "文章叙事顺序清晰，情境描写自然，情感表达真挚。";
        String fallbackSuggestion = stage.isPreschool()
                ? "可以再试试用短句或“因为……所以……”把过程说得更完整一些。"
                : "建议补充细节描写并减少重复词汇，结尾可增加主题升华。";
        // 合并为一次调用：此前亮点表扬与修改建议各发一次同步请求，两次 120s 上限的
        // AI 调用会串行占用同一个 Tomcat 工作线程近 4 分钟。
        vo.setHighlights(fallbackHighlights);
        vo.setSuggestion(fallbackSuggestion);
        String advicePrompt = teacherRole + "，请对下面这篇作文给出两句点评："
                + "第一句是亮点表扬，第二句是总体修改建议，每句不超过40字，严格按以下格式输出：\n"
                + "HIGHLIGHT: <亮点表扬>\nSUGGESTION: <总体修改建议>";
        // 降级文案同样按 HIGHLIGHT/SUGGESTION 格式组织，AI 不可用时也能被正确解析
        String fallbackAdvice = "HIGHLIGHT: " + fallbackHighlights + "\nSUGGESTION: " + fallbackSuggestion;
        if (aiModelClient.isAvailable()) {
            String raw = aiModelClient.complete(advicePrompt, context, fallbackAdvice);
            vo.setHighlights(extractLabelledLine(raw, "HIGHLIGHT", fallbackHighlights));
            vo.setSuggestion(extractLabelledLine(raw, "SUGGESTION", fallbackSuggestion));
        }

        Date now = DateUtils.getNowDate();
        AiEssayRecord record = new AiEssayRecord();
        record.setUserId(userId);
        record.setStudentName(vo.getName());
        record.setGrade(dto.getGrade());
        record.setEssayType(dto.getType());
        record.setEssayText(text);
        record.setTotalScore(total);
        record.setResultJson(writeJson(vo));
        record.setCreateBy(username);
        record.setCreateTime(now);
        // 插入与扣额度放在同一事务内，保证原子性
        transactionTemplate.executeWithoutResult(status -> {
            essayRecordMapper.insertAiEssayRecord(record);
            consumeEssayQuota(userId, username);
        });
        vo.setRecordId(record.getRecordId());
        return vo;
    }

    /**
     * 按 {@code KEY: 内容} 形式提取指定标签的单行文本。
     * <p>
     * 兼容中英文冒号与整行前缀，标签不区分大小写；解析不出时返回兜底文案，
     * 保证作文批改结果始终展示可读的点评。
     *
     * @param raw       AI 返回文本
     * @param key       标签名
     * @param fallback  兜底文案
     * @return 标签对应内容
     */
    private String extractLabelledLine(String raw, String key, String fallback) {
        if (raw == null || key == null) {
            return fallback;
        }
        Matcher matcher = Pattern
                .compile("(?im)^\\s*(?:[-*]\\s*)?" + Pattern.quote(key) + "\\s*[:：]\\s*(.+)\\s*$")
                .matcher(raw);
        if (matcher.find()) {
            String value = matcher.group(1).trim();
            if (StringUtils.hasText(value)) {
                return value;
            }
        }
        return fallback;
    }

    /**
     * 查询作文批改详情。
     *
     * @param userId   用户ID
     * @param recordId 记录ID
     * @return 批改结果视图对象
     * @throws ServiceException 记录不存在或无权限
     */
    @Override
    public AiEssayResultVO detail(Long userId, Long recordId) {
        if (recordId == null) {
            throw new ServiceException("作文记录ID不能为空");
        }
        AiEssayRecord record = essayRecordMapper.selectAiEssayRecordByIdAndUser(recordId, userId);
        if (record == null) {
            throw new ServiceException("作文记录不存在或无权限访问");
        }
        AiEssayResultVO vo = readEssayResult(record.getResultJson());
        fillEssayMeta(vo, record);
        return vo;
    }

    /**
     * 更新作文批改结果（名称、年级、类型、分数、点评等）。
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param dto      更新参数
     * @return 更新后的批改结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiEssayResultVO updateResult(Long userId, String username, AiEssayUpdateDTO dto) {
        AiEssayResultVO current = detail(userId, dto.getRecordId());
        current.setName(StringUtils.hasText(dto.getName()) ? trim(dto.getName()) : "未命名学生");
        current.setGrade(trim(dto.getGrade()));
        current.setType(trim(dto.getType()));
        current.setTotal(dto.getTotal());
        current.setDetail(dto.getDetail());
        current.setProblems(dto.getProblems() == null ? new ArrayList<>() : dto.getProblems());
        current.setHighlights(trim(dto.getHighlights()));
        current.setSuggestion(trim(dto.getSuggestion()));
        essayRecordMapper.updateAiEssayRecordResult(dto.getRecordId(), userId, writeJson(current));
        return detail(userId, dto.getRecordId());
    }

    /**
     * 校验作文批改额度是否充足。
     */
    private void checkEssayQuota(Long userId) {
        aiQuotaService.assertQuotaAvailable(userId, AiQuotaType.ESSAY, "本月作文批改次数已用完，请升级会员后继续使用");
    }

    /**
     * 消耗一次作文批改额度。
     */
    private void consumeEssayQuota(Long userId, String username) {
        aiQuotaService.consumeQuota(userId, AiQuotaType.ESSAY, username);
    }

    /**
     * 构建评分详情（内容、语言、结构）。
     */
    private AiEssayDetailVO buildDetail(int content, int language, int structure) {
        AiEssayDetailVO detail = new AiEssayDetailVO();
        detail.setContent(content);
        detail.setLanguage(language);
        detail.setStructure(structure);
        return detail;
    }

    /**
     * 根据作文长度、重复词、感叹号自动发现写作问题。
     */
    private List<AiEssayProblemVO> buildProblems(int length, int repeatMei, int exclamation) {
        List<AiEssayProblemVO> list = new ArrayList<>();
        if (repeatMei > 1) {
            list.add(createProblem("全文", "用词重复", "\"美丽\"重复出现较多，表达略显单一。",
                    "可替换为\"绚丽\"\"明媚\"\"生机盎然\"等近义词。"));
        }
        if (exclamation > 2) {
            list.add(createProblem("情感句", "标点使用", "感叹号使用频繁，语气层次不够自然。",
                    "部分句子建议改为句号或逗号，保持节奏变化。"));
        }
        if (length < 260) {
            list.add(createProblem("整体", "细节不足", "篇幅较短，景物和人物动作描写不够充分。",
                    "可补充颜色、声音、动作和心理感受等细节。"));
        }
        if (list.isEmpty()) {
            list.add(createProblem("整体", "进一步优化", "结构完整，建议继续强化结尾升华。",
                    "结尾可加入主题感悟，使文章立意更突出。"));
        }
        return list;
    }

    /**
     * 根据表达长度与句子数量发现低龄口语表达问题（不适用书写与修辞类要求）。
     */
    private List<AiEssayProblemVO> buildPreschoolProblems(int length, int sentenceMarks) {
        List<AiEssayProblemVO> list = new ArrayList<>();
        if (length < 80) {
            list.add(createProblem("整体", "表达偏短", "说到的内容还比较少，可以再多说一两句。",
                    "引导幼儿按“谁、在哪里、做什么、怎么样”的顺序再说一说。"));
        }
        if (sentenceMarks < 3) {
            list.add(createProblem("表达过程", "句子偏短", "整段话只有少数几个短句，听起来比较零散。",
                    "可以试着用“因为……”“然后……”把两件事连起来说。"));
        }
        if (list.isEmpty()) {
            list.add(createProblem("整体", "进一步提升", "表达比较完整，可以试着说得更有条理。",
                    "鼓励幼儿用“先……接着……最后……”把整个过程讲一遍。"));
        }
        return list;
    }

    /**
     * 创建单个写作问题对象。
     */
    private AiEssayProblemVO createProblem(String pos, String type, String issue, String fix) {
        AiEssayProblemVO problem = new AiEssayProblemVO();
        problem.setPos(pos);
        problem.setType(type);
        problem.setIssue(issue);
        problem.setFix(fix);
        return problem;
    }

    /**
     * 统计字符串中指定子串的出现次数。
     */
    private int countMatches(String text, String token) {
        if (!StringUtils.hasText(text) || !StringUtils.hasText(token)) {
            return 0;
        }
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(token, index)) != -1) {
            count++;
            index += token.length();
        }
        return count;
    }

    /**
     * 对象序列化为 JSON。
     */
    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            throw new ServiceException("作文结果序列化失败");
        }
    }

    /**
     * JSON 反序列化为批改结果对象。
     */
    private AiEssayResultVO readEssayResult(String json) {
        if (!StringUtils.hasText(json)) {
            return new AiEssayResultVO();
        }
        try {
            return objectMapper.readValue(json, AiEssayResultVO.class);
        } catch (Exception ex) {
            throw new ServiceException("作文结果解析失败");
        }
    }

    /**
     * 将数据库记录的元信息填充到视图对象中（null 字段用记录值兜底）。
     */
    private void fillEssayMeta(AiEssayResultVO vo, AiEssayRecord record) {
        vo.setRecordId(record.getRecordId());
        if (!StringUtils.hasText(vo.getName())) {
            vo.setName(StringUtils.hasText(record.getStudentName()) ? trim(record.getStudentName()) : "未命名学生");
        }
        if (!StringUtils.hasText(vo.getGrade())) {
            vo.setGrade(trim(record.getGrade()));
        }
        if (!StringUtils.hasText(vo.getType())) {
            vo.setType(trim(record.getEssayType()));
        }
        if (vo.getTotal() == null) {
            vo.setTotal(record.getTotalScore() == null ? 0 : record.getTotalScore());
        }
        if (vo.getDetail() == null) {
            vo.setDetail(buildDetail(0, 0, 0));
        }
        if (vo.getProblems() == null) {
            vo.setProblems(new ArrayList<>());
        }
        if (vo.getHighlights() == null) {
            vo.setHighlights("");
        }
        if (vo.getSuggestion() == null) {
            vo.setSuggestion("");
        }
    }

    private String trim(String value) {
        return AiEduUtils.trim(value);
    }
}
