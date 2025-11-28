package com.smartparkassetmanagementsystem.service;

import com.smartparkassetmanagementsystem.dto.PromotionApplyRequest;
import com.smartparkassetmanagementsystem.dto.PromotionDTO;
import com.smartparkassetmanagementsystem.dto.PromotionVoteRequest;

import java.util.List;

public interface PromotionService {

    void applyPromotion(PromotionApplyRequest request);

    List<PromotionDTO> getMyPromotions();

    List<PromotionDTO> getPendingPromotions();

    void votePromotion(Long promotionId, PromotionVoteRequest request);

    PromotionDTO getPromotionDetail(Long promotionId);
}

