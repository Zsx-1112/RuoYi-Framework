package com.ruoyi.aiedu.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;
import com.ruoyi.aiedu.constant.AiEduStage;
import com.ruoyi.aiedu.constant.AiQuestionType;
import com.ruoyi.aiedu.domain.AiQuestionBank;
import com.ruoyi.aiedu.domain.AiQuestionRecord;
import com.ruoyi.aiedu.domain.AiQuotaType;
import com.ruoyi.aiedu.domain.dto.AiQuestionGenerateDTO;
import com.ruoyi.aiedu.domain.dto.AiQuestionRegenerateDTO;
import com.ruoyi.aiedu.domain.dto.AiQuestionSaveBankDTO;
import com.ruoyi.aiedu.domain.dto.AiQuestionUpdateDTO;
import com.ruoyi.aiedu.domain.vo.AiQuestionGenerateVO;
import com.ruoyi.aiedu.domain.vo.AiQuestionItemVO;
import com.ruoyi.aiedu.util.AiEduUtils;
import com.ruoyi.aiedu.mapper.AiQuestionBankMapper;
import com.ruoyi.aiedu.mapper.AiQuestionRecordMapper;
import com.ruoyi.aiedu.service.IAiModelClient;
import com.ruoyi.aiedu.service.IAiQuotaService;
import com.ruoyi.aiedu.service.IAiQuestionService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * AI出题业务服务实现。
 *
 * @author ruoyi
 */
@Service
public class AiQuestionServiceImpl implements IAiQuestionService {
    private static final Logger log = LoggerFactory.getLogger(AiQuestionServiceImpl.class);

    /**
     * 出题提示词的输出格式约束（拼接在学段人设之后）
     */
    private static final String QUESTION_SYSTEM_SUFFIX = "请依据给定年级与学科命题。只允许返回JSON，不要输出Markdown、代码块或解释。";

    /**
     * 引号约束：模型常直接输出 ASCII 直引号引用中文词语，会破坏 JSON 结构，
     * 在源头要求使用中文引号，解析层另有兜底修复。
     */
    private static final String QUESTION_QUOTE_HINT = "；"
            + "字段内容中不要使用英文双引号引用词语，需要引用时请使用中文引号“”，以保证JSON格式合法。";

    private static final int DEFAULT_BANK_PAGE_SIZE = 10;
    private static final int MAX_BANK_PAGE_SIZE = 100;

    /**
     * 中文左右双引号，用于修复模型在中文正文里误用的 ASCII 直引号。
     */
    private static final char CJK_OPEN_QUOTE = '\u201C';
    private static final char CJK_CLOSE_QUOTE = '\u201D';

    /**
     * 解析失败日志中记录的 AI 原始返回长度上限。
     */
    private static final int RAW_LOG_LIMIT = 500;

    @Autowired
    private AiQuestionRecordMapper questionRecordMapper;

    @Autowired
    private AiQuestionBankMapper questionBankMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IAiModelClient aiModelClient;

    @Autowired
    private IAiQuotaService aiQuotaService;

    @Autowired
    private TransactionTemplate transactionTemplate;

    /**
     * AI 生成题目。
     * <p>
     * AI 调用耗时长，不能持有数据库事务；仅入库与扣额度部分放在事务内。
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param dto      出题参数（材料、题型、数量、难度等）
     * @return 出题结果视图
     * @throws ServiceException 材料为空或额度不足
     */
    @Override
    public AiQuestionGenerateVO generate(Long userId, String username, AiQuestionGenerateDTO dto) {
        String source = trim(dto.getSourceText());
        if (!StringUtils.hasText(source)) {
            throw new ServiceException("材料内容不能为空");
        }
        List<String> types = normalizeTypes(dto.getTypes(), dto.getGrade());
        checkQuestionQuota(userId);
        // AI 调用在事务外执行，避免长耗时请求长时间占用数据库连接
        List<AiQuestionItemVO> questions = buildQuestions(dto.getGrade(), dto.getSubject(), source, types,
                dto.getCount(),
                dto.getDifficulty());

        return transactionTemplate.execute(status -> {
            Date now = DateUtils.getNowDate();
            AiQuestionRecord record = new AiQuestionRecord();
            record.setUserId(userId);
            record.setGrade(dto.getGrade());
            record.setSubject(dto.getSubject());
            record.setTitle(trim(dto.getTitle()));
            record.setQuestionCount(dto.getCount());
            record.setDifficulty(dto.getDifficulty());
            record.setTypesJson(writeJson(types));
            record.setSourceText(source);
            record.setResultJson(writeJson(questions));
            record.setCreateBy(username);
            record.setCreateTime(now);
            questionRecordMapper.insertAiQuestionRecord(record);
            consumeQuestionQuota(userId, username);
            AiQuestionGenerateVO vo = new AiQuestionGenerateVO();
            vo.setRecordId(record.getRecordId());
            vo.setGrade(dto.getGrade());
            vo.setSubject(dto.getSubject());
            vo.setTitle(trim(dto.getTitle()));
            vo.setCreatedAt(DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, now));
            vo.setQuestions(questions);
            return vo;
        });
    }

    /**
     * 重新生成指定索引的题目。
     * <p>
     * 重新生成会真实调用模型，因此与首次出题一样校验并消耗一次出题额度；
     * 入库与扣额度放在同一事务内，避免出现「已扣额度但题目未更新」。
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param dto      重新生成参数
     * @return 重新生成后的题目
     */
    @Override
    public AiQuestionItemVO regenerate(Long userId, String username, AiQuestionRegenerateDTO dto) {
        AiQuestionRecord record = questionRecordMapper.selectAiQuestionRecordByIdAndUser(dto.getRecordId(), userId);
        if (record == null) {
            throw new ServiceException("出题记录不存在或无权限访问");
        }
        List<AiQuestionItemVO> items = readQuestionItems(record.getResultJson());
        if (dto.getQuestionIndex() < 0 || dto.getQuestionIndex() >= items.size()) {
            throw new ServiceException("题目序号超出范围");
        }
        checkQuestionQuota(userId);
        List<String> types = readTypes(record.getTypesJson());
        String type = items.get(dto.getQuestionIndex()).getType();
        if (!StringUtils.hasText(type)) {
            type = types.get(dto.getQuestionIndex() % types.size());
        }
        String source = record.getSourceText();
        // AI 调用在事务外执行
        AiQuestionItemVO next = buildQuestionWithAi(record.getGrade(), type, dto.getQuestionIndex(),
                record.getSubject(), source, record.getDifficulty());
        items.set(dto.getQuestionIndex(), next);

        String resultJson = writeJson(items);
        transactionTemplate.executeWithoutResult(status -> {
            questionRecordMapper.updateAiQuestionRecordResult(record.getRecordId(), userId, resultJson, username,
                    DateUtils.getNowDate());
            consumeQuestionQuota(userId, username);
        });
        return next;
    }

    /**
     * 保存出题结果到题库（幂等）。
     * <p>
     * 以「出题记录 + 题号」为唯一标识：已入库的题目更新题目内容，未入库的才新增。
     * 此前每次调用都整份重新插入，重复点击会让题库成倍膨胀，且已引用该题目的作业来源会失效。
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param dto      保存参数
     * @return 保存结果（新增数量、更新数量、题库总量）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> saveBank(Long userId, String username, AiQuestionSaveBankDTO dto) {
        AiQuestionRecord record = questionRecordMapper.selectAiQuestionRecordByIdAndUser(dto.getRecordId(), userId);
        if (record == null) {
            throw new ServiceException("出题记录不存在或无权限访问");
        }
        List<AiQuestionItemVO> questions = readQuestionItems(record.getResultJson());
        if (questions.isEmpty()) {
            throw new ServiceException("当前记录暂无可保存题目");
        }
        Map<Integer, AiQuestionBank> existing = indexByQuestionIndex(
                questionBankMapper.selectByRecordIdAndUserId(record.getRecordId(), userId));
        Date now = DateUtils.getNowDate();
        List<AiQuestionBank> pendingInsert = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            int questionIndex = i + 1;
            String questionJson = writeJson(questions.get(i));
            AiQuestionBank saved = existing.get(questionIndex);
            if (saved != null) {
                questionBankMapper.updateQuestionJsonByBankId(saved.getBankId(), userId, questionJson);
                continue;
            }
            AiQuestionBank bank = new AiQuestionBank();
            bank.setUserId(userId);
            bank.setQuestionRecordId(record.getRecordId());
            bank.setQuestionIndex(questionIndex);
            bank.setQuestionJson(questionJson);
            bank.setCreateBy(username);
            bank.setCreateTime(now);
            pendingInsert.add(bank);
        }
        int updatedCount = questions.size() - pendingInsert.size();
        int savedCount = pendingInsert.isEmpty() ? 0 : questionBankMapper.insertBatch(pendingInsert);
        int bankCount = questionBankMapper.countByUserId(userId);

        Map<String, Object> result = new HashMap<>(6);
        result.put("savedCount", savedCount);
        result.put("updatedCount", updatedCount);
        result.put("bankCount", bankCount);
        return result;
    }

    /**
     * 按题号索引已入库的题库条目；同题号存在历史重复数据时以最早的一条为准。
     */
    private Map<Integer, AiQuestionBank> indexByQuestionIndex(List<AiQuestionBank> bankList) {
        Map<Integer, AiQuestionBank> indexed = new HashMap<>(16);
        if (bankList == null) {
            return indexed;
        }
        for (AiQuestionBank bank : bankList) {
            if (bank.getQuestionIndex() != null && !indexed.containsKey(bank.getQuestionIndex())) {
                indexed.put(bank.getQuestionIndex(), bank);
            }
        }
        return indexed;
    }

    /**
     * 查询用户题库（分页）。
     *
     * @param userId   用户ID
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 题库数据（含题目列表、总数、分页信息）
     */
    @Override
    public Map<String, Object> myBank(Long userId, Integer pageNum, Integer pageSize) {
        int currentPage = normalizePageNum(pageNum);
        int currentPageSize = normalizePageSize(pageSize);
        int total = questionBankMapper.countByUserId(userId);
        int offset = (currentPage - 1) * currentPageSize;
        List<AiQuestionBank> bankList = offset >= total ? new ArrayList<>()
                : questionBankMapper.selectByUserId(userId, offset, currentPageSize);
        List<AiQuestionItemVO> questions = new ArrayList<>();
        Long latestRecordId = null;
        Date latestSaveTime = null;

        for (AiQuestionBank bank : bankList) {
            if (latestRecordId == null) {
                latestRecordId = bank.getQuestionRecordId();
                latestSaveTime = bank.getCreateTime();
            }
            AiQuestionItemVO item = readQuestionItem(bank.getQuestionJson());
            if (item != null) {
                questions.add(normalizeBankItem(item));
            }
        }

        AiQuestionRecord latestRecord = null;
        if (latestRecordId != null) {
            latestRecord = questionRecordMapper.selectAiQuestionRecordByIdAndUser(latestRecordId, userId);
        }

        Map<String, Object> result = new HashMap<>(8);
        result.put("recordId", latestRecordId);
        result.put("grade", latestRecord == null ? "" : trim(latestRecord.getGrade()));
        result.put("subject", latestRecord == null ? "" : trim(latestRecord.getSubject()));
        result.put("title", "我的题库");
        result.put("createdAt", latestSaveTime == null ? ""
                : DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, latestSaveTime));
        result.put("questions", questions);
        result.put("total", total);
        result.put("pageNum", currentPage);
        result.put("pageSize", currentPageSize);
        result.put("bankCount", total);
        return result;
    }

    /**
     * 查询出题记录详情。
     *
     * @param userId   用户ID
     * @param recordId 记录ID
     * @return 出题结果视图
     */
    @Override
    public AiQuestionGenerateVO detail(Long userId, Long recordId) {
        if (recordId == null) {
            throw new ServiceException("出题记录ID不能为空");
        }
        AiQuestionRecord record = questionRecordMapper.selectAiQuestionRecordByIdAndUser(recordId, userId);
        if (record == null) {
            throw new ServiceException("出题记录不存在或无权限访问");
        }
        AiQuestionGenerateVO vo = new AiQuestionGenerateVO();
        vo.setRecordId(record.getRecordId());
        vo.setGrade(trim(record.getGrade()));
        vo.setSubject(trim(record.getSubject()));
        vo.setTitle(trim(record.getTitle()));
        vo.setSourceText(trim(record.getSourceText()));
        vo.setCreatedAt(record.getCreateTime() == null ? ""
                : DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, record.getCreateTime()));
        vo.setQuestions(readQuestionItems(record.getResultJson()));
        return vo;
    }

    /**
     * 更新出题结果（题目列表）。
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param dto      更新参数
     * @return 更新后的出题结果视图
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiQuestionGenerateVO updateResult(Long userId, String username, AiQuestionUpdateDTO dto) {
        detail(userId, dto.getRecordId());
        questionRecordMapper.updateAiQuestionRecordResult(dto.getRecordId(), userId, writeJson(dto.getQuestions()),
                username, DateUtils.getNowDate());
        return detail(userId, dto.getRecordId());
    }

    /**
     * 删除题库中的单道题。
     *
     * @param userId 用户ID
     * @param bankId 题库ID
     */
    @Override
    public void deleteBankItem(Long userId, Long bankId) {
        int rows = questionBankMapper.deleteByBankIdAndUserId(bankId, userId);
        if (rows == 0) {
            throw new ServiceException("题目不存在或无权限删除");
        }
    }

    /**
     * 校验出题额度。
     */
    private void checkQuestionQuota(Long userId) {
        aiQuotaService.assertQuotaAvailable(userId, AiQuotaType.QUESTION, "本月出题次数已用完，请升级会员后继续使用");
    }

    /**
     * 消耗一次出题额度。
     */
    private void consumeQuestionQuota(Long userId, String username) {
        aiQuotaService.consumeQuota(userId, AiQuotaType.QUESTION, username);
    }

    /**
     * 调用 AI 批量生成题目并解析。
     */
    private List<AiQuestionItemVO> buildQuestions(String grade, String subject, String source, List<String> types,
                                                  Integer count, Integer difficulty) {
        int questionCount = count == null ? 10 : count;
        int level = difficulty == null ? 2 : difficulty;
        AiEduStage stage = AiEduStage.fromGrade(grade);

        String systemPrompt = stage.getTeacherRole() + QUESTION_SYSTEM_SUFFIX;
        String userPrompt = buildBatchQuestionPrompt(grade, subject, source, types, questionCount, level, stage);
        List<AiQuestionItemVO> aiQuestions = parseAiQuestionList(
                aiModelClient.complete(systemPrompt, userPrompt, ""));
        return normalizeAiQuestions(aiQuestions, types, questionCount, level);
    }

    /**
     * 调用 AI 单题重新生成。
     */
    private AiQuestionItemVO buildQuestionWithAi(String grade, String type, int index, String subject, String source,
                                                 Integer difficulty) {
        int level = difficulty == null ? 2 : difficulty;
        AiEduStage stage = AiEduStage.fromGrade(grade);
        String systemPrompt = stage.getTeacherRole() + QUESTION_SYSTEM_SUFFIX;
        String userPrompt = buildSingleQuestionPrompt(grade, subject, source, type, level, index, stage);
        AiQuestionItemVO aiQuestion = parseAiQuestion(
                aiModelClient.complete(systemPrompt, userPrompt, ""));
        return normalizeAiQuestion(aiQuestion, type, level);
    }

    /**
     * 归一化 AI 返回的题目列表（校验数量、类型分配）。
     */
    private List<AiQuestionItemVO> normalizeAiQuestions(List<AiQuestionItemVO> aiQuestions, List<String> types,
                                                        int count,
                                                        int difficulty) {
        if (aiQuestions == null || aiQuestions.size() < count) {
            // AI 不可用与"AI 返回了畸形内容"要分开提示：前者重试无意义，后者重试可能成功
            if (!aiModelClient.isAvailable()) {
                throw new ServiceException("AI服务当前不可用，请检查模型配置后重试");
            }
            throw new ServiceException("AI生成题目数量不足，请重试");
        }
        List<AiQuestionItemVO> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String type = types.get(i % types.size());
            list.add(normalizeAiQuestion(aiQuestions.get(i), type, difficulty));
        }
        return list;
    }

    /**
     * 归一化单题（校验内容、选项、答案）。
     */
    private AiQuestionItemVO normalizeAiQuestion(AiQuestionItemVO aiQuestion, String type, int difficulty) {
        if (aiQuestion == null) {
            throw new ServiceException("AI生成题目失败，请重试");
        }
        String content = trim(aiQuestion.getContent());
        if (!StringUtils.hasText(content)) {
            throw new ServiceException("AI生成题目内容为空，请重试");
        }
        AiQuestionItemVO result = new AiQuestionItemVO();
        result.setType(type);
        result.setDifficulty(difficulty);
        result.setContent(content);
        result.setAnalysis(trim(aiQuestion.getAnalysis()));

        if (AiQuestionType.CHOICE.equals(type)) {
            List<String> options = normalizeChoiceOptions(aiQuestion.getOptions());
            if (options.size() != 4) {
                throw new ServiceException("AI生成选择题选项不完整，请重试");
            }
            String answer = normalizeChoiceAnswer(aiQuestion.getAnswer(), options);
            if (!StringUtils.hasText(answer)) {
                throw new ServiceException("AI生成选择题答案无效，请重试");
            }
            result.setOptions(options);
            result.setAnswer(answer);
            return result;
        }
        if (AiQuestionType.JUDGE.equals(type)) {
            String answer = normalizeJudgeAnswer(aiQuestion.getAnswer());
            if (!StringUtils.hasText(answer)) {
                throw new ServiceException("AI生成判断题答案无效，请重试");
            }
            result.setOptions(Arrays.asList("A. 正确", "B. 错误"));
            result.setAnswer(answer);
            return result;
        }

        String answer = trim(aiQuestion.getAnswer());
        if (!StringUtils.hasText(answer)) {
            // 填空题、简答题必须有参考答案；看图题、涂色题、口述题等开放型题型允许没有标准答案，交由教师人工批改
            if (AiQuestionType.isAnswerRequired(type)) {
                throw new ServiceException("AI生成题目答案为空，请重试");
            }
            log.info("题目类型无标准答案，按人工批改处理 type={}", type);
        }
        result.setOptions(new ArrayList<>());
        result.setAnswer(answer);
        return result;
    }

    /**
     * 解析 AI 返回的文本为题目列表。
     */
    private List<AiQuestionItemVO> parseAiQuestionList(String text) {
        if (!StringUtils.hasText(text)) {
            return new ArrayList<>();
        }
        String normalized = normalizeCjkQuotes(trim(text));
        List<String> candidates = scanJsonCandidates(normalized);
        if (candidates.isEmpty()) {
            log.warn("AI出题返回内容中未找到JSON载荷, raw={}", truncate(text, RAW_LOG_LIMIT));
            return new ArrayList<>();
        }
        String firstError = null;
        for (String candidate : candidates) {
            JsonNode root = null;
            String error = null;
            try {
                root = objectMapper.readTree(candidate);
            } catch (Exception e) {
                error = e.getClass().getSimpleName() + ": " + e.getMessage();
                String repaired = escapeControlCharsInStrings(candidate);
                if (!repaired.equals(candidate)) {
                    try {
                        root = objectMapper.readTree(repaired);
                        error = null;
                    } catch (Exception ex) {
                        error = "控制符修复后仍失败, " + error;
                    }
                }
            }
            if (root == null) {
                if (firstError == null) {
                    firstError = error;
                }
                continue;
            }
            List<AiQuestionItemVO> parsed = parseAiQuestionList(root);
            if (!parsed.isEmpty()) {
                return parsed;
            }
            firstError = "JSON可解析但未匹配到题目结构";
        }
        log.warn("解析AI出题结果失败, err={} candidates={} raw={}",
                firstError == null ? "未知原因" : firstError, candidates.size(), truncate(text, RAW_LOG_LIMIT));
        return new ArrayList<>();
    }

    /**
     * 递归解析 JSON 节点为题目列表（支持多种返回格式）。
     */
    private List<AiQuestionItemVO> parseAiQuestionList(JsonNode node) {
        if (node == null || node.isNull()) {
            return new ArrayList<>();
        }
        if (node.isArray()) {
            return objectMapper.convertValue(node, new TypeReference<List<AiQuestionItemVO>>() {
            });
        }
        if (!node.isObject()) {
            return new ArrayList<>();
        }
        JsonNode questions = firstPresent(node, "questions", "items", "list");
        if (questions != null) {
            if (questions.isArray()) {
                return objectMapper.convertValue(questions, new TypeReference<List<AiQuestionItemVO>>() {
                });
            }
            if (isQuestionObject(questions)) {
                return singleQuestionList(questions);
            }
        }
        JsonNode question = firstPresent(node, "question", "data", "result");
        if (question != null) {
            List<AiQuestionItemVO> parsed = parseAiQuestionList(question);
            if (!parsed.isEmpty()) {
                return parsed;
            }
        }
        if (isQuestionObject(node)) {
            return singleQuestionList(node);
        }
        return new ArrayList<>();
    }

    /**
     * 单条题目包装为列表。
     */
    private List<AiQuestionItemVO> singleQuestionList(JsonNode node) {
        List<AiQuestionItemVO> one = new ArrayList<>(1);
        one.add(objectMapper.convertValue(node, AiQuestionItemVO.class));
        return one;
    }

    /**
     * 按优先级查找首个非空子节点。
     */
    private JsonNode firstPresent(JsonNode node, String... names) {
        for (String name : names) {
            JsonNode value = node.get(name);
            if (value != null && !value.isNull()) {
                return value;
            }
        }
        return null;
    }

    /**
     * 判断 JSON 节点是否为题目对象。
     */
    private boolean isQuestionObject(JsonNode node) {
        return node != null && node.isObject()
                && (node.has("content") || node.has("answer") || node.has("analysis") || node.has("options"));
    }

    /**
     * 解析 AI 单题返回文本为题目对象。
     * <p>
     * 复用列表解析链路：{@link #parseAiQuestionList(JsonNode)} 已覆盖
     * “根节点即题目对象”与“根节点包裹单题”两种形态，取首条即可。
     */
    private AiQuestionItemVO parseAiQuestion(String text) {
        if (!StringUtils.hasText(text)) {
            return null;
        }
        List<AiQuestionItemVO> list = parseAiQuestionList(text);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 将中文正文里被误用作词语引用的 ASCII 双引号替换为中文引号。
     * <p>
     * 国产模型常直接输出 {@code "粉红""浅粉"} 这类直引号引用中文词语，而 JSON 规范
     * 要求字符串内的双引号必须转义。未转义时解析器会把字符串提前截断，并在下一个
     * 中文字符处报 “was expecting comma to separate Object entries”。
     * <p>
     * 判定规则：某个双引号属于内容引号，当且仅当其前一个字符为非 ASCII 非空白字符
     * （中文汉字、中文标点、破折号、椭圆号等），或前一个字符本身是内容引号；
     * 同时其后一个非空白字符不能是 JSON 结构终止符（右花括号、右方括号、逗号、冒号）。
     * 后半个条件保证 {@code "answer":"粉红色",} 这类正常闭合引号不会被误改。
     * <p>
     * 归一化为中文引号而非反斜杠转义，是因为正文本身是中文散文，
     * 中文引号既符合排版规范又无需转义。
     *
     * @param text 原始文本
     * @return 归一化后的文本
     */
    private String normalizeCjkQuotes(String text) {
        if (text == null || text.isEmpty() || text.indexOf('"') < 0) {
            return text;
        }
        StringBuilder sb = new StringBuilder(text.length() + 16);
        boolean prevWasContentQuote = false;
        boolean expectOpenQuote = true;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c != '"') {
                sb.append(c);
                prevWasContentQuote = false;
                continue;
            }
            char prev = i > 0 ? text.charAt(i - 1) : 0;
            boolean cjkBefore = prev > 0 && prev > 0x7F && !Character.isWhitespace(prev);
            char next = nextNonWhitespace(text, i + 1);
            boolean nextIsTerminator = next == '}' || next == ']' || next == ',' || next == ':';
            if ((cjkBefore || prevWasContentQuote) && !nextIsTerminator) {
                sb.append(expectOpenQuote ? CJK_OPEN_QUOTE : CJK_CLOSE_QUOTE);
                prevWasContentQuote = true;
                expectOpenQuote = !expectOpenQuote;
            } else {
                sb.append(c);
                prevWasContentQuote = false;
                expectOpenQuote = true;
            }
        }
        return sb.toString();
    }

    /**
     * 查找 from 之后第一个非空白字符，无则返回 0。
     */
    private char nextNonWhitespace(String text, int from) {
        for (int i = from; i < text.length(); i++) {
            char c = text.charAt(i);
            if (!Character.isWhitespace(c)) {
                return c;
            }
        }
        return 0;
    }

    /**
     * 扫描文本中所有顶层 JSON 值候选（对象或数组）。
     * <p>
     * 采用括号配对而非 lastIndexOf 截取，因此能正确处理字符串字面量内的右花括号、
     * 右方括号、双引号转义以及嵌套结构；模型分批输出多个 JSON 块时也能逐个返回候选，
     * 而不会被首尾拼接成一个非法串。
     *
     * @param text 已归一化的文本
     * @return 候选 JSON 载荷列表，按出现顺序
     */
    private List<String> scanJsonCandidates(String text) {
        List<String> candidates = new ArrayList<>();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c != '{' && c != '[') {
                continue;
            }
            int end = matchBracket(text, i);
            if (end > i) {
                candidates.add(text.substring(i, end + 1));
                // 跳过已匹配块内部，避免嵌套结构产生重复候选
                i = end;
            }
        }
        return candidates;
    }

    /**
     * 从 start 处做括号配对扫描，返回闭合括号下标，未闭合返回 -1。
     */
    private int matchBracket(String text, int start) {
        char open = text.charAt(start);
        char close = open == '{' ? '}' : ']';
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
            } else if (c == open) {
                depth++;
            } else if (c == close) {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
        }
        return -1;
    }

    /**
     * 转义 JSON 字符串字面量内的裸控制字符（换行、制表符、回车）。
     * <p>
     * 裸控制字符在 JSON 字符串中本就非法，模型多行输出时偶有未转义的情况，
     * 此处转换无歧义。仅作为 readTree 失败后的兜底。
     */
    private String escapeControlCharsInStrings(String json) {
        StringBuilder sb = new StringBuilder(json.length() + 16);
        boolean inString = false;
        boolean escaped = false;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (inString) {
                if (escaped) {
                    escaped = false;
                    sb.append(c);
                } else if (c == '\\') {
                    escaped = true;
                    sb.append(c);
                } else if (c == '"') {
                    inString = false;
                    sb.append(c);
                } else if (c == '\n') {
                    sb.append("\\n");
                } else if (c == '\r') {
                    sb.append("\\r");
                } else if (c == '\t') {
                    sb.append("\\t");
                } else {
                    sb.append(c);
                }
                continue;
            }
            if (c == '"') {
                inString = true;
            }
            sb.append(c);
        }
        return sb.toString();
    }

    /**
     * 归一化选择题选项（去除前缀，统一为 A./B./C./D. 格式）。
     */
    private List<String> normalizeChoiceOptions(List<String> options) {
        if (options == null || options.isEmpty()) {
            return new ArrayList<>();
        }
        List<String> cleaned = new ArrayList<>();
        for (String option : options) {
            if (cleaned.size() >= 4) {
                break;
            }
            String value = trim(option);
            if (!StringUtils.hasText(value)) {
                continue;
            }
            cleaned.add(value.replaceFirst("^[A-Da-d][\\.、：:\\s]*", ""));
        }
        List<String> result = new ArrayList<>();
        for (int i = 0; i < cleaned.size(); i++) {
            result.add(optionLetter(i) + ". " + cleaned.get(i));
        }
        return result;
    }

    /**
     * 归一化选择题答案（支持字母和文本匹配）。
     */
    private String normalizeChoiceAnswer(String answer, List<String> options) {
        String letter = extractOptionLetter(answer);
        if ("A".equals(letter) || "B".equals(letter) || "C".equals(letter) || "D".equals(letter)) {
            return letter;
        }
        String answerText = trim(answer);
        if (StringUtils.hasText(answerText) && options != null) {
            for (int i = 0; i < options.size(); i++) {
                String optionText = trim(options.get(i)).replaceFirst("^[A-Da-d][\\.、：:\\s]*", "");
                if (answerText.equals(optionText)) {
                    return optionLetter(i);
                }
            }
        }
        return "";
    }

    /**
     * 归一化判断题答案。
     */
    private String normalizeJudgeAnswer(String answer) {
        String letter = extractOptionLetter(answer);
        if ("A".equals(letter) || "B".equals(letter)) {
            return letter;
        }
        return "";
    }

    /**
     * 从答案文本中提取选项字母。
     */
    private String extractOptionLetter(String answer) {
        String value = trim(answer).toUpperCase();
        if (!StringUtils.hasText(value)) {
            return "";
        }
        char first = value.charAt(0);
        if (first >= 'A' && first <= 'D') {
            return String.valueOf(first);
        }
        if (value.contains("正确") || value.startsWith("对") || "TRUE".equals(value) || "T".equals(value)) {
            return "A";
        }
        if (value.contains("错误") || value.startsWith("错") || "FALSE".equals(value) || "F".equals(value)) {
            return "B";
        }
        return "";
    }

    /**
     * 索引转选项字母（0 → A）。
     */
    private String optionLetter(int index) {
        return String.valueOf((char) ('A' + index));
    }

    /**
     * 构建批量出题的 prompt。
     *
     * @param stage 学段，用于给出该学段的额外命题要求
     */
    private String buildBatchQuestionPrompt(String grade, String subject, String source, List<String> types, int count,
                                            int difficulty, AiEduStage stage) {
        return "请基于以下教学信息生成题目。仅返回JSON数组。"
                + "要求：1) 数组长度必须为" + count
                + "。2) 每个元素字段固定为type,difficulty,content,options,answer,analysis。"
                + "3) type只能从" + String.join("、", types)
                + "中选择，按给定顺序循环分配。"
                + "4) 选择题options需4项，answer只能是A/B/C/D。"
                + "5) 判断题options固定为[A. 正确,B. 错误]，answer只能是A/B。"
                + "6) 其余题型options一律返回空数组；answer给出参考答案或参考话术，确实没有标准答案的题型（如涂色题）answer可返回空字符串。"
                + "7) difficulty统一返回" + difficulty + "，对应难度为" + difficultyLabel(difficulty, stage) + "。"
                + "8) analysis不超过60字。"
                + QUESTION_QUOTE_HINT
                + stageExtraRequirement(stage)
                + "年级：" + trim(grade)
                + "；学科：" + trim(subject)
                + "；材料：" + source;
    }

    /**
     * 构建单题重新生成的 prompt。
     */
    private String buildSingleQuestionPrompt(String grade, String subject, String source, String type, int difficulty,
                                             int index, AiEduStage stage) {
        return "请重新生成1道题，只返回JSON对象，字段为type,difficulty,content,options,answer,analysis。"
                + "题型限定为" + type + "；题号为第" + (index + 1) + "题。"
                + "若为选择题，options需4项，answer只能A/B/C/D。"
                + "若为判断题，options固定为[A. 正确,B. 错误]，answer只能A/B。"
                + "若为其他题型，options返回空数组；answer给出参考答案或参考话术，没有标准答案的题型answer可返回空字符串。"
                + "difficulty返回" + difficulty + "，对应难度" + difficultyLabel(difficulty, stage) + "。"
                + QUESTION_QUOTE_HINT
                + stageExtraRequirement(stage)
                + "年级：" + trim(grade)
                + "；学科：" + trim(subject)
                + "；材料：" + source;
    }

    /**
     * 学段补充要求（学前学段需额外强调游戏化与可操作性）。
     */
    private String stageExtraRequirement(AiEduStage stage) {
        if (stage == AiEduStage.PRE) {
            return "题目要求：题干文字简短、口语化，可在5~8分钟内由教师带领幼儿完成；"
                    + "不要考查书写与计算；分析说明教师可用的引导方式。"
                    + "；";
        }
        return "";
    }

    /**
     * 难度等级转中文标签（低龄学段避免使用“拔高”等应试化表述）。
     */
    private String difficultyLabel(int difficulty, AiEduStage stage) {
        if (difficulty <= 1) {
            return "基础";
        }
        if (difficulty >= 3) {
            return stage.isPreschool() ? "拓展活动" : "拔高";
        }
        return stage.isPreschool() ? "常规活动" : "进阶";
    }

    /**
     * 归一化题型列表（默认为该学段的常用题型）。
     */
    private List<String> normalizeTypes(List<String> types, String grade) {
        List<String> result = new ArrayList<>();
        if (types != null) {
            for (String type : types) {
                if (StringUtils.hasText(type)) {
                    result.add(trim(type));
                }
            }
        }
        if (result.isEmpty()) {
            result.addAll(AiEduStage.fromGrade(grade).getDefaultQuestionTypes());
        }
        return result;
    }

    /**
     * 从 JSON 读取题目列表。
     */
    private List<AiQuestionItemVO> readQuestionItems(String json) {
        if (!StringUtils.hasText(json)) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<AiQuestionItemVO>>() {
            });
        } catch (Exception ex) {
            throw new ServiceException("题目数据解析失败");
        }
    }

    /**
     * 从 JSON 读取单条题目。
     */
    private AiQuestionItemVO readQuestionItem(String json) {
        if (!StringUtils.hasText(json)) {
            return null;
        }
        try {
            return objectMapper.readValue(json, AiQuestionItemVO.class);
        } catch (Exception ex) {
            // 解析失败会导致该行被丢弃，必须留痕，否则题库数据缺失无从排查
            log.warn("题库题目解析失败, 该条记录将被跳过 errType={} msg={} json={}",
                    ex.getClass().getName(), ex.getMessage(), json);
            return null;
        }
    }

    /**
     * 题库题目归一化处理。
     */
    private AiQuestionItemVO normalizeBankItem(AiQuestionItemVO item) {
        AiQuestionItemVO result = new AiQuestionItemVO();
        result.setType(StringUtils.hasText(item.getType()) ? trim(item.getType()) : AiQuestionType.CHOICE);
        result.setDifficulty(item.getDifficulty() == null ? 1 : item.getDifficulty());
        result.setContent(StringUtils.hasText(item.getContent()) ? trim(item.getContent()) : "-");
        result.setAnswer(trim(item.getAnswer()));
        result.setAnalysis(trim(item.getAnalysis()));
        result.setOptions(item.getOptions() == null ? new ArrayList<>() : item.getOptions());
        return result;
    }

    /**
     * 归一化页码。
     */
    private int normalizePageNum(Integer pageNum) {
        if (pageNum == null || pageNum < 1) {
            return 1;
        }
        return pageNum;
    }

    /**
     * 归一化每页条数。
     */
    private int normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return DEFAULT_BANK_PAGE_SIZE;
        }
        return Math.min(pageSize, MAX_BANK_PAGE_SIZE);
    }

    /**
     * 从 JSON 读取题型列表。
     */
    private List<String> readTypes(String json) {
        if (!StringUtils.hasText(json)) {
            return new ArrayList<>(AiEduStage.PRIMARY.getDefaultQuestionTypes());
        }
        try {
            List<String> list = objectMapper.readValue(json, new TypeReference<List<String>>() {
            });
            return normalizeTypes(list, null);
        } catch (Exception ex) {
            log.warn("题型列表解析失败, 回退为默认题型 errType={} msg={} json={}",
                    ex.getClass().getName(), ex.getMessage(), json);
            return new ArrayList<>(AiEduStage.PRIMARY.getDefaultQuestionTypes());
        }
    }

    /**
     * 对象序列化为 JSON。
     */
    private String writeJson(Object value) {
        return AiEduUtils.writeJson(objectMapper, value);
    }

    /**
     * 安全去除前后空格。
     */
    private String trim(String text) {
        return AiEduUtils.trim(text);
    }

    /**
     * 截断文本，避免解析失败日志中打印超长原文。
     *
     * @param text 原始文本
     * @param max  最大长度
     * @return 截断后的文本
     */
    private String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max) + "...(truncated)";
    }
}
