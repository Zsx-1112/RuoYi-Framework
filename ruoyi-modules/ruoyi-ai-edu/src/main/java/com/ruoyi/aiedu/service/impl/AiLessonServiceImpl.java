package com.ruoyi.aiedu.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;

import com.ruoyi.aiedu.constant.AiEduStage;
import com.ruoyi.aiedu.domain.AiLessonDraft;
import com.ruoyi.aiedu.domain.AiLessonRecord;
import com.ruoyi.aiedu.domain.AiQuotaType;
import com.ruoyi.aiedu.domain.dto.AiLessonGenerateDTO;
import com.ruoyi.aiedu.domain.dto.AiLessonUpdateDTO;
import com.ruoyi.aiedu.domain.vo.AiLessonGenerateVO;
import com.ruoyi.aiedu.domain.vo.AiLessonProcessVO;
import com.ruoyi.aiedu.mapper.AiLessonRecordMapper;
import com.ruoyi.aiedu.service.IAiLessonService;
import com.ruoyi.aiedu.util.AiEduUtils;
import com.ruoyi.aiedu.service.IAiQuotaService;
import com.ruoyi.aiedu.service.IAiModelClient;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;

/**
 * AI备课业务服务实现。
 *
 * @author ruoyi
 */
@Service
public class AiLessonServiceImpl implements IAiLessonService {
    private static final Logger log = LoggerFactory.getLogger(AiLessonServiceImpl.class);

    /**
     * 结构化教案的最低内容要求，低于该标准视为模型输出不可用。
     */
    private static final int MIN_OBJECTIVES = 2;
    private static final int MIN_KEY_POINTS = 2;
    private static final int MIN_PROCESS_STEPS = 3;
    private static final int MAX_LIST_SIZE = 6;
    private static final int MAX_PROCESS_STEPS = 8;

    /**
     * 解析失败日志中记录的模型原始返回长度上限。
     */
    private static final int RAW_LOG_LIMIT = 500;

    @Autowired
    private AiLessonRecordMapper lessonRecordMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IAiModelClient aiModelClient;

    @Autowired
    private IAiQuotaService aiQuotaService;

    @Autowired
    private TransactionTemplate transactionTemplate;

    /**
     * 生成教案（非流式）。
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param dto      备课参数
     * @return 教案生成结果视图
     */
    @Override
    public AiLessonGenerateVO generate(Long userId, String username, AiLessonGenerateDTO dto) {
        return generateInternal(userId, username, dto, null);
    }

    /**
     * 流式生成教案，通过回调逐段推送进度和内容。
     * <p>
     * AI 流式调用耗时可达数分钟，不能持有数据库事务；仅入库与扣额度部分放在事务内。
     *
     * @param userId         用户ID
     * @param username       用户名
     * @param dto            备课参数
     * @param streamConsumer 流式事件回调
     * @return 教案生成结果视图
     */
    @Override
    public AiLessonGenerateVO generateStream(Long userId, String username, AiLessonGenerateDTO dto,
                                             Consumer<Map<String, Object>> streamConsumer) {
        return generateInternal(userId, username, dto, streamConsumer);
    }

    /**
     * 教案生成核心逻辑，包含教学目标、重难点、流程、作业、AI 建议的编排。
     */
    private AiLessonGenerateVO generateInternal(Long userId, String username, AiLessonGenerateDTO dto,
                                                Consumer<Map<String, Object>> streamConsumer) {
        checkLessonQuota(userId);
        if (!StringUtils.hasText(dto.getLessonTitle())) {
            throw new ServiceException("课题不能为空");
        }
        String focusText = trim(dto.getFocusText());
        if (!StringUtils.hasText(focusText)) {
            throw new ServiceException("教学目标说明不能为空");
        }

        AiLessonGenerateVO vo = createLessonBase(dto, focusText);
        emitStatus(streamConsumer, "正在生成教案标题");
        emitDelta(streamConsumer, renderHeader(vo));

        // 结构化内容由一次模型调用整体生成；模型不可用或返回不合法时回落到内置模板，并打降级标记。
        emitStatus(streamConsumer, aiModelClient.isAvailable()
                ? "正在调用AI生成教案内容（约需10~30秒）"
                : "AI服务暂不可用，正在使用内置模板生成");
        AiLessonDraft draft = buildDraft(dto, focusText);
        boolean degraded = draft == null;
        int duration = dto.getDuration() == null ? 40 : dto.getDuration();

        emitStatus(streamConsumer, "正在生成教学目标");
        vo.setObjectives(degraded ? buildObjectives(dto) : draft.getObjectives());
        emitDelta(streamConsumer, renderObjectives(vo.getObjectives()));

        emitStatus(streamConsumer, "正在整理重点与难点");
        vo.setKeyPoints(degraded ? buildKeyPoints(dto) : draft.getKeyPoints());
        emitDelta(streamConsumer, renderKeyPoints(vo.getKeyPoints()));

        emitStatus(streamConsumer, "正在规划课堂流程");
        vo.setProcess(degraded ? buildProcess(dto) : draft.getProcess());
        emitDelta(streamConsumer, renderProcess(vo.getProcess()));

        emitStatus(streamConsumer, "正在生成课后任务");
        vo.setHomework(new ArrayList<>());
        appendHomeworkStream(vo, degraded ? buildHomework(dto) : draft.getHomework(), streamConsumer);

        String advice = degraded ? "" : trim(draft.getAdvice());
        if (!StringUtils.hasText(advice)) {
            advice = buildAdviceFallback(dto);
        }
        emitStatus(streamConsumer, degraded ? "正在补充课堂总结建议" : "正在补充AI课堂建议");
        appendAdviceStream(vo, advice, streamConsumer);

        vo.setDegraded(degraded);
        if (degraded) {
            vo.setDegradedReason(aiModelClient.isAvailable()
                    ? "AI返回的教案内容不完整或格式不合法，已使用内置模板补全"
                    : "AI服务当前不可用，本次内容由内置模板生成");
        }

        saveLessonRecord(userId, username, dto, focusText, vo);
        emitStatus(streamConsumer, "教案生成完成");
        return vo;
    }

    /**
     * 调用模型生成教案结构化草稿。
     * <p>
     * 任何失败（服务不可用、返回为空、JSON 不合法、字段不完整）都返回 null，
     * 由调用方回落到内置模板并标记降级，保证接口不会因为模型输出异常而失败。
     *
     * @param dto       备课参数
     * @param focusText 学情说明
     * @return 通过校验的草稿；不可用时返回 null
     */
    private AiLessonDraft buildDraft(AiLessonGenerateDTO dto, String focusText) {
        if (!aiModelClient.isAvailable()) {
            return null;
        }
        String raw = aiModelClient.complete(buildDraftSystemPrompt(dto), buildDraftUserPrompt(dto, focusText), "");
        String payload = extractJsonPayload(raw);
        if (!StringUtils.hasText(payload)) {
            log.warn("教案结构化生成未返回JSON, lessonTitle={} raw={}", trim(dto.getLessonTitle()),
                    truncate(raw, RAW_LOG_LIMIT));
            return null;
        }
        AiLessonDraft draft;
        try {
            draft = objectMapper.readValue(payload, AiLessonDraft.class);
        } catch (Exception ex) {
            log.warn("教案结构化结果解析失败, lessonTitle={} err={} raw={}", trim(dto.getLessonTitle()),
                    ex.getMessage(), truncate(payload, RAW_LOG_LIMIT));
            return null;
        }
        return normalizeDraft(draft, dto.getDuration() == null ? 40 : dto.getDuration());
    }

    /**
     * 校验并归一化模型返回的教案草稿；关键字段缺失时返回 null。
     *
     * @param draft    模型草稿
     * @param duration 课时（分钟）
     * @return 归一化后的草稿；不满足最低要求时返回 null
     */
    private AiLessonDraft normalizeDraft(AiLessonDraft draft, int duration) {
        if (draft == null) {
            return null;
        }
        List<String> objectives = cleanItems(draft.getObjectives(), MAX_LIST_SIZE);
        List<String> keyPoints = cleanItems(draft.getKeyPoints(), MAX_LIST_SIZE);
        List<String> homework = cleanItems(draft.getHomework(), MAX_LIST_SIZE);
        List<AiLessonProcessVO> process = normalizeProcess(draft.getProcess(), duration);
        if (objectives.size() < MIN_OBJECTIVES || keyPoints.size() < MIN_KEY_POINTS
                || homework.isEmpty() || process.size() < MIN_PROCESS_STEPS) {
            return null;
        }
        AiLessonDraft normalized = new AiLessonDraft();
        normalized.setObjectives(objectives);
        normalized.setKeyPoints(keyPoints);
        normalized.setProcess(process);
        normalized.setHomework(homework);
        normalized.setAdvice(trim(draft.getAdvice()));
        return normalized;
    }

    /**
     * 清洗字符串列表：去空白、去序号与列表符号、丢弃空项并限制条数。
     */
    private List<String> cleanItems(List<String> items, int limit) {
        List<String> result = new ArrayList<>();
        if (items == null) {
            return result;
        }
        for (String item : items) {
            String value = trim(item).replaceFirst("^\\s*(?:[-*•]|\\d+[.、)])\\s*", "");
            if (!StringUtils.hasText(value)) {
                continue;
            }
            result.add(value);
            if (result.size() >= limit) {
                break;
            }
        }
        return result;
    }

    /**
     * 归一化课堂流程：丢弃无效环节，并把各环节时长按比例调整到与课时一致。
     */
    private List<AiLessonProcessVO> normalizeProcess(List<AiLessonProcessVO> process, int duration) {
        List<AiLessonProcessVO> steps = new ArrayList<>();
        if (process == null) {
            return steps;
        }
        for (AiLessonProcessVO item : process) {
            if (item == null) {
                continue;
            }
            String stage = trim(item.getStage());
            String detail = trim(item.getDetail());
            if (!StringUtils.hasText(stage) || !StringUtils.hasText(detail)) {
                continue;
            }
            Integer minutes = item.getMinutes();
            steps.add(createProcess(stage, minutes == null || minutes <= 0 ? 1 : Math.min(minutes, duration), detail));
            if (steps.size() >= MAX_PROCESS_STEPS) {
                break;
            }
        }
        rescaleMinutes(steps, duration);
        return steps;
    }

    /**
     * 把各环节时长按比例缩放到课时总数，保证课表时间与课时一致。
     */
    private void rescaleMinutes(List<AiLessonProcessVO> steps, int duration) {
        if (steps.isEmpty()) {
            return;
        }
        int total = 0;
        for (AiLessonProcessVO step : steps) {
            total += step.getMinutes() == null ? 0 : step.getMinutes();
        }
        if (total <= 0) {
            return;
        }
        int allocated = 0;
        for (int i = 0; i < steps.size(); i++) {
            int minutes;
            if (i == steps.size() - 1) {
                minutes = duration - allocated;
            } else {
                minutes = Math.max(1, Math.round(steps.get(i).getMinutes() * (float) duration / total));
            }
            minutes = Math.max(1, minutes);
            steps.get(i).setMinutes(minutes);
            allocated += minutes;
        }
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
     * 创建教案基础视图对象。
     */
    private AiLessonGenerateVO createLessonBase(AiLessonGenerateDTO dto, String focusText) {
        AiLessonGenerateVO vo = new AiLessonGenerateVO();
        vo.setGrade(dto.getGrade());
        vo.setSubject(dto.getSubject());
        vo.setLessonTitle(trim(dto.getLessonTitle()));
        vo.setDuration(dto.getDuration());
        vo.setStyle(dto.getStyle());
        vo.setFocusText(focusText);
        vo.setTitle(dto.getSubject() + "《" + trim(dto.getLessonTitle()) + "》");
        vo.setObjectives(new ArrayList<>());
        vo.setKeyPoints(new ArrayList<>());
        vo.setProcess(new ArrayList<>());
        vo.setHomework(new ArrayList<>());
        return vo;
    }

    /**
     * 保存教案记录到数据库并扣减额度（插入与扣额度放在同一事务内，保证原子性）。
     */
    private void saveLessonRecord(Long userId, String username, AiLessonGenerateDTO dto, String focusText,
                                  AiLessonGenerateVO vo) {
        transactionTemplate.executeWithoutResult(status -> {
            Date now = DateUtils.getNowDate();
            vo.setCreatedAt(DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, now));
            AiLessonRecord record = new AiLessonRecord();
            record.setUserId(userId);
            record.setGrade(dto.getGrade());
            record.setSubject(dto.getSubject());
            record.setLessonTitle(trim(dto.getLessonTitle()));
            record.setDuration(dto.getDuration());
            record.setStyle(dto.getStyle());
            record.setFocusText(focusText);
            record.setResultJson(writeJson(vo));
            record.setCreateBy(username);
            record.setCreateTime(now);
            lessonRecordMapper.insertAiLessonRecord(record);
            consumeLessonQuota(userId, username);
            vo.setRecordId(record.getRecordId());
        });
    }

    /**
     * 校验备课额度。
     */
    private void checkLessonQuota(Long userId) {
        aiQuotaService.assertQuotaAvailable(userId, AiQuotaType.LESSON, "本月备课次数已用完，请升级会员后继续使用");
    }

    /**
     * 消耗一次备课额度。
     */
    private void consumeLessonQuota(Long userId, String username) {
        aiQuotaService.consumeQuota(userId, AiQuotaType.LESSON, username);
    }

    /**
     * 将课后任务添加到教案并逐项推送流式内容。
     */
    private void appendHomeworkStream(AiLessonGenerateVO vo, List<String> homeworkList,
                                      Consumer<Map<String, Object>> streamConsumer) {
        if (homeworkList == null || homeworkList.isEmpty()) {
            return;
        }
        if (vo.getHomework() == null) {
            vo.setHomework(new ArrayList<>());
        }
        if (vo.getHomework().isEmpty()) {
            emitDelta(streamConsumer, "## 课后任务\n");
        }
        for (String item : homeworkList) {
            String homework = trim(item);
            if (!StringUtils.hasText(homework)) {
                continue;
            }
            vo.getHomework().add(homework);
            emitDelta(streamConsumer, vo.getHomework().size() + ". " + homework + "\n");
        }
        emitDelta(streamConsumer, "\n");
    }

    /**
     * 将课堂总结建议追加到课后任务列表并推送流式内容。
     */
    private void appendAdviceStream(AiLessonGenerateVO vo, String advice, Consumer<Map<String, Object>> streamConsumer) {
        if (!StringUtils.hasText(advice)) {
            return;
        }
        if (vo.getHomework() == null) {
            vo.setHomework(new ArrayList<>());
        }
        if (vo.getHomework().isEmpty()) {
            emitDelta(streamConsumer, "## 课后任务\n");
        }
        vo.getHomework().add(advice);
        emitDelta(streamConsumer, vo.getHomework().size() + ". " + advice + "\n\n");
    }

    /**
     * 渲染教案标题头部。
     */
    private String renderHeader(AiLessonGenerateVO vo) {
        return vo.getTitle() + "\n"
                + vo.getGrade() + " · " + vo.getSubject() + " · " + vo.getDuration() + "分钟 · " + vo.getStyle() + "\n\n";
    }

    /**
     * 渲染教学目标为 Markdown。
     */
    private String renderObjectives(List<String> objectives) {
        StringBuilder builder = new StringBuilder("## 教学目标\n");
        for (int i = 0; i < objectives.size(); i++) {
            builder.append(i + 1).append(". ").append(objectives.get(i)).append('\n');
        }
        return builder.append('\n').toString();
    }

    /**
     * 渲染重点与难点为 Markdown。
     */
    private String renderKeyPoints(List<String> keyPoints) {
        StringBuilder builder = new StringBuilder("## 重点与难点\n");
        for (String keyPoint : keyPoints) {
            builder.append("- ").append(keyPoint).append('\n');
        }
        return builder.append('\n').toString();
    }

    /**
     * 渲染课堂流程为 Markdown。
     */
    private String renderProcess(List<AiLessonProcessVO> processList) {
        StringBuilder builder = new StringBuilder("## 课堂流程\n");
        for (int i = 0; i < processList.size(); i++) {
            AiLessonProcessVO item = processList.get(i);
            builder.append(i + 1).append(". ").append(item.getStage()).append("（")
                    .append(item.getMinutes()).append("分钟）：")
                    .append(item.getDetail()).append('\n');
        }
        return builder.append('\n').toString();
    }

    /**
     * 推送状态事件到流式回调。
     */
    private void emitStatus(Consumer<Map<String, Object>> streamConsumer, String message) {
        emitStreamEvent(streamConsumer, "status", "message", message);
    }

    /**
     * 推送增量内容到流式回调。
     */
    private void emitDelta(Consumer<Map<String, Object>> streamConsumer, String content) {
        emitStreamEvent(streamConsumer, "delta", "content", content);
    }

    /**
     * 发送流式事件（status / delta）。
     */
    private void emitStreamEvent(Consumer<Map<String, Object>> streamConsumer, String type, String fieldName,
                                 String value) {
        if (streamConsumer == null || !StringUtils.hasText(value)) {
            return;
        }
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("type", type);
        event.put(fieldName, value);
        streamConsumer.accept(event);
    }

    /**
     * 查询教案详情。
     *
     * @param userId   用户ID
     * @param recordId 记录ID
     * @return 教案视图对象
     * @throws ServiceException 记录不存在或无权限
     */
    @Override
    public AiLessonGenerateVO detail(Long userId, Long recordId) {
        if (recordId == null) {
            throw new ServiceException("备课记录ID不能为空");
        }
        AiLessonRecord record = lessonRecordMapper.selectAiLessonRecordByIdAndUser(recordId, userId);
        if (record == null) {
            throw new ServiceException("备课记录不存在或无权限访问");
        }
        AiLessonGenerateVO vo = readLessonResult(record.getResultJson());
        fillLessonMeta(vo, record);
        return vo;
    }

    // ========== AI-MODIFIED-START ==========
    // 修改时间: 2026-05-29 00:00:00
    // 修改工具: Cursor
    // 修改说明: 新增教案结果更新实现

    /**
     * 更新教案结果（年级、学科、课题、教学目标、流程等）。
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param dto      更新参数
     * @return 更新后的教案视图对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiLessonGenerateVO updateResult(Long userId, String username, AiLessonUpdateDTO dto) {
        AiLessonGenerateVO current = detail(userId, dto.getRecordId());
        current.setGrade(trim(dto.getGrade()));
        current.setSubject(trim(dto.getSubject()));
        current.setLessonTitle(trim(dto.getLessonTitle()));
        current.setDuration(dto.getDuration());
        current.setStyle(trim(dto.getStyle()));
        current.setFocusText(trim(dto.getFocusText()));
        current.setTitle(trim(dto.getTitle()));
        current.setObjectives(dto.getObjectives() == null ? new ArrayList<>() : dto.getObjectives());
        current.setKeyPoints(dto.getKeyPoints() == null ? new ArrayList<>() : dto.getKeyPoints());
        current.setProcess(dto.getProcess() == null ? new ArrayList<>() : dto.getProcess());
        current.setHomework(dto.getHomework() == null ? new ArrayList<>() : dto.getHomework());
        lessonRecordMapper.updateAiLessonRecordResult(dto.getRecordId(), userId, writeJson(current), username,
                DateUtils.getNowDate());
        return detail(userId, dto.getRecordId());
    }
    // ========== AI-MODIFIED-END ==========

    /**
     * 构建教学目标列表（按学段区分模板）。
     */
    private List<String> buildObjectives(AiLessonGenerateDTO dto) {
        if (AiEduStage.fromGrade(dto.getGrade()).isPreschool()) {
            List<String> list = new ArrayList<>();
            list.add("愿意参与\"" + trim(dto.getLessonTitle()) + "\"相关活动，初步建立对该主题的兴趣。");
            list.add("能通过动作、指认或简短表达，说出自己观察或体验到的内容。");
            list.add("在" + trim(dto.getStyle()) + "的活动中乐于与同伴合作，主动表达自己的发现。");
            return list;
        }
        List<String> list = new ArrayList<>();
        list.add("理解并能够口头解释\"" + trim(dto.getLessonTitle()) + "\"的核心概念。");
        list.add("能够结合课堂情境完成练习，形成\"观察-分析-表达\"学习路径。");
        list.add("在" + dto.getStyle() + "课堂中提升合作沟通与问题解决能力。");
        return list;
    }

    /**
     * 构建重点与难点列表（按学段区分）。
     */
    private List<String> buildKeyPoints(AiLessonGenerateDTO dto) {
        String focus = trim(dto.getFocusText());
        String shortFocus = focus.length() <= 36 ? focus : focus.substring(0, 36);
        if (AiEduStage.fromGrade(dto.getGrade()).isPreschool()) {
            return Arrays.asList("活动重点：借助实物、图画或情境引导幼儿感知\"" + trim(dto.getLessonTitle()) + "\"。",
                    "活动难点：把抽象要求转化为可观察、可操作的具体动作。",
                    "学情提示：" + shortFocus);
        }
        return Arrays.asList("教学重点：" + trim(dto.getLessonTitle()) + "概念建构", "教学难点：知识迁移与表达应用",
                "学情提示：" + shortFocus);
    }

    /**
     * 构建课堂流程列表（根据课时动态分配时间，学前段使用活动式流程）。
     */
    private List<AiLessonProcessVO> buildProcess(AiLessonGenerateDTO dto) {
        int duration = dto.getDuration() == null ? 40 : dto.getDuration();
        if (AiEduStage.fromGrade(dto.getGrade()).isPreschool()) {
            int warmUp = Math.max(3, duration / 8);
            int explore = Math.max(8, duration / 2);
            int share = Math.max(5, duration / 4);
            int settle = Math.max(3, duration - warmUp - explore - share);
            List<AiLessonProcessVO> preList = new ArrayList<>();
            preList.add(createProcess("律动热身", warmUp,
                    "用歌曲、动作或手指游戏稳定情绪，把主题\"" + trim(dto.getLessonTitle()) + "\"自然带入活动。"));
            preList.add(createProcess("观察操作", explore,
                    "教师提供实物、图片或游戏情境，幼儿通过看一看、摸一摸、试一试感知活动内容。"));
            preList.add(createProcess("表达交流", share,
                    "教师用简短提问引导幼儿开口表达，鼓励用动作、词语或简单句子分享自己的发现。"));
            preList.add(createProcess("收拾延伸", settle,
                    "师幼共同整理活动材料，并用口头或家长群方式延伸生活场景。"));
            return preList;
        }
        int intro = Math.max(5, duration / 7);
        int build = Math.max(12, duration / 3);
        int practice = Math.max(10, duration / 3);
        int summary = Math.max(5, duration - intro - build - practice);

        List<AiLessonProcessVO> list = new ArrayList<>();
        list.add(createProcess("导入激趣", intro, "通过真实案例引入\"" + trim(dto.getLessonTitle()) + "\"，设置问题激发思考。"));
        list.add(createProcess("新知建构", build, "教师示范与学生操作结合，逐步抽象核心概念并形成板书。"));
        list.add(createProcess("分层练习", practice, "基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。"));
        list.add(createProcess("课堂总结", summary, "学生复述收获，教师梳理结构并布置延伸任务。"));
        return list;
    }

    /**
     * 构建结构化教案的系统提示词（按学段切换人设，并约束只返回 JSON）。
     */
    private String buildDraftSystemPrompt(AiLessonGenerateDTO dto) {
        return AiEduStage.fromGrade(dto.getGrade()).getTeacherRole()
                + "请依据年级、学科、课题、课时与学情设计一份可直接使用的教案。"
                + "只允许返回JSON对象，不要输出Markdown代码块、序号列表或任何解释。";
    }

    /**
     * 构建结构化教案的用户提示词（必须带上年级、学科与学情，避免生成不适龄内容）。
     */
    private String buildDraftUserPrompt(AiLessonGenerateDTO dto, String focusText) {
        AiEduStage stage = AiEduStage.fromGrade(dto.getGrade());
        int duration = dto.getDuration() == null ? 40 : dto.getDuration();
        StringBuilder prompt = new StringBuilder("返回字段固定为：")
                .append("objectives（字符串数组，3~4条教学目标，可观察可评价）；")
                .append("keyPoints（字符串数组，2~4条，须分别写明教学重点与教学难点）；")
                .append("process（对象数组，4~6个课堂环节，每项含stage环节名称、minutes整数分钟数、detail师生具体行动）；")
                .append("homework（字符串数组，2~3条课后任务）；")
                .append("advice（一段可直接照着讲的课堂总结建议）。")
                .append("要求：1) 各环节minutes之和必须等于").append(duration).append("；")
                .append("2) 内容必须结合课题与学情，不得出现“示例”“待补充”等占位表述；")
                .append("3) 语言简洁，教师可直接照此上课。")
                .append("；字段内容中不要使用英文双引号引用词语，需要引用时请使用中文引号“”，以保证JSON格式合法。");
        if (stage.isPreschool()) {
            prompt.append("活动设计需游戏化、口语化，不涉及书写与计算，环节名称使用幼儿能理解的说法。");
        }
        prompt.append("；年级：").append(trim(dto.getGrade()))
                .append("；学科：").append(trim(dto.getSubject()))
                .append("；课题：").append(trim(dto.getLessonTitle()))
                .append("；课时：").append(duration).append("分钟")
                .append("；教学风格：").append(trim(dto.getStyle()))
                .append("；学情与重点说明：").append(focusText);
        return prompt.toString();
    }

    /**
     * 构建课堂总结建议的兜底文案（按学段区分）。
     */
    private String buildAdviceFallback(AiLessonGenerateDTO dto) {
        if (AiEduStage.fromGrade(dto.getGrade()).isPreschool()) {
            return "活动小结：引导幼儿说说今天看到了什么、做了什么，鼓励用动作或简单句子表达，教师回应并补充。";
        }
        return "课堂总结建议：引导学生复述知识要点，并通过一道迁移题完成当堂反馈。";
    }

    /**
     * 构建课后任务列表（按学段区分）。
     */
    private List<String> buildHomework(AiLessonGenerateDTO dto) {
        List<String> list = new ArrayList<>();
        if (AiEduStage.fromGrade(dto.getGrade()).isPreschool()) {
            list.add("在生活中寻找与\"" + trim(dto.getLessonTitle()) + "\"相关的事物，和家长说一说。");
            list.add("请家长协助完成一次简单的手指动作、涂色或亲子游戏，并记录幼儿的反应。");
            list.add("保持良好的作息与卫生习惯，为下次活动准备所需物品。");
            return list;
        }
        list.add("完成课后基础练习并标注疑惑点。");
        list.add("任选一个生活场景，说明\"" + trim(dto.getLessonTitle()) + "\"的应用方式。");
        list.add("预习下节课内容并准备1~2个问题。");
        return list;
    }

    /**
     * 创建单个课堂流程环节。
     */
    private AiLessonProcessVO createProcess(String stage, Integer minutes, String detail) {
        AiLessonProcessVO vo = new AiLessonProcessVO();
        vo.setStage(stage);
        vo.setMinutes(minutes);
        vo.setDetail(detail);
        return vo;
    }

    /**
     * 对象序列化为 JSON。
     */
    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            throw new ServiceException("教案数据序列化失败");
        }
    }

    /**
     * JSON 反序列化为教案视图对象。
     */
    private AiLessonGenerateVO readLessonResult(String json) {
        if (!StringUtils.hasText(json)) {
            return new AiLessonGenerateVO();
        }
        try {
            return objectMapper.readValue(json, AiLessonGenerateVO.class);
        } catch (Exception ex) {
            throw new ServiceException("教案数据解析失败");
        }
    }

    /**
     * 将数据库记录的元信息填充到视图对象中（null 字段用记录值兜底）。
     */
    private void fillLessonMeta(AiLessonGenerateVO vo, AiLessonRecord record) {
        vo.setRecordId(record.getRecordId());
        vo.setGrade(trim(record.getGrade()));
        vo.setSubject(trim(record.getSubject()));
        vo.setLessonTitle(trim(record.getLessonTitle()));
        vo.setDuration(record.getDuration());
        vo.setStyle(trim(record.getStyle()));
        vo.setFocusText(trim(record.getFocusText()));
        vo.setCreatedAt(record.getCreateTime() == null ? ""
                : DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, record.getCreateTime()));
        if (!StringUtils.hasText(vo.getTitle())) {
            vo.setTitle(trim(record.getSubject()) + "《" + trim(record.getLessonTitle()) + "》");
        }
        if (vo.getObjectives() == null) {
            vo.setObjectives(new ArrayList<>());
        }
        if (vo.getKeyPoints() == null) {
            vo.setKeyPoints(new ArrayList<>());
        }
        if (vo.getProcess() == null) {
            vo.setProcess(new ArrayList<>());
        }
        if (vo.getHomework() == null) {
            vo.setHomework(new ArrayList<>());
        }
    }

    private String trim(String value) {
        return AiEduUtils.trim(value);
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
}
