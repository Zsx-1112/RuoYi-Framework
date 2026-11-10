package com.ruoyi.aiedu.service;

import java.util.List;

import com.ruoyi.aiedu.domain.AiLessonPackage;
import com.ruoyi.aiedu.domain.AiOrder;

/**
 * 课时包服务。
 *
 * @author ruoyi
 */
public interface IAiLessonPackageService {

    /**
     * 用户端：已上架课时包列表。
     */
    List<AiLessonPackage> listEnabled();

    /**
     * 后台：课时包列表（可按名称/状态过滤）。
     */
    List<AiLessonPackage> listAll(AiLessonPackage query);

    AiLessonPackage getById(Long packageId);

    AiLessonPackage add(AiLessonPackage lessonPackage, String username);

    AiLessonPackage update(AiLessonPackage lessonPackage, String username);

    void remove(Long packageId);

    /**
     * 校验并返回可购买的课时包。
     *
     * <p>校验链：课时包已上架 → 学生在该班在册 → 下单人可以代表该学生（本人或已生效的家长绑定）。</p>
     *
     * @param packageId     课时包ID
     * @param classId       课时入账班级
     * @param studentUserId 课时归属学生
     * @param buyerUserId   下单人
     * @return 课时包
     */
    AiLessonPackage resolvePurchasable(Long packageId, Long classId, Long studentUserId, Long buyerUserId);

    /**
     * 支付成功：把课时充入订单指定的班级账户。
     *
     * @param order 已置为已支付的订单
     */
    void grantForPaidOrder(AiOrder order);

    /**
     * 退款前置校验：课时已被消耗到不足以回冲时拒绝退款。
     *
     * @param order 课时包订单
     */
    void assertRefundable(AiOrder order);

    /**
     * 退款完成：从订单指定的班级账户回冲课时。
     *
     * @param order    课时包订单
     * @param operator 操作人账号
     */
    void revokeForRefundedOrder(AiOrder order, String operator);
}
