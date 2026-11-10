package com.ruoyi.aiedu.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;
import com.ruoyi.aiedu.constant.AiEduStage;
import com.ruoyi.aiedu.domain.AiEssayRecord;
import com.ruoyi.aiedu.domain.AiEssayRubric;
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
    private static final Logger log = LoggerFactory.getLogger(AiEssayServiceImpl.class);

    private static final int MAX_CONTENT_SCORE = 40;
    private static final int MAX_LANGUAGE_SCORE = 40;
    private static final int MAX_STRUCTURE_SCORE = 20;
    private static final int MAX_PROBLEMS = 6;

    /**
     * 解析失败日志中记录的模型原始返回长度上限。
     */
    private static final int RAW_LOG_LIMIT = 500;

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

        AiEssayResultVO vo = new AiEssayResultVO();
        vo.setName(StringUtils.hasText(dto.getName()) ? trim(dto.getName()) : "未命名学生");
        vo.setGrade(dto.getGrade());
        vo.setType(dto.getType());

        // 分项评分、问题定位与点评由一次模型调用整体给出；模型不可用或输出不合法时回落到规则评分。
        AiEssayRubric rubric = evaluateWithAi(dto, text, stage);
        if (rubric == null) {
            applyHeuristicResult(vo, length, repeatMei, exclamation, sentenceMarks, stage);
            vo.setDegraded(Boolean.TRUE);
            vo.setDegradedReason(aiModelClient.isAvailable()
                    ? "AI返回的评分内容不完整或格式不合法，已使用规则算法评分"
                    : "AI服务当前不可用，本次评分由规则算法生成");
        } else {
            vo.setTotal(rubric.getContent() + rubric.getLanguage() + rubric.getStructure());
            vo.setDetail(buildDetail(rubric.getContent(), rubric.getLanguage(), rubric.getStructure()));
            vo.setProblems(rubric.getProblems() == null || rubric.getProblems().isEmpty()
                    ? heuristicProblems(length, repeatMei, exclamation, sentenceMarks, stage)
                    : rubric.getProblems());
            vo.setHighlights(rubric.getHighlights());
            vo.setSuggestion(rubric.getSuggestion());
            vo.setDegraded(Boolean.FALSE);
        }

        Date now = DateUtils.getNowDate();
        AiEssayRecord record = new AiEssayRecord();
        record.setUserId(userId);
        record.setStudentName(vo.getName());
        record.setGrade(dto.getGrade());
        record.setEssayType(dto.getType());
        record.setEssayText(text);
        record.setTotalScore(vo.getTotal());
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
     * 调用模型对作文做结构化评分（rubric）。
     * <p>
     * 任何失败（服务不可用、返回为空、JSON 不合法、分项缺失）都返回 null，
     * 由调用方回落到规则评分并标记降级。
     *
     * @param dto   批改参数
     * @param text  作文正文
     * @param stage 学段
     * @return 通过校验的评分草稿；不可用时返回 null
     */
    private AiEssayRubric evaluateWithAi(AiEssayCorrectDTO dto, String text, AiEduStage stage) {
        if (!aiModelClient.isAvailable()) {
            return null;
        }
        String raw = aiModelClient.complete(buildRubricSystemPrompt(stage), buildRubricUserPrompt(dto, text, stage), "");
        String payload = extractJsonPayload(raw);
        if (!StringUtils.hasText(payload)) {
            log.warn("作文评分未返回JSON, name={} raw={}", trim(dto.getName()), truncate(raw, RAW_LOG_LIMIT));
            return null;
        }
        AiEssayRubric rubric;
        try {
            rubric = objectMapper.readValue(payload, AiEssayRubric.class);
        } catch (Exception ex) {
            log.warn("作文评分结果解析失败, name={} err={} raw={}", trim(dto.getName()), ex.getMessage(),
                    truncate(payload, RAW_LOG_LIMIT));
            return null;
        }
        return normalizeRubric(rubric);
    }

    /**
     * 校验并归一化评分草稿：分项分数夹到各自的满分区间，点评为空视为无效。
     *
     * @param rubric 模型草稿
     * @return 归一化后的草稿；关键字段缺失时返回 null
     */
    private AiEssayRubric normalizeRubric(AiEssayRubric rubric) {
        if (rubric == null || rubric.getContent() == null || rubric.getLanguage() == null
                || rubric.getStructure() == null) {
            return null;
        }
        String highlights = trim(rubric.getHighlights());
        String suggestion = trim(rubric.getSuggestion());
        if (!StringUtils.hasText(highlights) || !StringUtils.hasText(suggestion)) {
            return null;
        }
        AiEssayRubric normalized = new AiEssayRubric();
        normalized.setContent(clamp(rubric.getContent(), 0, MAX_CONTENT_SCORE));
        normalized.setLanguage(clamp(rubric.getLanguage(), 0, MAX_LANGUAGE_SCORE));
        normalized.setStructure(clamp(rubric.getStructure(), 0, MAX_STRUCTURE_SCORE));
        normalized.setHighlights(highlights);
        normalized.setSuggestion(suggestion);
        normalized.setProblems(normalizeProblems(rubric.getProblems()));
        return normalized;
    }

    /**
     * 清洗模型给出的问题列表，丢弃缺少问题描述的项。
     */
    private List<AiEssayProblemVO> normalizeProblems(List<AiEssayProblemVO> problems) {
        List<AiEssayProblemVO> result = new ArrayList<>();
        if (problems == null) {
            return result;
        }
        for (AiEssayProblemVO item : problems) {
            if (item == null) {
                continue;
            }
            String issue = trim(item.getIssue());
            if (!StringUtils.hasText(issue)) {
                continue;
            }
            String pos = trim(item.getPos());
            String type = trim(item.getType());
            result.add(createProblem(StringUtils.hasText(pos) ? pos : "全文",
                    StringUtils.hasText(type) ? type : "表达优化",
                    issue, trim(item.getFix())));
            if (result.size() >= MAX_PROBLEMS) {
                break;
            }
        }
        return result;
    }

    /**
     * 构建结构化评分的系统提示词。
     */
    private String buildRubricSystemPrompt(AiEduStage stage) {
        String role = stage.isPreschool()
                ? "你是一名幼儿园语言教师，擅长评价幼儿的口语表达与看图说话"
                : "你是一名语文作文老师，擅长按评分量表批改学生作文";
        return role + "。请依据评分量表给作文打分，只返回JSON对象，不要输出Markdown代码块或任何解释。";
    }

    /**
     * 构建结构化评分的用户提示词。
     */
    private String buildRubricUserPrompt(AiEssayCorrectDTO dto, String text, AiEduStage stage) {
        StringBuilder prompt = new StringBuilder("返回字段固定为：")
                .append("content（内容与主题得分，0~").append(MAX_CONTENT_SCORE).append("的整数）、")
                .append("language（语言表达得分，0~").append(MAX_LANGUAGE_SCORE).append("的整数）、")
                .append("structure（结构布局得分，0~").append(MAX_STRUCTURE_SCORE).append("的整数）、")
                .append("highlights（一句亮点表扬，不超过40字）、")
                .append("suggestion（一句总体修改建议，不超过40字）、")
                .append("problems（2~4条问题，每项含pos问题位置、type问题类型、issue问题描述、fix修改建议）。")
                .append("要求：1) 总分=三项之和，须根据实际文本给分，不要一律给满分；")
                .append("2) 每个问题必须指出具体位置并能落到原文；")
                .append("3) 只输出JSON。")
                .append("；字段内容中不要使用英文双引号引用词语，需要引用时请使用中文引号“”，以保证JSON格式合法。");
        if (stage.isPreschool()) {
            prompt.append("评分侧重口语表达的完整性、条理与词汇使用，不评价书写、字数与修辞。");
        }
        prompt.append("；年级：").append(trim(dto.getGrade()))
                .append("；体裁：").append(trim(dto.getType()))
                .append("；作文内容：").append(text);
        return prompt.toString();
    }

    /**
     * 规则评分兜底：按字数、重复词与标点给出分项分数、问题与点评。
     */
    private void applyHeuristicResult(AiEssayResultVO vo, int length, int repeatMei, int exclamation,
                                      int sentenceMarks, AiEduStage stage) {
        int content;
        int language;
        int structure;
        if (stage.isPreschool()) {
            // 学前段（看图说话/口语表达）：不适用“篇幅+修辞”写作标准，也不惩罚感叹号
            content = Math.min(MAX_CONTENT_SCORE, Math.max(26, Math.round(length / 4.0f)));
            language = Math.min(MAX_LANGUAGE_SCORE, Math.max(24, 30 + Math.min(10, sentenceMarks)));
            structure = Math.min(MAX_STRUCTURE_SCORE, Math.max(12, Math.round(length / 12.0f)));
        } else {
            content = Math.min(MAX_CONTENT_SCORE, Math.max(24, Math.round(length / 11.0f)));
            language = Math.min(MAX_LANGUAGE_SCORE,
                    Math.max(22, 34 - repeatMei - Math.max(0, exclamation - 2)));
            structure = Math.min(MAX_STRUCTURE_SCORE, Math.max(12, Math.round(length / 35.0f)));
        }
        vo.setTotal(content + language + structure);
        vo.setDetail(buildDetail(content, language, structure));
        vo.setProblems(heuristicProblems(length, repeatMei, exclamation, sentenceMarks, stage));
        vo.setHighlights(stage.isPreschool()
                ? "小朋友愿意开口表达，能用简单的句子说清楚自己看到的内容。"
                : "文章叙事顺序清晰，情境描写自然，情感表达真挚。");
        vo.setSuggestion(stage.isPreschool()
                ? "可以再试试用短句或“因为……所以……”把过程说得更完整一些。"
                : "建议补充细节描写并减少重复词汇，结尾可增加主题升华。");
    }

    /**
     * 规则发现写作问题（按学段切换规则）。
     */
    private List<AiEssayProblemVO> heuristicProblems(int length, int repeatMei, int exclamation, int sentenceMarks,
                                                     AiEduStage stage) {
        return stage.isPreschool()
                ? buildPreschoolProblems(length, sentenceMarks)
                : buildProblems(length, repeatMei, exclamation);
    }

    /**
     * 从模型返回文本中提取首个完整的 JSON 对象（兼容 Markdown 代码块与前后说明文字）。
     */
    private String extractJsonPayload(String raw) {
        if (!StringUtils.hasText(raw)) {
            return "";
        }
        String text = raw.trim();
        int start = text.indexOf('{');
        if (start < 0) {
            return "";
        }
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        for (int i = start; i < text.length(); i++) {
            char c = text.charAt(i);
            if (inString) {
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }
            if (c == '"') {
                inString = true;
            } else if (c == '{') {
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0) {
                    return text.substring(start, i + 1);
                }
            }
        }
        return "";
    }

    /**
     * 把分数夹到指定区间。
     */
    private int clamp(Integer value, int min, int max) {
        if (value == null) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }

    /**
     * 截断文本，避免解析失败日志中打印超长原文。
     */
    private String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max) + "...(truncated)";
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
