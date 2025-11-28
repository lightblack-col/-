package com.smartparkassetmanagementsystem.controller;

import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.dto.PromotionApplyRequest;
import com.smartparkassetmanagementsystem.dto.PromotionDTO;
import com.smartparkassetmanagementsystem.dto.PromotionVoteRequest;
import com.smartparkassetmanagementsystem.service.PromotionService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/promotion")
@Validated
public class PromotionController {

    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('promotion:apply')")
    public Result<Void> applyPromotion(@Valid @RequestBody PromotionApplyRequest request) {
        promotionService.applyPromotion(request);
        return Result.success();
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('promotion:apply')")
    public Result<List<PromotionDTO>> myPromotions() {
        return Result.success(promotionService.getMyPromotions());
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAuthority('promotion:list')")
    public Result<List<PromotionDTO>> pendingPromotions() {
        return Result.success(promotionService.getPendingPromotions());
    }

    @GetMapping("/{promotionId}")
    @PreAuthorize("hasAuthority('promotion:detail')")
    public Result<PromotionDTO> promotionDetail(@PathVariable Long promotionId) {
        return Result.success(promotionService.getPromotionDetail(promotionId));
    }

    @PostMapping("/{promotionId}/vote")
    @PreAuthorize("hasAuthority('promotion:vote')")
    public Result<Void> votePromotion(@PathVariable Long promotionId,
                                      @Valid @RequestBody PromotionVoteRequest request) {
        promotionService.votePromotion(promotionId, request);
        return Result.success();
    }
}

