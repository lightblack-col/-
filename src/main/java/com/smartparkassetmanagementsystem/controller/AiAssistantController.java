package com.smartparkassetmanagementsystem.controller;

import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.dto.AiChatRequest;
import com.smartparkassetmanagementsystem.dto.AiChatResponse;
import com.smartparkassetmanagementsystem.service.AiAssistantService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI 助手接口
 */
@RestController
@RequestMapping("/api/assistant")
public class AiAssistantController {

    private final AiAssistantService aiAssistantService;

    public AiAssistantController(AiAssistantService aiAssistantService) {
        this.aiAssistantService = aiAssistantService;
    }

    /**
     * 聊天并返回回复
     */
    @PostMapping("/chat")
    @PreAuthorize("hasAuthority('system:assistant:chat')")
    public Result<AiChatResponse> chat(@Valid @RequestBody AiChatRequest request) {
        AiChatResponse response = aiAssistantService.chat(request.getMessage());
        return Result.success(response);
    }
}


