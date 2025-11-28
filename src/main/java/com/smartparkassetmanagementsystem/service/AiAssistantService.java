package com.smartparkassetmanagementsystem.service;

import com.smartparkassetmanagementsystem.dto.AiChatResponse;

/**
 * AI 助手服务
 */
public interface AiAssistantService {

    /**
     * 处理聊天请求
     *
     * @param message 用户输入
     * @return 模型或数据分析回复
     */
    AiChatResponse chat(String message);
}


