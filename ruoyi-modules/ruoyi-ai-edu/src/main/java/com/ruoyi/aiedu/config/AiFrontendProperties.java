package com.ruoyi.aiedu.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * AI 教育模块前端接入配置。
 *
 * <p>用于生成学生扫码加入的 URL。
 *
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "aiedu.frontend")
public class AiFrontendProperties {

    /**
     * 前端 PC 站点根地址，例如 https://edu.example.com
     */
    private String siteUrl = "https://edu.example.com";
    /**
     * 学生加入班级页路径，相对于站点根
     */
    private String joinPath = "/ai-edu/student/join";

    public String getSiteUrl() {
        return siteUrl;
    }

    public void setSiteUrl(String siteUrl) {
        this.siteUrl = siteUrl;
    }

    public String getJoinPath() {
        return joinPath;
    }

    public void setJoinPath(String joinPath) {
        this.joinPath = joinPath;
    }

    /**
     * 拼接出完整邀请 URL，例如 https://edu.example.com/ai-edu/student/join?code=ABC12345
     */
    public String buildJoinUrl(String inviteCode) {
        String base = siteUrl == null ? "" : siteUrl.trim();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        String path = joinPath == null ? "" : joinPath.trim();
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        return base + path + "?code=" + inviteCode;
    }
}
