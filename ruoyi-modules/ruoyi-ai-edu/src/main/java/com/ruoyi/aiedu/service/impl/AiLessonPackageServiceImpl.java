package com.ruoyi.aiedu.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiLessonPackage;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiParentStudent;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiLessonPackageMapper;
import com.ruoyi.aiedu.mapper.AiParentStudentMapper;
import com.ruoyi.aiedu.service.IAiLessonAccountService;
import com.ruoyi.aiedu.service.IAiLessonPackageService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;

/**
 * 课时包服务实现。
 *
 * @author ruoyi
 */
@Service
public class AiLessonPackageServiceImpl implements IAiLessonPackageService {

    private static final int MEMBER_STATUS_ACTIVE = 1;
    private static final int CLASS_STATUS_ACTIVE = 1;
    private static final String CHANGE_TYPE_PURCHASE = "PURCHASE";
    private static final String CHANGE_TYPE_REFUND = "REFUND";

    private final AiLessonPackageMapper packageMapper;
    private final AiClassMapper classMapper;
    private final AiClassMemberMapper classMemberMapper;
    private final AiParentStudentMapper parentStudentMapper;
    private final IAiLessonAccountService lessonAccountService;

    public AiLessonPackageServiceImpl(AiLessonPackageMapper packageMapper,
                                      AiClassMapper classMapper,
                                      AiClassMemberMapper classMemberMapper,
                                      AiParentStudentMapper parentStudentMapper,
                                      IAiLessonAccountService lessonAccountService) {
        this.packageMapper = packageMapper;
        this.classMapper = classMapper;
        this.classMemberMapper = classMemberMapper;
        this.parentStudentMapper = parentStudentMapper;
        this.lessonAccountService = lessonAccountService;
    }

    @Override
    public List<AiLessonPackage> listEnabled() {
        return packageMapper.selectEnabledPackages();
    }

    @Override
    public List<AiLessonPackage> listAll(AiLessonPackage query) {
        return packageMapper.selectPackages(query == null ? new AiLessonPackage() : query);
    }

    @Override
    public AiLessonPackage getById(Long packageId) {
        if (packageId == null) {
            throw new ServiceException("课时包ID不能为空");
        }
        AiLessonPackage lessonPackage = packageMapper.selectByPackageId(packageId);
        if (lessonPackage == null) {
            throw new ServiceException("课时包不存在");
        }
        return lessonPackage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiLessonPackage add(AiLessonPackage lessonPackage, String username) {
        validate(lessonPackage);
        Date now = DateUtils.getNowDate();
        lessonPackage.setPackageId(null);
        lessonPackage.setStatus(normalizeStatus(lessonPackage.getStatus()));
        lessonPackage.setSortNo(lessonPackage.getSortNo() == null ? 0 : lessonPackage.getSortNo());
        lessonPackage.setCreateBy(username);
        lessonPackage.setCreateTime(now);
        lessonPackage.setUpdateBy(username);
        lessonPackage.setUpdateTime(now);
        packageMapper.insertPackage(lessonPackage);
        return lessonPackage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiLessonPackage update(AiLessonPackage lessonPackage, String username) {
        if (lessonPackage.getPackageId() == null) {
            throw new ServiceException("课时包ID不能为空");
        }
        getById(lessonPackage.getPackageId());
        validate(lessonPackage);
        lessonPackage.setStatus(normalizeStatus(lessonPackage.getStatus()));
        lessonPackage.setUpdateBy(username);
        lessonPackage.setUpdateTime(DateUtils.getNowDate());
        if (packageMapper.updatePackage(lessonPackage) == 0) {
            throw new ServiceException("课时包不存在或已被删除");
        }
        return getById(lessonPackage.getPackageId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long packageId) {
        if (packageId == null) {
            throw new ServiceException("课时包ID不能为空");
        }
        if (packageMapper.deletePackage(packageId) == 0) {
            throw new ServiceException("课时包不存在或已被删除");
        }
    }

    /**
     * 校验购买资格并返回课时包。
     *
     * <p>购买是「给某个学生在某个班充课时」，所以三件事必须同时成立：
     * 套餐在售、学生在班、下单人有权代表该学生（本人或已生效的家长绑定）。
     * 其中「在班」只在下单时校验；支付回调里学生可能已退班，入账逻辑另行放行。</p>
     */
    @Override
    public AiLessonPackage resolvePurchasable(Long packageId, Long classId, Long studentUserId, Long buyerUserId) {
        if (packageId == null) {
            throw new ServiceException("请选择课时包");
        }
        if (classId == null) {
            throw new ServiceException("请选择课时入账的班级");
        }
        if (studentUserId == null || buyerUserId == null) {
            throw new ServiceException("课时归属学生不能为空");
        }
        if (!Objects.equals(studentUserId, buyerUserId)) {
            AiParentStudent relation = parentStudentMapper.selectByParentAndStudent(buyerUserId, studentUserId);
            if (relation == null) {
                throw new ServiceException("只能为自己或已绑定的孩子购买课时包");
            }
        }

        AiLessonPackage lessonPackage = packageMapper.selectByPackageId(packageId);
        if (lessonPackage == null || !AiLessonPackage.STATUS_ON.equals(lessonPackage.getStatus())) {
            throw new ServiceException("课时包不存在或已下架");
        }

        AiClass clazz = classMapper.selectByClassId(classId);
        if (clazz == null || clazz.getStatus() == null || clazz.getStatus().intValue() != CLASS_STATUS_ACTIVE) {
            throw new ServiceException("班级不存在或已解散");
        }
        AiClassMember member = classMemberMapper.selectByClassAndStudent(classId, studentUserId);
        if (member == null || member.getStatus() == null
                || member.getStatus().intValue() != MEMBER_STATUS_ACTIVE) {
            throw new ServiceException("该学生不在此班级中，无法购买课时包");
        }
        return lessonPackage;
    }

    @Override
    public void grantForPaidOrder(AiOrder order) {
        int lessons = requireLessonCount(order);
        lessonAccountService.applyTradeAdjust(order.getClassId(), order.getStudentUserId(), lessons,
                CHANGE_TYPE_PURCHASE,
                String.format("购买课时包：%s，订单 %s", order.getPlanName(), order.getOrderNo()),
                "system");
    }

    @Override
    public void assertRefundable(AiOrder order) {
        int lessons = requireLessonCount(order);
        AiClassMember member = lessonAccountService.selectMember(order.getClassId(), order.getStudentUserId());
        int remain = member == null || member.getRemainLessons() == null ? 0 : member.getRemainLessons();
        if (remain < lessons) {
            throw new ServiceException(String.format(
                    "学生本班剩余课时 %d，少于本单购买的 %d 课时，课时已被消耗，无法整单退款", remain, lessons));
        }
    }

    @Override
    public void revokeForRefundedOrder(AiOrder order, String operator) {
        int lessons = requireLessonCount(order);
        lessonAccountService.applyTradeAdjust(order.getClassId(), order.getStudentUserId(), -lessons,
                CHANGE_TYPE_REFUND,
                String.format("课时包退款冲销：%s，订单 %s", order.getPlanName(), order.getOrderNo()),
                operator);
    }

    /**
     * 读取订单中应入账的课时数。
     *
     * @throws ServiceException 订单缺少入账信息
     */
    private int requireLessonCount(AiOrder order) {
        if (order == null || order.getClassId() == null || order.getStudentUserId() == null
                || order.getLessonCount() == null || order.getLessonCount() <= 0) {
            throw new ServiceException("课时包订单缺少入账信息（班级/学生/课时数）");
        }
        return order.getLessonCount();
    }

    /**
     * 后台保存前的参数校验。
     */
    private void validate(AiLessonPackage lessonPackage) {
        if (lessonPackage == null) {
            throw new ServiceException("课时包信息不能为空");
        }
        if (lessonPackage.getPackageName() == null || lessonPackage.getPackageName().isBlank()) {
            throw new ServiceException("课时包名称不能为空");
        }
        if (lessonPackage.getLessonCount() == null || lessonPackage.getLessonCount() <= 0) {
            throw new ServiceException("课时数必须大于 0");
        }
        if (lessonPackage.getPriceAmount() == null
                || lessonPackage.getPriceAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new ServiceException("售价不能为负");
        }
    }

    private String normalizeStatus(String status) {
        return AiLessonPackage.STATUS_OFF.equals(status) ? AiLessonPackage.STATUS_OFF : AiLessonPackage.STATUS_ON;
    }
}
