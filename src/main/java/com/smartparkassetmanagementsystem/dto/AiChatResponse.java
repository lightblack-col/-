package com.smartparkassetmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI 助手聊天响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiChatResponse {

    /**
     * 模型或分析结果
     */
    private String reply;

    /**
     * 回复来源：analysis / model / fallback
     */
    private String source;
}


