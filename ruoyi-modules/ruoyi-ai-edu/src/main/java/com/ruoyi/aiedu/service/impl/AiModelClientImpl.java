package com.ruoyi.aiedu.service.impl;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import com.ruoyi.aiedu.config.AiModelProperties;
import com.ruoyi.aiedu.service.IAiModelClient;

/**
 * AI大模型客户端实现。
 *
 * @author ruoyi
 */
@Service
public class AiModelClientImpl implements IAiModelClient {
    private static final String API_MODE_CHAT = "chat";
    private static final String API_MODE_RESPONSES = "responses";
    private static final String RESPONSE_STREAM_DONE = "[DONE]";

    private static final Logger log = LoggerFactory.getLogger(AiModelClientImpl.class);

    @Autowired
    private AiModelProperties properties;

    @Autowired
    private RestTemplate aiRestTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 非流式调用 AI 大模型，获取完整回复。
     *
     * @param systemPrompt 系统提示词
     * @param userPrompt   用户提示词
     * @param fallbackText AI 不可用时降级返回的文案
     * @return AI 回复文本
     */
    @Override
    @SuppressWarnings("unchecked")
    public String complete(String systemPrompt, String userPrompt, String fallbackText) {
        if (!properties.isEnabled() || !isValidKey(properties.getApiKey())) {
            return fallbackText;
        }
        try {
            String apiMode = resolveApiMode(properties.getApiMode());
            String requestUrl = resolveRequestUrl(properties.getBaseUrl(), apiMode);
            HttpHeaders headers = createHeaders();

            Map<String, Object> body = buildRequestBody(apiMode, systemPrompt, userPrompt, false);

            ResponseEntity<Map> response = aiRestTemplate.postForEntity(requestUrl,
                    new HttpEntity<>(body, headers), Map.class);
            Map<String, Object> payload = response.getBody();
            if (payload == null) {
                return fallbackText;
            }
            String text = extractText(payload, apiMode).trim();
            return StringUtils.hasText(text) ? text : fallbackText;
        } catch (Exception ex) {
            log.warn("AI模型调用失败，已启用本地降级文案, url={}", safeBaseUrl(), ex);
            return fallbackText;
        }
    }

    /**
     * 流式调用 AI 大模型，通过回调逐段返回回复内容。
     *
     * @param systemPrompt  系统提示词
     * @param userPrompt    用户提示词
     * @param fallbackText  AI 不可用时降级文案
     * @param deltaConsumer 流式片段回调消费者
     * @return 完整回复文本
     */
    @Override
    public String streamComplete(String systemPrompt, String userPrompt, String fallbackText, Consumer<String> deltaConsumer) {
        if (!properties.isEnabled() || !isValidKey(properties.getApiKey())) {
            emitFallbackDelta(deltaConsumer, fallbackText);
            return fallbackText;
        }
        String apiMode = resolveApiMode(properties.getApiMode());
        if (!API_MODE_RESPONSES.equals(apiMode)) {
            String text = complete(systemPrompt, userPrompt, fallbackText);
            emitFallbackDelta(deltaConsumer, text);
            return text;
        }
        // 已向客户端吐出过内容后不能再拼降级文案：流式接口（NDJSON）边收边 flush，
        // 兜底文案会紧跟在半截正文后面返回，用户看到的是"半段真话+套话"。
        boolean[] deltaEmitted = {false};
        try {
            return streamResponses(systemPrompt, userPrompt, fallbackText, deltaConsumer, deltaEmitted);
        } catch (Exception ex) {
            if (deltaEmitted[0]) {
                // 已向客户端输出部分正文，不能再拼降级文案；
                // 交由上层发 error 事件，客户端可明确提示中断并重试
                log.warn("AI流式响应中断（已输出部分内容），放弃降级文案: {}", ex.toString());
                throw new com.ruoyi.common.core.exception.ServiceException("AI流式响应中断，请重试");
            }
            log.warn("AI模型流式调用失败，已启用本地降级文案, url={}", safeBaseUrl(), ex);
            emitFallbackDelta(deltaConsumer, fallbackText);
            return fallbackText;
        }
    }

    /**
     * 安全的日志 URL：去掉 query 串，避免 key-in-URL 形态的网关把密钥写进日志。
     */
    private String safeBaseUrl() {
        String url = properties.getBaseUrl();
        if (url == null) {
            return "";
        }
        int q = url.indexOf('?');
        return q < 0 ? url : url.substring(0, q);
    }

    /**
     * 构建请求头（JSON + Bearer 认证）。
     *
     * @return 请求头
     */
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(properties.getApiKey());
        return headers;
    }


    /**
     * 构建请求体（非流式）。
     */
    private Map<String, Object> buildRequestBody(String apiMode, String systemPrompt, String userPrompt) {
        return buildRequestBody(apiMode, systemPrompt, userPrompt, false);
    }


    /**
     * 构建请求体，支持流式/非流式模式。
     *
     * @param apiMode      API 模式（chat / responses）
     * @param systemPrompt 系统提示词
     * @param userPrompt   用户提示词
     * @param stream       是否流式
     * @return 请求体
     */
    private Map<String, Object> buildRequestBody(String apiMode, String systemPrompt, String userPrompt, boolean stream) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", properties.getModel());
        body.put("temperature", 0.4D);
        if (API_MODE_RESPONSES.equals(apiMode)) {
            List<Map<String, String>> messages = buildMessages(systemPrompt, userPrompt);
            body.put("instructions", messages.get(0).get("content"));
            body.put("input", userPrompt);
            if (stream) {
                body.put("stream", true);
            }
            return body;
        }
        body.put("messages", buildMessages(systemPrompt, userPrompt));
        return body;
    }

    /**
     * 构建 system + user 消息列表。
     */
    private List<Map<String, String>> buildMessages(String systemPrompt, String userPrompt) {
        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> system = new HashMap<>();
        system.put("role", "system");
        system.put("content", StringUtils.hasText(systemPrompt) ? systemPrompt : "你是一名资深的K12教师。");
        messages.add(system);

        Map<String, String> user = new HashMap<>();
        user.put("role", "user");
        user.put("content", userPrompt);
        messages.add(user);
        return messages;
    }

    /**
     * 检查 API Key 是否有效。
     */
    private boolean isValidKey(String apiKey) {
        return StringUtils.hasText(apiKey);
    }

    /**
     * AI 服务是否可用（已启用且密钥合法）。
     *
     * @return true 表示当前具备真实调用条件
     */
    @Override
    public boolean isAvailable() {
        return properties.isEnabled() && isValidKey(properties.getApiKey());
    }

    /**
     * 解析 API 模式（chat / responses）。
     */
    private String resolveApiMode(String apiMode) {
        if (StringUtils.hasText(apiMode) && API_MODE_RESPONSES.equalsIgnoreCase(apiMode.trim())) {
            return API_MODE_RESPONSES;
        }
        return API_MODE_CHAT;
    }

    /**
     * 拼接请求 URL（支持 chat/completions 和 responses 端点）。
     */
    private String resolveRequestUrl(String baseUrl, String apiMode) {
        String requestUrl = StringUtils.hasText(baseUrl) ? baseUrl.trim() : "";
        if (!StringUtils.hasText(requestUrl)) {
            return API_MODE_RESPONSES.equals(apiMode) ? "https://api.openai.com/v1/responses"
                    : "https://api.openai.com/v1/chat/completions";
        }
        if (requestUrl.endsWith("/chat/completions") || requestUrl.endsWith("/responses")) {
            return requestUrl;
        }
        if (requestUrl.endsWith("/")) {
            requestUrl = requestUrl.substring(0, requestUrl.length() - 1);
        }
        if (requestUrl.endsWith("/v1")) {
            return requestUrl + (API_MODE_RESPONSES.equals(apiMode) ? "/responses" : "/chat/completions");
        }
        return requestUrl + (API_MODE_RESPONSES.equals(apiMode) ? "/v1/responses" : "/v1/chat/completions");
    }

    /**
     * 从响应体中提取文本（兼容 chat 和 responses 模式）。
     */
    private String extractText(Map<String, Object> payload, String apiMode) {
        if (API_MODE_RESPONSES.equals(apiMode)) {
            String outputText = valueAsText(payload.get("output_text"));
            if (StringUtils.hasText(outputText)) {
                return outputText;
            }
            outputText = extractResponsesOutputText(payload.get("output"));
            if (StringUtils.hasText(outputText)) {
                return outputText;
            }
        }
        return extractChatCompletionText(payload);
    }

    /**
     * 从 chat 模式的 choices 中提取文本。
     */
    private String extractChatCompletionText(Map<String, Object> payload) {
        Object choicesValue = payload.get("choices");
        if (!(choicesValue instanceof List<?>)) {
            return "";
        }
        List<?> choices = (List<?>) choicesValue;
        if (choices.isEmpty() || !(choices.get(0) instanceof Map<?, ?>)) {
            return "";
        }
        Map<?, ?> first = (Map<?, ?>) choices.get(0);
        Object messageValue = first.get("message");
        if (!(messageValue instanceof Map<?, ?>)) {
            return "";
        }
        Map<?, ?> message = (Map<?, ?>) messageValue;
        return extractContentText(message.get("content"));
    }

    /**
     * 从 responses 模式的 output 数组中提取文本。
     */
    private String extractResponsesOutputText(Object outputValue) {
        if (!(outputValue instanceof List<?>)) {
            return "";
        }
        StringBuilder text = new StringBuilder();
        for (Object outputItem : (List<?>) outputValue) {
            if (!(outputItem instanceof Map<?, ?>)) {
                continue;
            }
            Map<?, ?> output = (Map<?, ?>) outputItem;
            String contentText = extractContentText(output.get("content"));
            if (StringUtils.hasText(contentText)) {
                text.append(contentText);
            }
        }
        return text.toString();
    }

    /**
     * 从 content 字段提取文本（支持字符串和数组格式）。
     */
    private String extractContentText(Object contentValue) {
        if (contentValue instanceof String) {
            return String.valueOf(contentValue);
        }
        if (!(contentValue instanceof List<?>)) {
            return valueAsText(contentValue);
        }
        StringBuilder text = new StringBuilder();
        for (Object item : (List<?>) contentValue) {
            if (item instanceof Map<?, ?>) {
                Map<?, ?> content = (Map<?, ?>) item;
                String itemText = valueAsText(content.get("text"));
                if (!StringUtils.hasText(itemText)) {
                    itemText = valueAsText(content.get("output_text"));
                }
                if (StringUtils.hasText(itemText)) {
                    text.append(itemText);
                }
            } else if (item instanceof String) {
                text.append(String.valueOf(item));
            }
        }
        return text.toString();
    }

    /**
     * 流式调用 responses API，逐个处理事件流。
     */
    private String streamResponses(String systemPrompt, String userPrompt, String fallbackText,
                                   Consumer<String> deltaConsumer, boolean[] deltaEmitted) {
        String requestUrl = resolveRequestUrl(properties.getBaseUrl(), API_MODE_RESPONSES);
        HttpHeaders headers = createHeaders();
        headers.setAccept(List.of(MediaType.TEXT_EVENT_STREAM, MediaType.APPLICATION_JSON));
        Map<String, Object> body = buildRequestBody(API_MODE_RESPONSES, systemPrompt, userPrompt, true);
        StringBuilder builder = new StringBuilder();
        boolean[] streamDone = {false};
        aiRestTemplate.execute(requestUrl, HttpMethod.POST, request -> {
            request.getHeaders().putAll(headers);
            objectMapper.writeValue(request.getBody(), body);
        }, response -> {
            readStreamResponse(response, builder, deltaConsumer, deltaEmitted, streamDone);
            return null;
        });
        // 没有看到终止事件说明流被截断（连接中断/上游超时但未抛异常）。
        // 半截回答不能当作完整结果返回并入库，否则用户拿到残缺教案且无从察觉。
        if (!streamDone[0]) {
            throw new IllegalStateException("AI流式响应缺少终止事件，已中断");
        }
        String text = builder.toString().trim();
        return StringUtils.hasText(text) ? text : fallbackText;
    }

    /**
     * 读取流式响应体的每一行。
     */
    private void readStreamResponse(ClientHttpResponse response, StringBuilder builder, Consumer<String> deltaConsumer,
                                   boolean[] deltaEmitted, boolean[] streamDone) throws java.io.IOException {
        try (InputStream inputStream = response.getBody();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                handleStreamLine(line, builder, deltaConsumer, deltaEmitted, streamDone);
            }
        }
    }

    /**
     * 处理 SSE 事件行，提取 data 并解析 delta。
     */
    private void handleStreamLine(String line, StringBuilder builder, Consumer<String> deltaConsumer,
                                  boolean[] deltaEmitted, boolean[] streamDone) throws java.io.IOException {
        String content = String.valueOf(line == null ? "" : line).trim();
        if (!StringUtils.hasText(content)) {
            return;
        }
        if (!content.startsWith("data:")) {
            return;
        }
        String payload = content.substring(5).trim();
        if (!StringUtils.hasText(payload)) {
            return;
        }
        if (RESPONSE_STREAM_DONE.equals(payload)) {
            streamDone[0] = true;
            return;
        }
        JsonNode node = objectMapper.readTree(payload);
        String eventType = node.path("type").asText("");
        if ("response.completed".equals(eventType) || "response.done".equals(eventType)) {
            streamDone[0] = true;
        }
        if ("response.failed".equals(eventType) || "response.incomplete".equals(eventType)) {
            // 上游显式报错的终止事件同样视为流终止，交由截断检查判定失败
            streamDone[0] = true;
            log.warn("AI流式响应上游异常事件: {}", payload);
        }
        String delta = extractResponsesDelta(node, builder.length() == 0);
        if (!StringUtils.hasText(delta)) {
            return;
        }
        builder.append(delta);
        if (deltaConsumer != null) {
            deltaConsumer.accept(delta);
            deltaEmitted[0] = true;
        }
    }

    /**
     * 从 responses 模式的流式事件节点中提取 delta 内容。
     */
    private String extractResponsesDelta(JsonNode node, boolean allowDoneText) {
        if (node == null || node.isMissingNode()) {
            return "";
        }
        String type = node.path("type").asText("");
        if ("response.output_text.delta".equals(type)) {
            return node.path("delta").asText("");
        }
        if (allowDoneText && "response.output_text.done".equals(type)) {
            return node.path("text").asText("");
        }
        return "";
    }

    /**
     * 向消费者发送降级文案。
     */
    private void emitFallbackDelta(Consumer<String> deltaConsumer, String text) {
        if (deltaConsumer != null && StringUtils.hasText(text)) {
            deltaConsumer.accept(text);
        }
    }

    /**
     * 安全转字符串（null 返回空串）。
     */
    private String valueAsText(Object value) {
        return value == null ? "" : String.valueOf(value);
    }
}
