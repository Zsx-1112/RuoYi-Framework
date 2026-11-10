package com.ruoyi.aiedu.controller;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.ruoyi.aiedu.domain.dto.AiLessonGenerateDTO;
import com.ruoyi.aiedu.domain.dto.AiLessonUpdateDTO;
import com.ruoyi.aiedu.domain.vo.AiLessonGenerateVO;
import com.ruoyi.aiedu.limiter.AiRateLimiter;
import com.ruoyi.aiedu.service.IAiExportService;
import com.ruoyi.aiedu.service.IAiLessonService;
import com.ruoyi.aiedu.util.AiExportUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.utils.SecurityUtils;

/**
 * AI备课接口。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/lesson")
public class AiLessonController extends BaseController {
    private static final Logger log = LoggerFactory.getLogger(AiLessonController.class);

    @Autowired
    private IAiLessonService lessonService;

    @Autowired
    private IAiExportService exportService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AiRateLimiter aiRateLimiter;

    @PostMapping("/generate")
    public AjaxResult generate(@Validated @RequestBody AiLessonGenerateDTO dto) {
        aiRateLimiter.enter("ai:lesson:generate");
        return success(lessonService.generate(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }


    @PostMapping(value = "/generate/stream", produces = "application/x-ndjson;charset=UTF-8")
    public StreamingResponseBody generateStream(@Validated @RequestBody AiLessonGenerateDTO dto,
                                                HttpServletResponse response) {
        aiRateLimiter.enter("ai:lesson:generate");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/x-ndjson;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-transform");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("X-Accel-Buffering", "no");
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        return outputStream -> {
            try {
                writeStreamEvent(outputStream, buildStatusEvent("已接收生成请求"));
                AiLessonGenerateVO result = lessonService.generateStream(userId, username, dto, event -> {
                    try {
                        writeStreamEvent(outputStream, event);
                    } catch (IOException ex) {
                        throw new UncheckedIOException(ex);
                    }
                });
                writeStreamEvent(outputStream, buildResultEvent(result));
            } catch (UncheckedIOException ex) {
                throw ex.getCause();
            } catch (Exception ex) {
                log.error("教案流式生成失败, userId={} lessonTitle={}", userId, dto.getLessonTitle(), ex);
                try {
                    writeStreamEvent(outputStream, buildErrorEvent(ex.getMessage()));
                } catch (IOException ioEx) {
                    ex.addSuppressed(ioEx);
                    log.warn("教案流式生成失败且错误事件写入失败", ex);
                }
            }
        };
    }

    private Map<String, Object> buildStatusEvent(String message) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("type", "status");
        event.put("message", normalizeMessage(message));
        return event;
    }

    private Map<String, Object> buildResultEvent(AiLessonGenerateVO result) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("type", "result");
        event.put("data", result);
        return event;
    }

    private Map<String, Object> buildErrorEvent(String message) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("type", "error");
        event.put("message", normalizeMessage(message));
        return event;
    }

    private String normalizeMessage(String message) {
        return StringUtils.hasText(message) ? message : "教案生成失败，请稍后重试";
    }

    private void writeStreamEvent(OutputStream outputStream, Map<String, Object> event) throws IOException {
        outputStream.write(objectMapper.writeValueAsString(event).getBytes(StandardCharsets.UTF_8));
        outputStream.write('\n');
        outputStream.flush();
    }
    // ========== AI-MODIFIED-END ==========

    @GetMapping("/detail/{recordId}")
    public AjaxResult detail(@PathVariable Long recordId) {
        return success(lessonService.detail(SecurityUtils.getUserId(), recordId));
    }

    /**
     * 服务端导出教案。
     *
     * @param recordId 教案记录ID
     * @param format   文件格式：doc（默认，Word 可直接打开）或 txt
     * @return 下载响应
     */
    @GetMapping("/export/{recordId}")
    public ResponseEntity<byte[]> export(@PathVariable Long recordId,
                                         @RequestParam(defaultValue = "doc") String format) {
        return AiExportUtils.respond(exportService.exportLesson(SecurityUtils.getUserId(), recordId, format));
    }

    @PostMapping("/updateResult")
    public AjaxResult updateResult(@Validated @RequestBody AiLessonUpdateDTO dto) {
        return success(lessonService.updateResult(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }
}
