package com.ruoyi.aiedu.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.github.pagehelper.Page;
import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiSchedule;
import com.ruoyi.aiedu.domain.vo.AiScheduleVO;
import com.ruoyi.aiedu.domain.vo.AiTimetableVO;
import com.ruoyi.aiedu.es.domain.AiScheduleEs;
import com.ruoyi.aiedu.es.repository.AiScheduleEsRepository;
import com.ruoyi.aiedu.exception.AiEduErrorCode;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.PageUtils;
import com.ruoyi.common.core.web.page.PageDomain;
import com.ruoyi.common.core.web.page.TableSupport;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassSessionMapper;
import com.ruoyi.aiedu.mapper.AiScheduleMapper;
import com.ruoyi.aiedu.service.IAiClassSessionService;
import com.ruoyi.aiedu.service.IAiScheduleService;

@Service
public class AiScheduleServiceImpl implements IAiScheduleService {

    private static final Logger log = LoggerFactory.getLogger(AiScheduleServiceImpl.class);

    /** ES 写入失败后的读降级窗口：此时间内的读请求直接走数据库，避免读到滞后数据 */
    private static final long ES_DEGRADE_MILLIS = 60_000L;

    /** 排课状态：正常（对应 DDL status DEFAULT '1'） */
    private static final String SCHEDULE_STATUS_ACTIVE = "1";

    /** 排课重复类型：每周（对应 DDL repeat_type DEFAULT 'WEEKLY'） */
    private static final String SCHEDULE_REPEAT_WEEKLY = "WEEKLY";

    /**
     * ES 索引存在性缓存（null 表示未知）。
     * 索引存在性在服务生命周期内几乎不变，缓存后可省掉每次列表请求的一次 ES 往返。
     */
    private volatile Boolean scheduleIndexExists;

    /**
     * ES 读降级截止时间（毫秒时间戳）。ES 写入失败期间读请求直接走数据库，
     * 否则会持续读到「事务已提交但 ES 未更新」的滞后数据。
     */
    private volatile long esFallbackUntil = 0L;

    private final AiScheduleMapper scheduleMapper;

    private final AiClassMapper classMapper;

    private final AiClassSessionMapper sessionMapper;

    private final IAiClassSessionService sessionService;

    private final AiScheduleEsRepository scheduleEsRepository;

    private final ElasticsearchOperations elasticsearchOperations;

    public AiScheduleServiceImpl(AiScheduleMapper scheduleMapper,
                                 AiClassMapper classMapper,
                                 AiClassSessionMapper sessionMapper,
                                 IAiClassSessionService sessionService,
                                 AiScheduleEsRepository scheduleEsRepository,
                                 ElasticsearchOperations elasticsearchOperations) {
        this.scheduleMapper = scheduleMapper;
        this.classMapper = classMapper;
        this.sessionMapper = sessionMapper;
        this.sessionService = sessionService;
        this.scheduleEsRepository = scheduleEsRepository;
        this.elasticsearchOperations = elasticsearchOperations;
    }

    /**
     * 根据课程安排ID查询课程安排。
     *
     * @param scheduleId 课程安排ID
     * @return 课程安排视图对象
     */
    @Override
    public AiScheduleVO selectScheduleById(Long scheduleId) {
        Long currentUserId = requireCurrentUserId();
        AiScheduleVO schedule = scheduleMapper.selectScheduleById(scheduleId);
        if (schedule == null || !isAdmin(currentUserId) && !currentUserId.equals(schedule.getTeacherUserId())) {
            throw new ServiceException(AiEduErrorCode.SCHEDULE_NOT_FOUND.getMessage());
        }
        return schedule;
    }

    /**
     * 查询课程安排列表，优先从ES查询，未命中则查数据库并同步到ES。
     *
     * @param schedule 查询条件
     * @return 课程安排视图对象列表
     */
    @Override
    public List<AiScheduleVO> selectScheduleList(AiSchedule schedule) {
        Long currentUserId = requireCurrentUserId();
        if (!isAdmin(currentUserId)) {
            schedule.setTeacherUserId(currentUserId);
        }
        PageDomain pageDomain = TableSupport.getPageDomain();
        // 1. 先从ES查询（自带分页与 total，无需 PageHelper）
        List<AiScheduleVO> esResult = searchFromEs(schedule, pageDomain);
        if (esResult != null) {
            // startPage() 已把 PageHelper 的线程变量装好，但 ES 分支不会执行任何 MyBatis
            // 语句去消费它；若不清理，该线程下一条 SQL 会被莫名的分页条件截断。
            PageUtils.clearPage();
            log.info("从ES查询到{}条课程安排", esResult.size());
            return esResult;
        }

        // 2. ES没查到，从数据库查询
        List<AiScheduleVO> dbResult = scheduleMapper.selectScheduleList(schedule);
        log.info("从数据库查询到{}条课程安排", dbResult.size());

        // 3. 查询完同步到ES
        if (!dbResult.isEmpty()) {
            syncToEsAsync(dbResult);
        }

        return dbResult;
    }

    /**
     * 从ES查询课程安排，支持按班级、教师、学期等条件动态查询。
     * <p>
     * 返回的 {@link Page} 携带 ES 的真实 totalHits，使分页总数正确；
     * 未命中或查询失败返回 null，由调用方走数据库。
     *
     * @param schedule    查询条件
     * @param pageDomain  分页请求
     * @return 课程安排视图对象分页列表，未命中或失败返回 null
     */
    private List<AiScheduleVO> searchFromEs(AiSchedule schedule, PageDomain pageDomain) {
        try {
            // 索引存在性走本地缓存，避免每次列表请求都向 ES 发一次 exists 请求；
            // ES 写入失败后的降级窗口内也直接放弃 ES，改由数据库兜底。
            if (System.currentTimeMillis() < esFallbackUntil || !scheduleIndexExists()) {
                return null;
            }

            Criteria criteria = new Criteria();

            // 动态构建查询条件
            if (schedule.getClassId() != null) {
                criteria = criteria.and("classId").is(schedule.getClassId());
            }
            if (schedule.getTeacherUserId() != null) {
                criteria = criteria.and("teacherUserId").is(schedule.getTeacherUserId());
            }
            if (schedule.getSemesterId() != null) {
                criteria = criteria.and("semesterId").is(schedule.getSemesterId());
            }
            if (schedule.getSubject() != null && !schedule.getSubject().isEmpty()) {
                criteria = criteria.and("subject").matches(schedule.getSubject());
            }
            if (schedule.getWeekday() != null) {
                criteria = criteria.and("weekday").is(schedule.getWeekday());
            }
            if (schedule.getStatus() != null && !schedule.getStatus().isEmpty()) {
                criteria = criteria.and("status").is(schedule.getStatus());
            }

            // 必须显式带 Pageable：否则 spring-data-elasticsearch 使用默认页大小 10，
            // 无论前端请求多少 pageSize 都只返回 10 条，且静默无任何报错。
            int pageNum = pageDomain.getPageNum() == null ? 1 : pageDomain.getPageNum();
            int pageSize = pageDomain.getPageSize() == null ? 10 : pageDomain.getPageSize();
            CriteriaQuery query = new CriteriaQuery(
                    criteria, PageRequest.of(Math.max(pageNum - 1, 0), Math.max(pageSize, 1)));
            SearchHits<AiScheduleEs> searchHits = elasticsearchOperations.search(
                    query, AiScheduleEs.class);

            if (searchHits.isEmpty()) {
                return null;
            }

            long total = searchHits.getTotalHits();
            Page<AiScheduleVO> page = new Page<>(Math.max(pageNum, 1), Math.max(pageSize, 1));
            page.setTotal(total);
            searchHits.getSearchHits().stream()
                    .map(hit -> convertEsToVo(hit.getContent()))
                    .forEach(page::add);
            return page;
        } catch (Exception e) {
            log.warn("ES查询课程安排失败，将从数据库查询: {}", e.getMessage());
            // 索引可能已被外部删除或 ES 暂时不可用，重置缓存以便下次重新探测
            scheduleIndexExists = null;
            return null;
        }
    }

    /**
     * 异步同步数据到ES，确保索引存在后批量保存。
     *
     * @param voList 课程安排视图对象列表
     */
    private void syncToEsAsync(List<AiScheduleVO> voList) {
        try {
            // 确保索引存在
            ensureIndexExists();

            List<AiScheduleEs> esDocs = voList.stream()
                    .map(this::convertVoToEs)
                    .collect(Collectors.toList());

            scheduleEsRepository.saveAll(esDocs);
            log.info("同步{}条课程安排到ES成功", esDocs.size());
        } catch (Exception e) {
            log.error("同步课程安排到ES失败: {}", e.getMessage(), e);
            markEsWriteFailed("syncToEsAsync");
        }
    }

    /**
     * 记录一次 ES 写入失败：短期读降级 + 重置索引存在性缓存。
     * <p>
     * 此前各同步入口把异常 catch 后仅打日志，DB 事务已提交而 ES 未更新，
     * 读路径却继续优先 ES，导致永久滞后；且 scheduleIndexExists 从不回置。
     */
    private void markEsWriteFailed(String operation) {
        esFallbackUntil = System.currentTimeMillis() + ES_DEGRADE_MILLIS;
        scheduleIndexExists = null;
        log.warn("ES写入失败({})，{}ms内课程安排查询改走数据库", operation, ES_DEGRADE_MILLIS);
    }

    /**
     * 索引是否已确认存在。命中缓存时不发网络请求；探测失败不写缓存，下次继续重试。
     *
     * @return true 表示索引存在（或按不存在处理）
     */
    private boolean scheduleIndexExists() {
        Boolean cached = scheduleIndexExists;
        if (cached != null) {
            return cached;
        }
        try {
            boolean exists = elasticsearchOperations.indexOps(AiScheduleEs.class).exists();
            scheduleIndexExists = exists;
            return exists;
        } catch (Exception e) {
            log.warn("检查ES索引存在性失败，本次跳过ES查询: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 确保ES索引存在，不存在则创建；已确认存在时直接跳过探测。
     */
    private void ensureIndexExists() {
        if (Boolean.TRUE.equals(scheduleIndexExists)) {
            return;
        }
        try {
            IndexOperations indexOps = elasticsearchOperations.indexOps(AiScheduleEs.class);
            if (indexOps.exists()) {
                scheduleIndexExists = true;
            } else {
                indexOps.create();
                scheduleIndexExists = true;
                log.info("已创建ES索引: {}", AiScheduleEs.class.getSimpleName());
            }
        } catch (Exception e) {
            log.error("创建ES索引失败: {}", e.getMessage(), e);
        }
    }

    /**
     * ES文档转VO。
     *
     * @param es ES文档对象
     * @return 课程安排视图对象
     */
    private AiScheduleVO convertEsToVo(AiScheduleEs es) {
        AiScheduleVO vo = new AiScheduleVO();
        vo.setScheduleId(es.getScheduleId());
        vo.setClassId(es.getClassId());
        vo.setSemesterId(es.getSemesterId());
        vo.setTeacherUserId(es.getTeacherUserId());
        vo.setSubject(es.getSubject());
        vo.setWeekday(es.getWeekday());
        vo.setLessonSlot(es.getLessonSlot());
        vo.setStartTime(es.getStartTime());
        vo.setEndTime(es.getEndTime());
        vo.setLocation(es.getLocation());
        vo.setRepeatType(es.getRepeatType());
        vo.setStatus(es.getStatus());
        vo.setCreateBy(es.getCreateBy());
        vo.setCreateTime(es.getCreateTime());
        vo.setUpdateBy(es.getUpdateBy());
        vo.setUpdateTime(es.getUpdateTime());
        vo.setClassName(es.getClassName());
        vo.setTeacherName(es.getTeacherName());
        vo.setSemesterName(es.getSemesterName());
        return vo;
    }

    /**
     * VO转ES文档。
     *
     * @param vo 课程安排视图对象
     * @return ES文档对象
     */
    private AiScheduleEs convertVoToEs(AiScheduleVO vo) {
        AiScheduleEs es = new AiScheduleEs();
        es.setScheduleId(vo.getScheduleId());
        es.setClassId(vo.getClassId());
        es.setSemesterId(vo.getSemesterId());
        es.setTeacherUserId(vo.getTeacherUserId());
        es.setSubject(vo.getSubject());
        es.setWeekday(vo.getWeekday());
        es.setLessonSlot(vo.getLessonSlot());
        es.setStartTime(vo.getStartTime());
        es.setEndTime(vo.getEndTime());
        es.setLocation(vo.getLocation());
        es.setRepeatType(vo.getRepeatType());
        es.setStatus(vo.getStatus());
        es.setCreateBy(vo.getCreateBy());
        es.setCreateTime(vo.getCreateTime());
        es.setUpdateBy(vo.getUpdateBy());
        es.setUpdateTime(vo.getUpdateTime());
        es.setClassName(vo.getClassName());
        es.setTeacherName(vo.getTeacherName());
        es.setSemesterName(vo.getSemesterName());
        return es;
    }

    /**
     * 按班级查询课程表。
     *
     * @param classId 班级ID
     * @return 课程表视图对象列表
     */
    @Override
    public List<AiTimetableVO> selectTimetableByClass(Long classId) {
        requireClassTeacher(requireCurrentUserId(), classId);
        List<AiScheduleVO> schedules = scheduleMapper.selectTimetableByClass(classId);
        return buildTimetable(schedules);
    }

    /**
     * 按教师查询课程表。
     *
     * @param teacherUserId 教师用户ID
     * @return 课程表视图对象列表
     */
    @Override
    public List<AiTimetableVO> selectTimetableByTeacher(Long teacherUserId) {
        Long currentUserId = requireCurrentUserId();
        if (!isAdmin(currentUserId) && !currentUserId.equals(teacherUserId)) {
            throw new ServiceException(AiEduErrorCode.SCHEDULE_NOT_FOUND.getMessage());
        }
        List<AiScheduleVO> schedules = scheduleMapper.selectTimetableByTeacher(teacherUserId);
        return buildTimetable(schedules);
    }

    /**
     * 将课程安排列表按星期分组构建课程表。
     *
     * @param schedules 课程安排列表
     * @return 课程表视图对象列表
     */
    private List<AiTimetableVO> buildTimetable(List<AiScheduleVO> schedules) {
        java.util.Map<Integer, List<AiScheduleVO>> grouped = schedules.stream()
                .collect(Collectors.groupingBy(AiScheduleVO::getWeekday));
        String[] weekdayNames = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        List<AiTimetableVO> result = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            AiTimetableVO vo = new AiTimetableVO();
            vo.setWeekday(i);
            vo.setWeekdayName(weekdayNames[i]);
            vo.setSchedules(grouped.getOrDefault(i, new ArrayList<>()));
            result.add(vo);
        }
        return result;
    }

    /**
     * 补齐插入前的默认值。
     * <p>
     * INSERT 语句显式列出了 status / repeat_type 并绑定 #{status}，字段为 null 时会
     * 绑定成 NULL，从而绕过 DDL 的 {@code DEFAULT '1'} / {@code DEFAULT 'WEEKLY'}。
     * 后果：新增课表在课表视图（{@code status='1'}）中不显示，且 {@code countTimeConflict}
     * 的 {@code status='1'} 谓词使其既不触发也不被检出冲突。
     *
     * @param schedule 待插入的排课
     */
    private void applyInsertDefaults(AiSchedule schedule) {
        if (schedule.getStatus() == null || schedule.getStatus().isBlank()) {
            schedule.setStatus(SCHEDULE_STATUS_ACTIVE);
        }
        if (schedule.getRepeatType() == null || schedule.getRepeatType().isBlank()) {
            schedule.setRepeatType(SCHEDULE_REPEAT_WEEKLY);
        }
    }

    /**
     * 新增课程安排，检查时间冲突后同步到ES。
     *
     * @param schedule 课程安排
     * @return 影响行数
     * @throws ServiceException 如果存在时间冲突
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertSchedule(AiSchedule schedule) {
        Long currentUserId = requireCurrentUserId();
        requireClassTeacher(currentUserId, schedule.getClassId());
        if (!isAdmin(currentUserId)) {
            schedule.setTeacherUserId(currentUserId);
        }
        applyInsertDefaults(schedule);
        if (scheduleMapper.countTimeConflict(schedule) > 0) {
            throw new ServiceException(AiEduErrorCode.SCHEDULE_TIME_CONFLICT.getMessage());
        }
        int result = scheduleMapper.insertSchedule(schedule);
        // ES 同步放到事务提交后执行：避免 ES 慢调用拖长数据库事务，也避免回滚后 ES 残留脏数据
        if (result > 0 && schedule.getScheduleId() != null) {
            Long scheduleId = schedule.getScheduleId();
            runAfterCommit(() -> syncSingleToEs(scheduleId));
        }
        return result;
    }

    /**
     * 批量新增课程安排，逐条检查时间冲突后同步到ES。
     *
     * @param schedules 课程安排列表
     * @return 影响行数
     * @throws ServiceException 如果存在时间冲突
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchInsertSchedules(List<AiSchedule> schedules) {
        if (schedules == null || schedules.isEmpty()) {
            return 0;
        }
        Long currentUserId = requireCurrentUserId();
        for (AiSchedule schedule : schedules) {
            requireClassTeacher(currentUserId, schedule.getClassId());
            if (!isAdmin(currentUserId)) {
                schedule.setTeacherUserId(currentUserId);
            }
            applyInsertDefaults(schedule);
        }
        // 一次多值 INSERT，替代逐条插入（scheduleId 由自增主键回填）
        int count = scheduleMapper.insertScheduleBatch(schedules);
        // 先落库再统一做冲突校验：事务保证冲突时整体回滚。
        // countTimeConflict 要求 status='1'，因此每行必须显式写入 status（applyInsertDefaults 已保证），
        // 否则本批次刚插入的行不会被算作冲突源，跨班重叠会漏检。
        for (AiSchedule schedule : schedules) {
            if (scheduleMapper.countTimeConflict(schedule) > 0) {
                throw new ServiceException(AiEduErrorCode.SCHEDULE_TIME_CONFLICT.getMessage());
            }
        }
        List<Long> insertedIds = new ArrayList<>(schedules.size());
        for (AiSchedule schedule : schedules) {
            if (schedule.getScheduleId() != null) {
                insertedIds.add(schedule.getScheduleId());
            } else {
                // 理论上不会发生；一旦回填失败则该排课不会进入 ES，记录日志便于排查
                log.error("[schedule:batchInsert] 自增主键未回填 classId={} weekday={} startTime={}",
                        schedule.getClassId(), schedule.getWeekday(), schedule.getStartTime());
            }
        }
        // 批量同步到ES（事务提交后执行）
        if (!insertedIds.isEmpty()) {
            List<Long> ids = new ArrayList<>(insertedIds);
            runAfterCommit(() -> syncBatchToEs(ids));
        }
        return count;
    }

    /**
     * 修改课程安排，检查存在性后同步到ES。
     *
     * @param schedule 课程安排
     * @return 影响行数
     * @throws ServiceException 如果课程安排不存在
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateSchedule(AiSchedule schedule) {
        Long currentUserId = requireCurrentUserId();
        AiScheduleVO existing = scheduleMapper.selectScheduleById(schedule.getScheduleId());
        requireScheduleOwner(currentUserId, existing);
        mergeMissingFields(schedule, existing);
        requireClassTeacher(currentUserId, schedule.getClassId());
        if (!isAdmin(currentUserId)) {
            schedule.setTeacherUserId(currentUserId);
        }
        // 修改前做冲突校验（scheduleId 已存在，SQL 会排除自身）
        if (scheduleMapper.countTimeConflict(schedule) > 0) {
            throw new ServiceException(AiEduErrorCode.SCHEDULE_TIME_CONFLICT.getMessage());
        }
        boolean weekdayChanged = !Objects.equals(existing.getWeekday(), schedule.getWeekday());
        boolean classChanged = !Objects.equals(existing.getClassId(), schedule.getClassId());
        int result = scheduleMapper.updateSchedule(schedule);
        if (result > 0) {
            Long scheduleId = schedule.getScheduleId();
            Date today = java.sql.Date.valueOf(LocalDate.now());
            if (weekdayChanged || classChanged) {
                // 上课日/班级变化：未来未开始的课时直接重建，避免旧日期残留
                sessionMapper.deleteFutureScheduledBySchedule(scheduleId, today);
                sessionService.generateSessionsFromSchedule(scheduleId);
            } else {
                // 时间/地点/教师变化：同步未来未开始的课时
                sessionMapper.updateFutureSessionsBySchedule(scheduleId, today, schedule.getStartTime(),
                        schedule.getEndTime(), schedule.getLocation(), schedule.getTeacherUserId());
            }
            runAfterCommit(() -> syncSingleToEs(scheduleId));
        }
        return result;
    }

    /**
     * 删除课程安排：删除未来未开始的课时，并停用排课（保留历史课时关联）。
     *
     * @param scheduleId 课程安排ID
     * @return 影响行数
     * @throws ServiceException 如果课程安排不存在
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteScheduleById(Long scheduleId) {
        Long currentUserId = requireCurrentUserId();
        AiScheduleVO existing = scheduleMapper.selectScheduleById(scheduleId);
        requireScheduleOwner(currentUserId, existing);
        // 未来课时可以安全删除；已开课/已完成课时保留，排课改为停用而不是硬删除
        Date today = java.sql.Date.valueOf(LocalDate.now());
        sessionMapper.deleteFutureScheduledBySchedule(scheduleId, today);
        int result = scheduleMapper.disableSchedule(scheduleId);
        // ES 删除放到事务提交后执行：回滚时不应从 ES 移除数据
        if (result > 0) {
            runAfterCommit(() -> deleteFromEs(scheduleId));
        }
        return result;
    }

    /**
     * 局部更新时用数据库现值补齐未传字段，避免全列覆盖把数据写成 NULL。
     */
    private void mergeMissingFields(AiSchedule target, AiSchedule existing) {
        if (existing == null) {
            return;
        }
        if (target.getClassId() == null) {
            target.setClassId(existing.getClassId());
        }
        if (target.getSemesterId() == null) {
            target.setSemesterId(existing.getSemesterId());
        }
        if (target.getTeacherUserId() == null) {
            target.setTeacherUserId(existing.getTeacherUserId());
        }
        if (target.getSubject() == null) {
            target.setSubject(existing.getSubject());
        }
        if (target.getWeekday() == null) {
            target.setWeekday(existing.getWeekday());
        }
        if (target.getLessonSlot() == null) {
            target.setLessonSlot(existing.getLessonSlot());
        }
        if (target.getStartTime() == null) {
            target.setStartTime(existing.getStartTime());
        }
        if (target.getEndTime() == null) {
            target.setEndTime(existing.getEndTime());
        }
        if (target.getLocation() == null) {
            target.setLocation(existing.getLocation());
        }
        if (target.getRepeatType() == null) {
            target.setRepeatType(existing.getRepeatType());
        }
        if (target.getStatus() == null) {
            target.setStatus(existing.getStatus());
        }
    }

    /**
     * 在当前事务提交后执行动作；若不存在活动事务则立即执行。
     *
     * @param action 提交后要执行的动作
     */
    private void runAfterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    /**
     * 同步单条记录到ES。
     *
     * @param scheduleId 课程安排ID
     */
    private void syncSingleToEs(Long scheduleId) {
        try {
            ensureIndexExists();
            AiScheduleVO vo = scheduleMapper.selectScheduleById(scheduleId);
            if (vo != null) {
                AiScheduleEs esDoc = convertVoToEs(vo);
                scheduleEsRepository.save(esDoc);
                log.info("同步课程安排{}到ES成功", scheduleId);
            }
        } catch (Exception e) {
            log.error("同步课程安排{}到ES失败: {}", scheduleId, e.getMessage(), e);
            markEsWriteFailed("syncSingleToEs:" + scheduleId);
        }
    }

    /**
     * 批量同步记录到ES。
     *
     * @param scheduleIds 课程安排ID列表
     */
    private void syncBatchToEs(List<Long> scheduleIds) {
        try {
            ensureIndexExists();
            List<AiScheduleEs> esDocs = new ArrayList<>();
            if (!scheduleIds.isEmpty()) {
                // 一次批量查询替代逐条 selectScheduleById
                for (AiScheduleVO vo : scheduleMapper.selectScheduleByIds(scheduleIds)) {
                    if (vo != null) {
                        esDocs.add(convertVoToEs(vo));
                    }
                }
            }
            if (!esDocs.isEmpty()) {
                scheduleEsRepository.saveAll(esDocs);
                log.info("批量同步{}条课程安排到ES成功", esDocs.size());
            }
        } catch (Exception e) {
            log.error("批量同步课程安排到ES失败: {}", e.getMessage(), e);
            markEsWriteFailed("syncBatchToEs");
        }
    }

    /**
     * 从ES删除记录。
     *
     * @param scheduleId 课程安排ID
     */
    private void deleteFromEs(Long scheduleId) {
        try {
            if (scheduleEsRepository.existsById(scheduleId)) {
                scheduleEsRepository.deleteById(scheduleId);
                log.info("从ES删除课程安排{}成功", scheduleId);
            }
        } catch (Exception e) {
            log.error("从ES删除课程安排{}失败: {}", scheduleId, e.getMessage(), e);
            markEsWriteFailed("deleteFromEs:" + scheduleId);
        }
    }

    private Long requireCurrentUserId() {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new ServiceException(AiEduErrorCode.UNAUTHORIZED.getMessage());
        }
        return userId;
    }

    private boolean isAdmin(Long userId) {
        return UserConstants.isAdmin(userId);
    }

    private void requireScheduleOwner(Long currentUserId, AiSchedule schedule) {
        if (schedule == null || !isAdmin(currentUserId) && !currentUserId.equals(schedule.getTeacherUserId())) {
            throw new ServiceException(AiEduErrorCode.SCHEDULE_NOT_FOUND.getMessage());
        }
    }

    private void requireClassTeacher(Long currentUserId, Long classId) {
        if (classId == null) {
            throw new ServiceException(AiEduErrorCode.CLASS_NOT_FOUND.getMessage());
        }
        AiClass clazz = classMapper.selectByClassId(classId);
        if (clazz == null) {
            throw new ServiceException(AiEduErrorCode.CLASS_NOT_FOUND.getMessage());
        }
        if (!isAdmin(currentUserId) && !currentUserId.equals(clazz.getTeacherUserId())) {
            throw new ServiceException(AiEduErrorCode.CLASS_ACCESS_DENIED.getMessage());
        }
    }
}
