package com.ruoyi.aiedu.service;

import java.util.function.Consumer;

/**
 * AI大模型客户端。
 *
 * @author ruoyi
 */
public interface IAiModelClient {
    /**
     * 调用大模型生成文本。
     *
     * @param systemPrompt 系统提示词
     * @param userPrompt   用户提示词
     * @param fallbackText 降级文案
     * @return 生成文本
     */
    String complete(String systemPrompt, String userPrompt, String fallbackText);

    String streamComplete(String systemPrompt, String userPrompt, String fallbackText, Consumer<String> deltaConsumer);

    /**
     * AI 服务当前是否可用（已启用且密钥合法）。
     * <p>
     * {@link #complete} 在异常时会静默返回 fallbackText，调用方无法区分
     * "AI 不可用"与"AI 返回了不可用内容"。涉及要落库的能力（如 AI 预批改）
     * 应先判可用性，避免把降级文案当成真实 AI 结果写入业务表。
     *
     * @return true 表示已启用且密钥合法
     */
    boolean isAvailable();
}
