package com.ruoyi.aiedu.domain;

/**
 * 服务端导出的文件内容。
 *
 * @author ruoyi
 */
public class AiExportFile {
    private final String fileName;
    private final String contentType;
    private final byte[] content;

    public AiExportFile(String fileName, String contentType, byte[] content) {
        this.fileName = fileName;
        this.contentType = contentType;
        this.content = content;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public byte[] getContent() {
        return content;
    }
}
