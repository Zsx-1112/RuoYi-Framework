package com.ruoyi.aiedu.service.impl;

import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.aiedu.config.AiFrontendProperties;
import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.vo.AiClassInviteVO;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.service.IAiClassInviteService;
import com.ruoyi.aiedu.service.IAiInviteCodeService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.redis.service.RedisService;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.extra.qrcode.QrConfig;

/**
 * 班级邀请二维码服务实现。
 *
 * <p>使用 Hutool + ZXing 生成 PNG 格式二维码，返回 Base64 字符串。
 *
 * @author ruoyi
 */
@Service
public class AiClassInviteServiceImpl implements IAiClassInviteService {

    private static final Logger log = LoggerFactory.getLogger(AiClassInviteServiceImpl.class);

    private static final int CLASS_STATUS_ACTIVE = 1;
    private static final int QR_MIN_SIZE = 120;
    private static final int QR_MAX_SIZE = 800;
    private static final int INVITE_CODE_LENGTH = 8;
    private static final int MAX_INVITE_RETRY = 10;
    private static final String CODE_KEY_PREFIX = "aiedu:invite:code:";
    private static final String TEACHER_CLASS_CACHE_PREFIX = "aiedu:teacher:classes:";

    @Autowired
    private AiClassMapper aiClassMapper;

    @Autowired
    private AiFrontendProperties aiFrontendProperties;

    @Autowired
    private IAiInviteCodeService aiInviteCodeService;

    @Autowired
    private RedisService redisService;

    /**
     * 构建班级邀请二维码。
     * <p>
     * 校验教师身份和班级状态后，检查邀请码是否过期，若过期则重新生成。
     * 最终生成包含邀请信息的二维码 PNG 图片，并以 Base64 编码形式返回。
     *
     * @param teacherUserId 教师用户ID，用于校验操作权限
     * @param classId       班级ID，指定生成邀请的班级
     * @param width         二维码图片宽度（像素），自动限制在 [{@link #QR_MIN_SIZE}, {@link #QR_MAX_SIZE}] 范围内
     * @return 包含班级信息、邀请码、邀请URL和二维码Base64数据的 {@link AiClassInviteVO}
     * @throws ServiceException 当班级ID为空、班级不存在、非班级教师或班级已解散时抛出
     */
    @Override
    public AiClassInviteVO buildInvite(Long teacherUserId, Long classId, int width) {
        if (classId == null) {
            throw new ServiceException("班级ID不能为空");
        }
        int safeWidth = Math.max(QR_MIN_SIZE, Math.min(QR_MAX_SIZE, width));

        // 校验班级存在性、教师权限及班级状态
        AiClass cls = aiClassMapper.selectByClassId(classId);
        if (cls == null) {
            throw new ServiceException("班级不存在");
        }
        if (!teacherUserId.equals(cls.getTeacherUserId())) {
            throw new ServiceException("你不是该班级的教师，无权生成邀请码");
        }
        if (CLASS_STATUS_ACTIVE != cls.getStatus().intValue()) {
            throw new ServiceException("班级已解散，无法生成邀请");
        }

        // 检查当前邀请码是否过期，如果过期则重新生成
        String inviteCode = cls.getInviteCode();
        if (isCodeExpired(inviteCode)) {
            log.info("[invite:buildInvite] 邀请码已过期，重新生成 classId={} oldCode={}", classId, inviteCode);
            inviteCode = regenerateInviteCode(cls);
        }

        String inviteUrl = aiFrontendProperties.buildJoinUrl(inviteCode);
        // 生成 PNG 到临时文件，再读 Base64
        QrConfig config = QrConfig.create()
                .setWidth(safeWidth)
                .setHeight(safeWidth)
                .setMargin(2);
        java.io.File tmp = FileUtil.createTempFile("ai-edu-invite-", ".png", true);
        try {
            QrCodeUtil.generate(inviteUrl, config, tmp);
            String base64 = java.util.Base64.getEncoder().encodeToString(FileUtil.readBytes(tmp));
            AiClassInviteVO vo = new AiClassInviteVO();
            vo.setClassId(cls.getClassId());
            vo.setClassName(cls.getClassName());
            vo.setInviteCode(inviteCode);
            vo.setInviteUrl(inviteUrl);
            vo.setQrCodeBase64(base64);
            vo.setMimeType("image/png");
            return vo;
        } finally {
            FileUtil.del(tmp);
        }
    }

    /**
     * 检查邀请码是否已过期
     */
    private boolean isCodeExpired(String inviteCode) {
        if (inviteCode == null || inviteCode.trim().isEmpty()) {
            return true;
        }
        String code = inviteCode.trim().toUpperCase();
        String key = CODE_KEY_PREFIX + code;
        try {
            Object expireTs = redisService.getCacheObject(key);
            if (expireTs == null) {
                // Redis key 不存在，查数据库兜底
                AiClass cls = aiClassMapper.selectByInviteCode(code);
                if (cls == null || cls.getInviteExpireAt() == null) {
                    // 数据库中无记录或未设置过期时间 → 永久有效
                    return false;
                }
                // 有设置过期时间，判断是否已过期
                return cls.getInviteExpireAt().getTime() <= System.currentTimeMillis();
            }
            long ts = Long.parseLong(expireTs.toString());
            return ts <= 0 || ts < System.currentTimeMillis();
        } catch (Exception e) {
            log.error("[invite:isCodeExpired] Redis 读取失败 inviteCode={} err={}", inviteCode, e.getMessage());
            return false;
        }
    }

    /**
     * 重新生成邀请码并更新数据库和Redis
     */
    private String regenerateInviteCode(AiClass cls) {
        String newCode = generateUniqueInviteCode();
        String oldCode = cls.getInviteCode();

        // 更新数据库
        aiClassMapper.updateInviteCode(cls.getClassId(), newCode, new java.util.Date());

        // 将旧邀请码标记为失效
        if (oldCode != null) {
            String oldKey = CODE_KEY_PREFIX + oldCode.trim().toUpperCase();
            try {
                redisService.setCacheObject(oldKey, "0", 7L, TimeUnit.DAYS);
                log.info("[invite:regenerateInviteCode] 旧邀请码已标记为失效 oldCode={} newCode={}", oldCode, newCode);
            } catch (Exception e) {
                log.error("[invite:regenerateInviteCode] 标记旧邀请码失效失败 oldCode={} err={}", oldCode, e.getMessage());
            }
        }

        // 为新邀请码设置默认永久有效（100年后）
        String newKey = CODE_KEY_PREFIX + newCode;
        long farFuture = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(36500L);
        try {
            redisService.setCacheObject(newKey, String.valueOf(farFuture), 36500L, TimeUnit.DAYS);
            log.info("[invite:regenerateInviteCode] 新邀请码已写入Redis newCode={} expireTs={}", newCode, farFuture);
        } catch (Exception e) {
            log.error("[invite:regenerateInviteCode] 写入Redis失败 newCode={} err={}", newCode, e.getMessage());
        }

        // 更新班级→邀请码反查索引
        String classKey = "aiedu:invite:class:" + cls.getClassId();
        try {
            redisService.setCacheObject(classKey, newCode, 36500L, TimeUnit.DAYS);
            log.info("[invite:regenerateInviteCode] class→code 索引已更新 classId={} newCode={}", cls.getClassId(), newCode);
        } catch (Exception e) {
            log.error("[invite:regenerateInviteCode] 更新 class→code 索引失败 classId={} err={}", cls.getClassId(), e.getMessage());
        }

        // 清除教师班级列表缓存，避免列表中显示旧邀请码
        evictTeacherClassCache(cls.getTeacherUserId());

        return newCode;
    }

    /**
     * 清除教师班级列表缓存
     */
    private void evictTeacherClassCache(Long teacherUserId) {
        if (teacherUserId == null) {
            return;
        }
        String key = TEACHER_CLASS_CACHE_PREFIX + teacherUserId;
        try {
            redisService.deleteObject(key);
            log.info("[invite:evictTeacherClassCache] 缓存已失效 key={}", key);
        } catch (Exception e) {
            log.error("[invite:evictTeacherClassCache] Redis 删除失败 key={} err={}", key, e.getMessage());
        }
    }

    /**
     * 生成8位不重复邀请码
     */
    private String generateUniqueInviteCode() {
        for (int i = 0; i < MAX_INVITE_RETRY; i++) {
            String code = RandomUtil.randomString("ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789", INVITE_CODE_LENGTH);
            if (aiClassMapper.selectByInviteCode(code) == null) {
                return code;
            }
        }
        throw new ServiceException("邀请码生成失败，请稍后重试");
    }
}
