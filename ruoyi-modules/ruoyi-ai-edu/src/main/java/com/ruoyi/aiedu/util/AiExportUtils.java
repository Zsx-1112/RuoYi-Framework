package com.ruoyi.aiedu.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.ruoyi.aiedu.domain.AiExportFile;

/**
 * 导出文件的 HTTP 响应构造工具。
 *
 * @author ruoyi
 */
public final class AiExportUtils {

    private AiExportUtils() {
    }

    /**
     * 构造带下载文件名的响应。
     * <p>
     * 文件名使用 RFC 5987 的 {@code filename*} 形式，中文文件名不会乱码；
     * 同时保留 ASCII 兜底名，兼容个别不识别 {@code filename*} 的客户端。
     *
     * @param file 导出文件
     * @return 下载响应
     */
    public static ResponseEntity<byte[]> respond(AiExportFile file) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(file.getContentType()));
        headers.setContentLength(file.getContent().length);
        String encodedName = URLEncoder.encode(file.getFileName(), StandardCharsets.UTF_8).replace("+", "%20");
        // ASCII 兜底名：非 ASCII 字符替换为下划线，但保留扩展名
        String fallbackName = file.getFileName().replaceAll("[^\\x20-\\x7E]", "_");
        headers.set(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + fallbackName.replace("\"", "_") + "\"; filename*=UTF-8''" + encodedName);
        return new ResponseEntity<>(file.getContent(), headers, HttpStatus.OK);
    }
}
