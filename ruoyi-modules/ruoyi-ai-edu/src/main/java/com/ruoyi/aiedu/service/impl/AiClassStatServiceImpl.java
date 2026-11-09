package com.ruoyi.aiedu.service.impl;

import static com.ruoyi.aiedu.util.AiValueUtils.toDouble;
import static com.ruoyi.aiedu.util.AiValueUtils.toDoubleOrNull;
import static com.ruoyi.aiedu.util.AiValueUtils.toInt;
import static com.ruoyi.aiedu.util.AiValueUtils.toLong;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.aiedu.domain.AiAssignment;
import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.vo.AiClassStatVO;
import com.ruoyi.aiedu.domain.vo.AiClassStatVO.KnowledgeMastery;
import com.ruoyi.aiedu.domain.vo.AiClassStatVO.ScoreDistribution;
import com.ruoyi.aiedu.domain.vo.AiClassStatVO.TrendPoint;
import com.ruoyi.aiedu.mapper.AiAssignmentMapper;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiSubmissionMapper;
import com.ruoyi.aiedu.service.IAiClassStatService;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 班级学情统计实现。
 *
 * <p>统计维度：概览 + 作业维度 + 学生维度 + 近 7 天提交趋势。
 * 任何"除 0"全部返回 0%，避免前端 NaN。
 *
 * <p>性能说明：{@link #summaryAll(Long)} 原先按班级逐个执行 {@code classStat}，
 * 单班约 20+ 次查询，N 个班即 N×20+。现统一通过 {@link StatContext} 一次性批量拉取
 * 结构化数据（成员、作业、各类聚合），无论班级数量多少，固定为十余次查询。
 *
 * @author ruoyi
 */
@Service
public class AiClassStatServiceImpl implements IAiClassStatService {

    private static final Logger log = LoggerFactory.getLogger(AiClassStatServiceImpl.class);

    private static final int STATUS_ACTIVE = 1;
    private static final int SUBMIT_SUBMITTED = 1;
    private static final int SUBMIT_REVIEWED = 2;
    private static final int MEMBER_STATUS_ACTIVE = 1;
    private static final int TREND_DAYS = 30;

    @Autowired
    private AiClassMapper aiClassMapper;

    @Autowired
    private AiClassMemberMapper aiClassMemberMapper;

    @Autowired
    private AiAssignmentMapper aiAssignmentMapper;

    @Autowired
    private AiSubmissionMapper aiSubmissionMapper;

    /**
     * 获取班级完整学情统计（概览 + 作业维度 + 学生维度 + 趋势等）。
     *
     * @param teacherUserId 教师用户ID
     * @param classId       班级ID
     * @return 班级学情统计视图对象
     * @throws ServiceException 班级不存在或无权访问
     */
    @Override
    public AiClassStatVO classStat(Long teacherUserId, Long classId) {
        AiClass cls = requireOwnedClass(teacherUserId, classId);
        return assemble(cls, buildContext(Collections.singletonList(classId)));
    }

    /**
     * 获取教师名下所有班级的学情概况（异常班级自动跳过）。
     *
     * @param teacherUserId 教师用户ID
     * @return 班级学情统计列表
     */
    @Override
    public List<AiClassStatVO> summaryAll(Long teacherUserId) {
        List<AiClass> classes = aiClassMapper.selectByTeacherUserId(teacherUserId);
        if (classes.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> classIds = classes.stream().map(AiClass::getClassId).collect(Collectors.toList());
        // 一次性批量拉取全部班级的结构化数据，查询次数与班级数无关
        StatContext ctx = buildContext(classIds);
        List<AiClassStatVO> result = new ArrayList<>(classes.size());
        for (AiClass cls : classes) {
            try {
                result.add(assemble(cls, ctx));
            } catch (Exception ex) {
                // 跳过异常班级，但保留日志便于排查统计缺失
                log.warn("班级学情概况计算失败, 已跳过 classId={} teacherUserId={} errType={} msg={}",
                        cls.getClassId(), teacherUserId, ex.getClass().getName(), ex.getMessage(), ex);
            }
        }
        return result;
    }

    /**
     * 知识点掌握度分析。
     *
     * @param teacherUserId 教师用户ID
     * @param classId       班级ID
     * @return 知识点掌握度列表
     */
    @Override
    public List<KnowledgeMastery> knowledgeAnalysis(Long teacherUserId, Long classId) {
        validateAccess(teacherUserId, classId);
        return mapKnowledge(aiSubmissionMapper.statKnowledgeByClass(classId));
    }

    /**
     * 获取班级成绩分布统计。
     *
     * @param teacherUserId 教师用户ID
     * @param classId       班级ID
     * @return 成绩分布列表
     */
    @Override
    public List<ScoreDistribution> scoreDistribution(Long teacherUserId, Long classId) {
        validateAccess(teacherUserId, classId);
        return mapScoreDistribution(aiSubmissionMapper.statScoreDistributionByClass(classId),
                activeMemberCount(classId));
    }

    /**
     * 获取指定天数内的成绩趋势（每日平均分 + 提交数）。
     *
     * @param teacherUserId 教师用户ID
     * @param classId       班级ID
     * @param days          统计天数
     * @return 趋势点列表（缺省日期补 0）
     */
    @Override
    public List<TrendPoint> trend(Long teacherUserId, Long classId, int days) {
        validateAccess(teacherUserId, classId);
        return mapTrend(aiSubmissionMapper.statTrendByClass(classId, days, new Date()), days, new Date());
    }

    // ========== 组装逻辑（基于批量上下文） ==========

    /**
     * 用批量查询得到的上下文组装单个班级的学情统计视图。
     *
     * @param cls 班级实体（已通过鉴权）
     * @param ctx 批量统计上下文
     * @return 班级学情统计视图对象
     */
    private AiClassStatVO assemble(AiClass cls, StatContext ctx) {
        Long classId = cls.getClassId();
        AiClassStatVO vo = new AiClassStatVO();
        vo.setOverview(buildOverview(classId, ctx));
        vo.setAssignmentStats(buildAssignmentStats(classId, ctx));
        vo.setStudentStats(buildStudentStats(classId, ctx));
        vo.setRecent7Days(mapRecent7(ctx.recent7Rows(classId), new Date()));
        vo.setKnowledgeMasteries(mapKnowledge(ctx.knowledgeRows(classId)));
        vo.setScoreDistributions(mapScoreDistribution(ctx.scoreDistributionRows(classId),
                ctx.memberCount(classId)));
        vo.setTrendPoints(mapTrend(ctx.trendRows(classId), TREND_DAYS, new Date()));
        return vo;
    }

    /**
     * 构建班级概览统计（成员数、作业数、提交率、批改率、平均分）。
     *
     * @param classId 班级ID
     * @param ctx     批量统计上下文
     * @return 概览统计对象
     */
    private AiClassStatVO.Overview buildOverview(Long classId, StatContext ctx) {
        AiClassStatVO.Overview o = new AiClassStatVO.Overview();
        int memberCount = ctx.memberCount(classId);
        o.setMemberCount(memberCount);

        List<AiAssignment> assignments = ctx.assignments(classId);
        int activeCount = 0;
        for (AiAssignment a : assignments) {
            if (a.getStatus() != null && STATUS_ACTIVE == a.getStatus().intValue()) {
                activeCount++;
            }
        }
        o.setAssignmentCount(assignments.size());
        o.setActiveAssignmentCount(activeCount);

        int[] counts = ctx.classCounts(classId);
        o.setSubmissionCount(counts[0]);
        o.setReviewedCount(counts[1]);

        // 提交率 = (已提交+已批改) / (班级成员数 * 作业数)
        int totalExpected = memberCount * Math.max(assignments.size(), 1);
        o.setSubmissionRate(rate(o.getSubmissionCount() + o.getReviewedCount(), totalExpected));
        // 批改率 = 已批改 / (已提交+已批改)
        o.setReviewedRate(rate(o.getReviewedCount(), o.getSubmissionCount() + o.getReviewedCount()));
        // 班级平均分
        Double avg = ctx.classAverageScore(classId);
        o.setAverageScore(avg == null ? 0d : round(avg));
        return o;
    }

    /**
     * 构建班级下每项作业的统计数据（提交率、批改率、平均分）。
     *
     * @param classId 班级ID
     * @param ctx     批量统计上下文
     * @return 作业统计列表
     */
    private List<AiClassStatVO.AssignmentStat> buildAssignmentStats(Long classId, StatContext ctx) {
        int memberCount = ctx.memberCount(classId);
        List<AiAssignment> assignments = ctx.assignments(classId);
        List<AiClassStatVO.AssignmentStat> result = new ArrayList<>(assignments.size());
        for (AiAssignment a : assignments) {
            AiClassStatVO.AssignmentStat s = new AiClassStatVO.AssignmentStat();
            s.setAssignmentId(a.getAssignmentId());
            s.setTitle(a.getTitle());
            s.setSourceType(a.getSourceType());
            s.setStatus(a.getStatus());
            s.setTotalMembers(memberCount);
            int[] counts = ctx.assignmentCounts(a.getAssignmentId());
            int submitSum = counts[0] + counts[1];
            s.setSubmittedCount(submitSum);
            s.setReviewedCount(counts[1]);
            s.setSubmissionRate(rate(submitSum, memberCount));
            Double avg = ctx.assignmentAverageScore(a.getAssignmentId());
            s.setAverageScore(avg == null ? 0d : round(avg));
            result.add(s);
        }
        return result;
    }

    /**
     * 构建班级下每位学生的统计（提交数、批改数、提交率、平均分）。
     *
     * @param classId 班级ID
     * @param ctx     批量统计上下文
     * @return 学生统计列表
     */
    private List<AiClassStatVO.StudentStat> buildStudentStats(Long classId, StatContext ctx) {
        List<AiClassMember> members = ctx.members(classId);
        int assignmentCount = Math.max(ctx.assignments(classId).size(), 1);
        Map<Long, Map<String, Object>> statMap = ctx.studentStats(classId);

        List<AiClassStatVO.StudentStat> result = new ArrayList<>(members.size());
        for (AiClassMember m : members) {
            if (m.getStatus() == null || MEMBER_STATUS_ACTIVE != m.getStatus().intValue()) {
                continue;
            }
            AiClassStatVO.StudentStat s = new AiClassStatVO.StudentStat();
            s.setStudentUserId(m.getStudentUserId());
            // 昵称：member 表无冗余字段，前端按 userId 单独拉取
            s.setNickname(null);
            Map<String, Object> row = statMap.get(m.getStudentUserId());
            int reviewed = row == null ? 0 : toInt(row.get("reviewedCount"));
            int submitted = row == null ? 0 : toInt(row.get("submittedCount"));
            s.setReviewedCount(reviewed);
            s.setSubmittedCount(reviewed + submitted);
            s.setSubmissionRate(rate(reviewed + submitted, assignmentCount));
            Object avg = row == null ? null : row.get("averageScore");
            s.setAverageScore(avg == null ? 0d : round(((Number) avg).doubleValue()));
            result.add(s);
        }
        return result;
    }

    // ========== 映射逻辑（查询与映射解耦，单班/批量两条路径共用） ==========

    /**
     * 将知识点统计行映射为视图对象。
     *
     * @param rows 统计行
     * @return 知识点掌握度列表
     */
    private List<KnowledgeMastery> mapKnowledge(List<Map<String, Object>> rows) {
        List<KnowledgeMastery> result = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            KnowledgeMastery km = new KnowledgeMastery();
            km.setKnowledgePoint(toString(row.get("knowledgePoint")));
            km.setCorrectRate(toDouble(row.get("correctRate")));
            km.setTotalQuestions(toInt(row.get("totalQuestions")));
            km.setDifficulty(toString(row.get("difficulty")));
            result.add(km);
        }
        return result;
    }

    /**
     * 将成绩分布统计行映射为视图对象。
     *
     * @param rows        统计行
     * @param memberCount 班级活跃成员数（用于计算占比）
     * @return 成绩分布列表
     */
    private List<ScoreDistribution> mapScoreDistribution(List<Map<String, Object>> rows, int memberCount) {
        List<ScoreDistribution> result = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            ScoreDistribution sd = new ScoreDistribution();
            sd.setRange(toString(row.get("range")));
            sd.setCount(toInt(row.get("count")));
            sd.setPercentage(rate(toInt(row.get("count")), memberCount));
            result.add(sd);
        }
        return result;
    }

    /**
     * 将趋势统计行映射为视图对象（缺省日期补 0）。
     *
     * @param rows 统计行
     * @param days 统计天数
     * @param now  当前时间
     * @return 趋势点列表
     */
    private List<TrendPoint> mapTrend(List<Map<String, Object>> rows, int days, Date now) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Map<String, TrendPoint> pointMap = new HashMap<>();
        for (Map<String, Object> row : rows) {
            TrendPoint tp = new TrendPoint();
            tp.setDate(toString(row.get("date")));
            tp.setAverageScore(toDouble(row.get("averageScore")));
            tp.setSubmissionCount(toInt(row.get("submissionCount")));
            pointMap.put(tp.getDate(), tp);
        }

        List<TrendPoint> result = new ArrayList<>(days);
        Calendar cal = Calendar.getInstance();
        cal.setTime(now);
        for (int i = days - 1; i >= 0; i--) {
            Calendar c = Calendar.getInstance();
            c.setTime(now);
            c.add(Calendar.DATE, -i);
            String d = sdf.format(c.getTime());
            TrendPoint tp = pointMap.get(d);
            if (tp == null) {
                tp = new TrendPoint();
                tp.setDate(d);
                tp.setAverageScore(0d);
                tp.setSubmissionCount(0);
            }
            result.add(tp);
        }
        return result;
    }

    /**
     * 将近 7 天提交统计行映射为视图对象（缺省日期补 0）。
     *
     * @param rows 统计行
     * @param now  当前时间
     * @return 每日提交统计列表
     */
    private List<AiClassStatVO.DailySubmission> mapRecent7(List<Map<String, Object>> rows, Date now) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Map<String, Integer> countMap = new HashMap<>();
        for (Map<String, Object> row : rows) {
            countMap.put(String.valueOf(row.get("date")), toInt(row.get("count")));
        }
        List<AiClassStatVO.DailySubmission> result = new ArrayList<>(7);
        Calendar cal = Calendar.getInstance();
        cal.setTime(now);
        for (int i = 6; i >= 0; i--) {
            Calendar c = Calendar.getInstance();
            c.setTime(now);
            c.add(Calendar.DATE, -i);
            String d = sdf.format(c.getTime());
            AiClassStatVO.DailySubmission ds = new AiClassStatVO.DailySubmission();
            ds.setDate(d);
            ds.setCount(countMap.getOrDefault(d, 0));
            result.add(ds);
        }
        return result;
    }

    // ========== 鉴权与上下文构建 ==========

    /**
     * 查询班级并校验教师所有权。
     *
     * @param teacherUserId 教师用户ID
     * @param classId       班级ID
     * @return 班级实体
     * @throws ServiceException 班级不存在或无权访问
     */
    private AiClass requireOwnedClass(Long teacherUserId, Long classId) {
        AiClass cls = aiClassMapper.selectByClassId(classId);
        if (cls == null) {
            throw new ServiceException("班级不存在");
        }
        if (!teacherUserId.equals(cls.getTeacherUserId())) {
            throw new ServiceException("无权查看该班级学情");
        }
        return cls;
    }

    /**
     * 校验教师对班级的访问权限。
     *
     * @param teacherUserId 教师用户ID
     * @param classId       班级ID
     * @throws ServiceException 班级不存在或无权访问
     */
    private void validateAccess(Long teacherUserId, Long classId) {
        requireOwnedClass(teacherUserId, classId);
    }

    /**
     * 查询班级活跃成员数。
     *
     * @param classId 班级ID
     * @return 活跃成员数
     */
    private int activeMemberCount(Long classId) {
        Integer count = aiClassMemberMapper.countActiveByClassId(classId);
        return count == null ? 0 : count;
    }

    /**
     * 一次性批量拉取多个班级学情统计所需的全部结构化数据。
     *
     * @param classIds 班级ID列表（非空）
     * @return 批量统计上下文
     */
    private StatContext buildContext(List<Long> classIds) {
        StatContext ctx = new StatContext();
        if (classIds == null || classIds.isEmpty()) {
            return ctx;
        }

        // 成员（含已退出，供学生维度过滤）
        List<AiClassMember> members = aiClassMemberMapper.selectByClassIds(classIds);
        for (AiClassMember m : members) {
            ctx.members.computeIfAbsent(m.getClassId(), k -> new ArrayList<>()).add(m);
        }

        // 活跃成员数
        for (Map<String, Object> row : aiClassMemberMapper.countActiveByClassIds(classIds)) {
            ctx.memberCounts.put(toLong(row.get("classId")), toInt(row.get("memberCount")));
        }

        // 作业列表
        for (AiAssignment a : aiAssignmentMapper.selectByClassIds(classIds)) {
            ctx.assignments.computeIfAbsent(a.getClassId(), k -> new ArrayList<>()).add(a);
        }

        // 班级级提交/批改聚合
        for (Map<String, Object> row : aiSubmissionMapper.statClassOverviewByClassIds(classIds)) {
            Long cid = toLong(row.get("classId"));
            ctx.classCounts.put(cid, new int[]{toInt(row.get("submittedCount")), toInt(row.get("reviewedCount"))});
            ctx.classAvg.put(cid, toDoubleOrNull(row.get("averageScore")));
        }

        // 作业级聚合
        for (Map<String, Object> row : aiSubmissionMapper.statAssignmentOverviewByClassIds(classIds)) {
            Long aid = toLong(row.get("assignmentId"));
            ctx.assignmentCounts.put(aid,
                    new int[]{toInt(row.get("submittedCount")), toInt(row.get("reviewedCount"))});
            ctx.assignmentAvg.put(aid, toDoubleOrNull(row.get("averageScore")));
        }

        // 学生级聚合
        for (Map<String, Object> row : aiSubmissionMapper.statByStudentInClassIds(classIds)) {
            Long cid = toLong(row.get("classId"));
            Long sid = toLong(row.get("studentUserId"));
            if (cid == null || sid == null) {
                continue;
            }
            ctx.studentStats.computeIfAbsent(cid, k -> new HashMap<>()).put(sid, row);
        }

        // 近 7 天提交
        for (Map<String, Object> row : aiSubmissionMapper.recent7DaysSubmissionByClassIds(classIds, new Date())) {
            Long cid = toLong(row.get("classId"));
            ctx.recent7.computeIfAbsent(cid, k -> new ArrayList<>()).add(row);
        }

        // 知识点掌握度
        for (Map<String, Object> row : aiSubmissionMapper.statKnowledgeByClassIds(classIds)) {
            Long cid = toLong(row.get("classId"));
            ctx.knowledge.computeIfAbsent(cid, k -> new ArrayList<>()).add(row);
        }

        // 成绩分布
        for (Map<String, Object> row : aiSubmissionMapper.statScoreDistributionByClassIds(classIds)) {
            Long cid = toLong(row.get("classId"));
            ctx.scoreDistribution.computeIfAbsent(cid, k -> new ArrayList<>()).add(row);
        }

        // 长期趋势
        for (Map<String, Object> row : aiSubmissionMapper.statTrendByClassIds(classIds, TREND_DAYS, new Date())) {
            Long cid = toLong(row.get("classId"));
            ctx.trend.computeIfAbsent(cid, k -> new HashMap<>()).put(toString(row.get("date")), row);
        }

        // 保证每个班级都有活跃成员数条目（无成员时按 0 处理）
        for (Long cid : classIds) {
            ctx.memberCounts.putIfAbsent(cid, 0);
        }
        return ctx;
    }

    // ========== 批量上下文 ==========

    /**
     * 单次请求内的共享统计数据容器，避免重复访问数据库。
     */
    private static final class StatContext {
        private final Map<Long, List<AiClassMember>> members = new HashMap<>();
        private final Map<Long, Integer> memberCounts = new HashMap<>();
        private final Map<Long, List<AiAssignment>> assignments = new HashMap<>();
        private final Map<Long, int[]> classCounts = new HashMap<>();
        private final Map<Long, Double> classAvg = new HashMap<>();
        private final Map<Long, int[]> assignmentCounts = new HashMap<>();
        private final Map<Long, Double> assignmentAvg = new HashMap<>();
        private final Map<Long, Map<Long, Map<String, Object>>> studentStats = new HashMap<>();
        private final Map<Long, List<Map<String, Object>>> recent7 = new HashMap<>();
        private final Map<Long, List<Map<String, Object>>> knowledge = new HashMap<>();
        private final Map<Long, List<Map<String, Object>>> scoreDistribution = new HashMap<>();
        private final Map<Long, Map<String, Map<String, Object>>> trend = new HashMap<>();

        private List<AiClassMember> members(Long classId) {
            return members.getOrDefault(classId, Collections.emptyList());
        }

        private int memberCount(Long classId) {
            return memberCounts.getOrDefault(classId, 0);
        }

        private List<AiAssignment> assignments(Long classId) {
            return assignments.getOrDefault(classId, Collections.emptyList());
        }

        private int[] classCounts(Long classId) {
            return classCounts.getOrDefault(classId, EMPTY_COUNTS);
        }

        private Double classAverageScore(Long classId) {
            return classAvg.get(classId);
        }

        private int[] assignmentCounts(Long assignmentId) {
            return assignmentCounts.getOrDefault(assignmentId, EMPTY_COUNTS);
        }

        private Double assignmentAverageScore(Long assignmentId) {
            return assignmentAvg.get(assignmentId);
        }

        private Map<Long, Map<String, Object>> studentStats(Long classId) {
            return studentStats.getOrDefault(classId, Collections.emptyMap());
        }

        private List<Map<String, Object>> recent7Rows(Long classId) {
            return recent7.getOrDefault(classId, Collections.emptyList());
        }

        private List<Map<String, Object>> knowledgeRows(Long classId) {
            return knowledge.getOrDefault(classId, Collections.emptyList());
        }

        private List<Map<String, Object>> scoreDistributionRows(Long classId) {
            return scoreDistribution.getOrDefault(classId, Collections.emptyList());
        }

        private List<Map<String, Object>> trendRows(Long classId) {
            Map<String, Map<String, Object>> byDate = trend.get(classId);
            return byDate == null ? Collections.emptyList() : new ArrayList<>(byDate.values());
        }
    }

    private static final int[] EMPTY_COUNTS = new int[]{0, 0};

    // ========== 数值工具 ==========

    /**
     * 计算百分比（分母为 0 返回 0）。
     *
     * @param num 分子
     * @param den 分母
     * @return 百分比（保留两位小数）
     */
    private static double rate(int num, int den) {
        if (den == 0) {
            return 0d;
        }
        return round(num * 100.0 / den);
    }

    /**
     * 四舍五入保留两位小数。
     *
     * @param v 原始值
     * @return 保留两位小数的值
     */
    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    /**
     * 安全转为字符串（null 返回空串）。
     *
     * @param v 对象
     * @return 非空字符串
     */
    private static String toString(Object v) {
        return v == null ? "" : v.toString();
    }
}
