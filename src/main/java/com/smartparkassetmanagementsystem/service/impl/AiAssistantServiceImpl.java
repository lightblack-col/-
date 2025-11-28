package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartparkassetmanagementsystem.config.AiProperties;
import com.smartparkassetmanagementsystem.dto.AiChatResponse;
import com.smartparkassetmanagementsystem.entity.BizAssetBorrow;
import com.smartparkassetmanagementsystem.entity.BizAssetRepair;
import com.smartparkassetmanagementsystem.entity.BizBooking;
import com.smartparkassetmanagementsystem.entity.BizPurchaseRequest;
import com.smartparkassetmanagementsystem.entity.SysAsset;
import com.smartparkassetmanagementsystem.mapper.BizAssetBorrowMapper;
import com.smartparkassetmanagementsystem.mapper.BizAssetRepairMapper;
import com.smartparkassetmanagementsystem.mapper.BizBookingMapper;
import com.smartparkassetmanagementsystem.mapper.BizPurchaseRequestMapper;
import com.smartparkassetmanagementsystem.mapper.SysAssetMapper;
import com.smartparkassetmanagementsystem.service.AiAssistantService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.List;
import java.util.Map;

/**
 * AI 助手服务实现
 */
@Service
public class AiAssistantServiceImpl implements AiAssistantService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.CHINA);

    private final AiProperties aiProperties;
    private final SysAssetMapper assetMapper;
    private final BizPurchaseRequestMapper purchaseRequestMapper;
    private final BizAssetBorrowMapper assetBorrowMapper;
    private final BizAssetRepairMapper assetRepairMapper;
    private final BizBookingMapper bookingMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    public AiAssistantServiceImpl(AiProperties aiProperties,
                                  SysAssetMapper assetMapper,
                                  BizPurchaseRequestMapper purchaseRequestMapper,
                                  BizAssetBorrowMapper assetBorrowMapper,
                                  BizAssetRepairMapper assetRepairMapper,
                                  BizBookingMapper bookingMapper) {
        this.aiProperties = aiProperties;
        this.assetMapper = assetMapper;
        this.purchaseRequestMapper = purchaseRequestMapper;
        this.assetBorrowMapper = assetBorrowMapper;
        this.assetRepairMapper = assetRepairMapper;
        this.bookingMapper = bookingMapper;
    }

    @Override
    public AiChatResponse chat(String message) {
        if (StringUtils.isBlank(message)) {
            return AiChatResponse.builder()
                .reply("你好，我是智慧园区 AI 助手，请输入问题或分析需求。")
                .source("fallback")
                .build();
        }

        // 数据分析优先
        if (needDataAnalysis(message)) {
            String context = buildDataContext(message);
            if (aiProperties.isEnabled() && hasValidModelConfig()) {
                return callModelWithContext(message, context);
            }
            return buildTemplateAnalysis(context);
        }

        // 调用模型
        if (aiProperties.isEnabled()
                && StringUtils.isNotBlank(aiProperties.getBaseUrl())
                && StringUtils.isNotBlank(aiProperties.getApiKey())
                && StringUtils.isNotBlank(aiProperties.getModel())) {
            try {
                return callExternalModel(message);
            } catch (Exception ex) {
                return AiChatResponse.builder()
                    .reply("外部模型调用失败：" + ex.getMessage())
                    .source("error")
                    .build();
            }
        }

        return AiChatResponse.builder()
            .reply("当前未配置外部大模型，我可以为你提供基础数据分析。可以尝试询问：“资产概况”、“预约情况” 等。")
            .source("fallback")
            .build();
    }

    private boolean needDataAnalysis(String message) {
        String lower = message.toLowerCase(Locale.ROOT);
        return StringUtils.containsAny(lower,
            "资产", "asset", "预约", "booking", "申购", "采购",
            "领用", "borrow", "维修", "repair", "报废", "scrap", "统计", "overview", "数据");
    }

    private String buildDataContext(String message) {
        long totalAssets = assetMapper.selectCount(null);
        long idleAssets = assetMapper.selectCount(new LambdaQueryWrapper<SysAsset>().eq(SysAsset::getStatus, 0));
        long inUseAssets = assetMapper.selectCount(new LambdaQueryWrapper<SysAsset>().eq(SysAsset::getStatus, 1));
        long repairingAssets = assetMapper.selectCount(new LambdaQueryWrapper<SysAsset>().eq(SysAsset::getStatus, 2));
        long scrappedAssets = assetMapper.selectCount(new LambdaQueryWrapper<SysAsset>().eq(SysAsset::getStatus, 3));

        long pendingPurchase = purchaseRequestMapper.selectCount(new LambdaQueryWrapper<BizPurchaseRequest>().eq(BizPurchaseRequest::getStatus, 0));
        long purchaseApproved = purchaseRequestMapper.selectCount(new LambdaQueryWrapper<BizPurchaseRequest>().eq(BizPurchaseRequest::getStatus, 1));

        long borrowInProgress = assetBorrowMapper.selectCount(new LambdaQueryWrapper<BizAssetBorrow>().eq(BizAssetBorrow::getStatus, 1));
        long borrowPending = assetBorrowMapper.selectCount(new LambdaQueryWrapper<BizAssetBorrow>().eq(BizAssetBorrow::getStatus, 0));

        long repairPending = assetRepairMapper.selectCount(new LambdaQueryWrapper<BizAssetRepair>().in(BizAssetRepair::getStatus, 0, 1, 3, 4));
        long repairCompleted = assetRepairMapper.selectCount(new LambdaQueryWrapper<BizAssetRepair>().in(BizAssetRepair::getStatus, 5, 6));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = now.plusDays(7);
        long upcomingBookings = bookingMapper.selectCount(
            new LambdaQueryWrapper<BizBooking>()
                .ge(BizBooking::getStartTime, now)
                .lt(BizBooking::getStartTime, end));

        StringBuilder builder = new StringBuilder();
        builder.append("数据时间: ").append(DATE_TIME_FORMATTER.format(now)).append("\n");
        builder.append("问题: ").append(message).append("\n\n");
        builder.append("资产概况: {")
            .append("\"total\":").append(totalAssets).append(",")
            .append("\"inUse\":").append(inUseAssets).append(",")
            .append("\"idle\":").append(idleAssets).append(",")
            .append("\"repairing\":").append(repairingAssets).append(",")
            .append("\"scrapped\":").append(scrappedAssets)
            .append("}\n");
        builder.append("申购流程: {")
            .append("\"pending\":").append(pendingPurchase).append(",")
            .append("\"approved\":").append(purchaseApproved)
            .append("}\n");
        builder.append("领用状态: {")
            .append("\"pending\":").append(borrowPending).append(",")
            .append("\"inUse\":").append(borrowInProgress)
            .append("}\n");
        builder.append("维修进度: {")
            .append("\"processing\":").append(repairPending).append(",")
            .append("\"completed\":").append(repairCompleted)
            .append("}\n");
        builder.append("预约计划: {")
            .append("\"next7Days\":").append(upcomingBookings)
            .append("}\n");

        builder.append("分析提示: 请基于上面的实时数据，从资产利用率、流程瓶颈、资源推广等角度给出建议。\n");

        return builder.toString();
    }

    private AiChatResponse buildTemplateAnalysis(String context) {
        String[] lines = context.split("\n");
        StringBuilder builder = new StringBuilder();
        builder.append("以下为系统自动生成的数据摘要：\n");
        for (String line : lines) {
            if (StringUtils.isNotBlank(line)) {
                builder.append("• ").append(line).append("\n");
            }
        }
        builder.append("\n如需大模型提供更深度的分析，请联系管理员启用外部模型。");

        return AiChatResponse.builder()
            .reply(builder.toString())
            .source("analysis")
            .build();
    }

    private AiChatResponse callExternalModel(String message) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiProperties.getModel());

        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(Map.of(
            "role", "system",
            "content", "你是智慧园区资产管理系统的助手，请根据上下文提供专业回答。"
        ));
        messages.add(Map.of(
            "role", "user",
            "content", message
        ));
        requestBody.put("messages", messages);
        requestBody.put("temperature", 0.7);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiProperties.getApiKey());

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<Map> response;
        try {
            response = restTemplate.postForEntity(resolveModelEndpoint(), entity, Map.class);
        } catch (HttpStatusCodeException ex) {
            String body = ex.getResponseBodyAsString();
            StringBuilder errorBuilder = new StringBuilder();
            errorBuilder.append("外部模型调用失败（HTTP ")
                .append(ex.getStatusCode().value())
                .append("）：")
                .append(StringUtils.isNotBlank(body) ? body : ex.getStatusText());
            return AiChatResponse.builder()
                .reply(errorBuilder.toString())
                .source("error")
                .build();
        } catch (Exception ex) {
            return AiChatResponse.builder()
                .reply("外部模型调用异常：" + ex.getMessage())
                .source("error")
                .build();
        }

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            Object reply = null;
            Object choicesObj = response.getBody().get("choices");
            if (choicesObj instanceof List<?> choices && !choices.isEmpty()) {
                Object first = choices.get(0);
                if (first instanceof Map<?, ?> choice) {
                    Object msg = choice.get("message");
                    if (msg instanceof Map<?, ?> messageMap) {
                        reply = messageMap.get("content");
                    }
                }
            }
            if (reply != null) {
                return AiChatResponse.builder()
                    .reply(reply.toString())
                    .source("model")
                    .build();
            }
        }

        return AiChatResponse.builder()
            .reply("外部模型没有返回有效内容。")
            .source("model")
            .build();
    }

    private String resolveModelEndpoint() {
        String baseUrl = aiProperties.getBaseUrl();
        if (StringUtils.isBlank(baseUrl)) {
            return "https://api.deepseek.com/v1/chat/completions";
        }
        String normalized = baseUrl.trim();
        if (!normalized.contains("/v1/")) {
            if (normalized.endsWith("/")) {
                normalized += "v1/chat/completions";
            } else {
                normalized += "/v1/chat/completions";
            }
        }
        return normalized;
    }

    private boolean hasValidModelConfig() {
        return StringUtils.isNotBlank(aiProperties.getBaseUrl())
            && StringUtils.isNotBlank(aiProperties.getApiKey())
            && StringUtils.isNotBlank(aiProperties.getModel());
    }

    private AiChatResponse callModelWithContext(String userMessage, String context) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiProperties.getModel());

        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(Map.of(
            "role", "system",
            "content", "你是智慧园区资产管理系统的智能分析助手。请结合提供的结构化数据，上下文和用户问题，给出洞察、风险以及可执行建议，语言自然、有条理。"
        ));
        messages.add(Map.of(
            "role", "assistant",
            "content", "以下是系统生成的数据摘要：\n" + context
        ));
        messages.add(Map.of(
            "role", "user",
            "content", userMessage
        ));
        requestBody.put("messages", messages);
        requestBody.put("temperature", 0.6);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiProperties.getApiKey());

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<Map> response;
        try {
            response = restTemplate.postForEntity(resolveModelEndpoint(), entity, Map.class);
        } catch (HttpStatusCodeException ex) {
            String body = ex.getResponseBodyAsString();
            return AiChatResponse.builder()
                .reply("外部模型调用失败（" + ex.getStatusCode().value() + "）："
                    + (StringUtils.isNotBlank(body) ? body : ex.getStatusText()))
                .source("error")
                .build();
        } catch (Exception ex) {
            return AiChatResponse.builder()
                .reply("外部模型调用异常：" + ex.getMessage())
                .source("error")
                .build();
        }

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            Object choicesObj = response.getBody().get("choices");
            if (choicesObj instanceof List<?> choices && !choices.isEmpty()) {
                Object first = choices.get(0);
                if (first instanceof Map<?, ?> choice) {
                    Object msg = choice.get("message");
                    if (msg instanceof Map<?, ?> messageMap) {
                        Object reply = messageMap.get("content");
                        if (reply != null) {
                            return AiChatResponse.builder()
                                .reply(reply.toString())
                                .source("model")
                                .build();
                        }
                    }
                }
            }
        }

        return buildTemplateAnalysis(context);
    }
}
