package com.ruoyi.aiedu.service.impl;

import java.util.Date;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.vo.AiClassVO;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.service.IAiInviteCodeService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.redis.service.RedisService;

import cn.hutool.core.util.StrUtil;

/**
 * 邀请码生命周期管理。
 *
 * <p>Redis Key 设计：
 * <ul>
 *   <li>{@code aiedu:invite:code:{CODE}} → 失效时间戳（毫秒），TTL 自动跟随</li>
 *   <li>{@code aiedu:invite:class:{classId}} → 当前 inviteCode，反查用</li>
 * </ul>
 *
 * @author ruoyi
 */
@Service
public class AiInviteCodeServiceImpl implements IAiInviteCodeService {

    private static final Logger log = LoggerFactory.getLogger(AiInviteCodeServiceImpl.class);

    private static final int CLASS_STATUS_ACTIVE = 1;
    private static final int CLASS_STATUS_DISMISSED = 0;

    private static final String CODE_KEY_PREFIX = "aiedu:invite:code:";
    private static final String CLASS_KEY_PREFIX = "aiedu:invite:class:";

    @Autowired
    private RedisService redisService;

    @Autowired
    private AiClassMapper aiClassMapper;

    /**
     * 校验邀请码是否有效（班级存在且未解散 + Redis/DB 中未过期）。
     *
     * @param inviteCode 邀请码
     * @return true 为有效
     */
    @Override
    public boolean isCodeValid(String inviteCode) {
        if (StrUtil.isBlank(inviteCode)) {
            log.debug("[invite:isCodeValid] inviteCode 为空, 直接 false");
            return false;
        }
        String code = inviteCode.trim().toUpperCase();
        AiClass cls = aiClassMapper.selectByInviteCode(code);
        if (cls == null || CLASS_STATUS_ACTIVE != cls.getStatus().intValue()) {
            log.debug("[invite:isCodeValid] 班级不存在或已解散 inviteCode={} classFound={} status={}",
                    code, cls != null, cls == null ? null : cls.getStatus());
            return false;
        }
        String key = CODE_KEY_PREFIX + code;
        Object expireTs;
        try {
            expireTs = redisService.getCacheObject(key);
        } catch (Exception e) {
            // Redis 读失败：降级为 DB 命中即有效
            log.error("[invite:isCodeValid] Redis 读 expireTs 失败, 降级为 DB 命中即有效 inviteCode={} key={} errType={} msg={}",
                    code, key, e.getClass().getName(), e.getMessage(), e);
            return true;
        }
        if (expireTs == null) {
            // Redis key 不存在，查数据库 invite_expire_at 兜底
            if (cls.getInviteExpireAt() == null) {
                // 未设置过期时间 → 永久有效
                log.debug("[invite:isCodeValid] Redis 中无 expireTs 且数据库未设置过期时间, 视为有效 inviteCode={}", code);
                return true;
            }
            boolean valid = cls.getInviteExpireAt().getTime() > System.currentTimeMillis();
            log.debug("[invite:isCodeValid] Redis 中无 expireTs, 从数据库判断 inviteCode={} inviteExpireAt={} valid={}",
                    code, cls.getInviteExpireAt(), valid);
            return valid;
        }
        try {
            long ts = Long.parseLong(expireTs.toString());
            // 如果过期时间小于等于0，表示已失效
            if (ts <= 0) {
                log.info("[invite:isCodeValid] inviteCode 已被标记为失效 code={}", code);
                return false;
            }
            boolean valid = ts > System.currentTimeMillis();
            log.debug("[invite:isCodeValid] inviteCode={} expireTs={} now={} valid={}",
                    code, ts, System.currentTimeMillis(), valid);
            return valid;
        } catch (NumberFormatException e) {
            log.warn("[invite:isCodeValid] expireTs 解析失败 inviteCode={} raw={} err={}",
                    code, expireTs, e.getMessage());
            return false;
        }
    }

    /**
     * 设置邀请码失效时间（永久有效传入 null）。
     *
     * @param teacherUserId 教师用户ID
     * @param classId       班级ID
     * @param expireAt      失效时间（null 表示永久有效）
     * @return 班级视图对象
     * @throws ServiceException 班级不存在、无权操作、班级已解散、时间不在未来
     */
    @Override
    public AiClassVO setExpireTime(Long teacherUserId, Long classId, Date expireAt) {
        log.info("[invite:setExpireTime] enter teacherUserId={} classId={} expireAt={}",
                teacherUserId, classId, expireAt);
        AiClass entity = aiClassMapper.selectByClassId(classId);
        if (entity == null) {
            log.warn("[invite:setExpireTime] reject: 班级不存在 classId={}", classId);
            throw new ServiceException("班级不存在");
        }
        if (!teacherUserId.equals(entity.getTeacherUserId())) {
            log.warn("[invite:setExpireTime] reject: 无权操作 classId={} reqTeacher={} ownerTeacher={}",
                    classId, teacherUserId, entity.getTeacherUserId());
            throw new ServiceException("无权操作该班级");
        }
        if (CLASS_STATUS_ACTIVE != entity.getStatus().intValue()) {
            log.warn("[invite:setExpireTime] reject: 班级已解散 classId={} status={}",
                    classId, entity.getStatus());
            throw new ServiceException("班级已解散");
        }

        String codeKey = CODE_KEY_PREFIX + entity.getInviteCode();
        String classKey = CLASS_KEY_PREFIX + classId;
        try {
            if (expireAt == null) {
                // 永久有效：写入 100 年后的时间戳
                long farFuture = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(36500L);
                redisService.setCacheObject(codeKey, String.valueOf(farFuture), 36500L, TimeUnit.DAYS);
                log.info("[invite:setExpireTime] 已设为永久有效 classId={} inviteCode={} codeKey={} expireTs={}",
                        classId, entity.getInviteCode(), codeKey, farFuture);
            } else {
                long ttlMs = expireAt.getTime() - System.currentTimeMillis();
                if (ttlMs <= 0) {
                    log.warn("[invite:setExpireTime] reject: 失效时间不在未来 classId={} expireAt={} now={}",
                            classId, expireAt.getTime(), System.currentTimeMillis());
                    throw new ServiceException("失效时间必须在未来");
                }
                long ttlSeconds = Math.max(1, TimeUnit.MILLISECONDS.toSeconds(ttlMs));
                redisService.setCacheObject(codeKey, String.valueOf(expireAt.getTime()), ttlSeconds, TimeUnit.SECONDS);
                log.info("[invite:setExpireTime] 已设置定时失效 classId={} inviteCode={} codeKey={} expireTs={} ttlSeconds={}",
                        classId, entity.getInviteCode(), codeKey, expireAt.getTime(), ttlSeconds);
            }
            redisService.setCacheObject(classKey, entity.getInviteCode(), 36500L, TimeUnit.DAYS);
            log.info("[invite:setExpireTime] class→code 索引已写入 classKey={} inviteCode={}", classKey, entity.getInviteCode());

            // 持久化过期时间到数据库
            Date now = new Date();
            aiClassMapper.updateInviteExpireAt(classId, expireAt, now);
            log.info("[invite:setExpireTime] 数据库 invite_expire_at 已更新 classId={} expireAt={}", classId, expireAt);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            // Redis 写失败：可能影响校验，但数据库里仍能查到班级
            log.error("[invite:setExpireTime] Redis 写入失败 classId={} inviteCode={} errType={} msg={}",
                    classId, entity.getInviteCode(), e.getClass().getName(), e.getMessage(), e);
            throw new ServiceException("设置失效时间失败，请稍后重试");
        }

        AiClassVO vo = new AiClassVO();
        vo.setClassId(entity.getClassId());
        vo.setClassName(entity.getClassName());
        vo.setInviteCode(entity.getInviteCode());
        vo.setExpireAt(expireAt);
        log.info("[invite:setExpireTime] done classId={} expireAt={}", classId, expireAt);
        return vo;
    }

    /**
     * 使班级的邀请码失效（解散班级时调用）。
     *
     * @param classId    班级ID
     * @param inviteCode 邀请码
     */
    @Override
    public void invalidateClass(Long classId, String inviteCode) {
        log.info("[invite:invalidateClass] enter classId={} inviteCode={}", classId, inviteCode);
        if (StrUtil.isBlank(inviteCode)) {
            log.warn("[invite:invalidateClass] inviteCode 为空, 跳过 classId={}", classId);
            return;
        }
        String codeKey = CODE_KEY_PREFIX + inviteCode.trim().toUpperCase();
        String classKey = CLASS_KEY_PREFIX + classId;
        try {
            // 写入"已失效"标记（expireTs = 0），保留 key 7 天便于审计
            redisService.setCacheObject(codeKey, "0", 7L, TimeUnit.DAYS);
            redisService.deleteObject(classKey);
        } catch (Exception e) {
            // 缓存仅用于加速校验，写失败降级为 DB 查询，不阻断解散流程
            log.error("[invite:invalidateClass] Redis 写入失败 classId={} inviteCode={} errType={} msg={}",
                    classId, inviteCode, e.getClass().getName(), e.getMessage(), e);
        }
        // DB 清理必须成功：失败时向上抛出，交由解散班级的事务回滚，避免缓存与库不一致
        aiClassMapper.updateInviteExpireAt(classId, null, new Date());
        log.info("[invite:invalidateClass] done classId={} inviteCode={} codeKey={} (expireTs=0, 7 天审计保留, invite_expire_at 已清除)",
                classId, inviteCode, codeKey);
    }
}
