package com.ruoyi.aiedu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.ruoyi.aiedu.service.IAiTeacherNotifyService;
import com.ruoyi.common.core.constant.TokenConstants;
import com.ruoyi.common.core.utils.JwtUtils;

/**
 * 教师端实时消息（SSE 端点）。
 *
 * <p>前端用 {@code new EventSource('/ai-edu/teacher/notify/subscribe?access_token=...')} 建立连接。
 * 由于浏览器 EventSource 无法自定义 Header，鉴权通过 query 参数 + 本控制器内部
 * 用 {@link JwtUtils#parseToken} 解出 userId 完成身份识别。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/teacher/notify")
public class AiTeacherNotifyController {

    @Autowired
    private IAiTeacherNotifyService notifyService;

    @GetMapping(value = "/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(@RequestParam(name = "access_token", required = false) String token) {
        Long teacherUserId = resolveUserId(token);
        return notifyService.subscribe(teacherUserId);
    }

    private Long resolveUserId(String token) {
        if (token == null || token.isEmpty()) {
            throw new com.ruoyi.common.core.exception.ServiceException("未登录");
        }
        // 支持带 / 不带 Bearer 前缀
        String raw = token.startsWith(TokenConstants.PREFIX)
                ? token.replaceFirst(TokenConstants.PREFIX, "")
                : token;
        io.jsonwebtoken.Claims claims = JwtUtils.parseToken(raw);
        if (claims == null) {
            throw new com.ruoyi.common.core.exception.ServiceException("令牌已过期或无效");
        }
        // JwtUtils 内部已将 userId / userName 写入 claim
        return Long.valueOf(JwtUtils.getUserId(claims));
    }
}
