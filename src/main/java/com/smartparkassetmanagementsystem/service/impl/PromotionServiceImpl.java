package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartparkassetmanagementsystem.common.UserContext;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.dto.PromotionApplyRequest;
import com.smartparkassetmanagementsystem.dto.PromotionDTO;
import com.smartparkassetmanagementsystem.dto.PromotionVoteRequest;
import com.smartparkassetmanagementsystem.entity.BizPromotionRequest;
import com.smartparkassetmanagementsystem.entity.BizPromotionVote;
import com.smartparkassetmanagementsystem.entity.SysDept;
import com.smartparkassetmanagementsystem.entity.SysEmployee;
import com.smartparkassetmanagementsystem.entity.SysPosition;
import com.smartparkassetmanagementsystem.entity.SysUser;
import com.smartparkassetmanagementsystem.mapper.BizPromotionRequestMapper;
import com.smartparkassetmanagementsystem.mapper.BizPromotionVoteMapper;
import com.smartparkassetmanagementsystem.mapper.SysDeptMapper;
import com.smartparkassetmanagementsystem.mapper.SysEmployeeMapper;
import com.smartparkassetmanagementsystem.mapper.SysPositionMapper;
import com.smartparkassetmanagementsystem.mapper.SysUserMapper;
import com.smartparkassetmanagementsystem.service.PromotionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PromotionServiceImpl implements PromotionService {

    private static final DateTimeFormatter NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final BizPromotionRequestMapper promotionRequestMapper;
    private final BizPromotionVoteMapper promotionVoteMapper;
    private final SysEmployeeMapper employeeMapper;
    private final SysUserMapper userMapper;
    private final SysDeptMapper deptMapper;
    private final SysPositionMapper positionMapper;

    public PromotionServiceImpl(BizPromotionRequestMapper promotionRequestMapper,
                                BizPromotionVoteMapper promotionVoteMapper,
                                SysEmployeeMapper employeeMapper,
                                SysUserMapper userMapper,
                                SysDeptMapper deptMapper,
                                SysPositionMapper positionMapper) {
        this.promotionRequestMapper = promotionRequestMapper;
        this.promotionVoteMapper = promotionVoteMapper;
        this.employeeMapper = employeeMapper;
        this.userMapper = userMapper;
        this.deptMapper = deptMapper;
        this.positionMapper = positionMapper;
    }

    @Override
    @Transactional
    public void applyPromotion(PromotionApplyRequest request) {
        Long userId = requireLogin();
        SysEmployee applicant = employeeMapper.selectOne(
            new LambdaQueryWrapper<SysEmployee>().eq(SysEmployee::getUserId, userId)
        );
        if (applicant == null) {
            throw new BusinessException(400, "请先完善员工档案再提交晋升申请");
        }

        Map<String, Integer> gradeOrderMap = loadGradeOrderMap();
        String currentGrade = applicant.getGradeCode();
        if (!gradeOrderMap.containsKey(currentGrade)) {
            throw new BusinessException(400, "当前职级未配置排序，无法发起晋升");
        }
        String targetGrade = request.getTargetGrade().toUpperCase();
        if (!gradeOrderMap.containsKey(targetGrade)) {
            throw new BusinessException(400, "目标职级不存在");
        }
        int currentOrder = gradeOrderMap.get(currentGrade);
        int targetOrder = gradeOrderMap.get(targetGrade);
        if (targetOrder <= currentOrder) {
            throw new BusinessException(400, "目标职级必须高于当前职级");
        }

        // 校验是否存在未完成的晋升申请
        Long pendingCount = promotionRequestMapper.selectCount(
            new LambdaQueryWrapper<BizPromotionRequest>()
                .eq(BizPromotionRequest::getApplicantUserId, userId)
                .lt(BizPromotionRequest::getStatus, 2)
        );
        if (pendingCount != null && pendingCount > 0) {
            throw new BusinessException(400, "当前仍有待决的晋升申请，请勿重复提交");
        }

        List<SysEmployee> allEmployees = employeeMapper.selectList(null);
        List<SysEmployee> eligibleVoters = computeEligibleVoters(applicant, targetGrade, targetOrder, currentOrder, allEmployees, gradeOrderMap);
        int eligibleCount = eligibleVoters.size();
        if (eligibleCount == 0) {
            throw new BusinessException(400, "尚无符合条件的评审人，无法发起晋升");
        }

        boolean highLevel = isHighLevelPromotion(targetGrade);
        int requiredVotes = highLevel ? eligibleCount : Math.min(7, eligibleCount);

        BizPromotionRequest entity = new BizPromotionRequest();
        entity.setRequestNo(generatePromotionNo());
        entity.setApplicantUserId(userId);
        entity.setCurrentGrade(currentGrade);
        entity.setTargetGrade(targetGrade);
        entity.setReason(request.getReason());
        entity.setStatus(0);
        entity.setApproveVotes(0);
        entity.setRejectVotes(0);
        entity.setRequiredVotes(requiredVotes);
        entity.setSubmitTime(LocalDateTime.now());
        promotionRequestMapper.insert(entity);
    }

    @Override
    public List<PromotionDTO> getMyPromotions() {
        Long userId = requireLogin();
        List<BizPromotionRequest> requests = promotionRequestMapper.selectList(
            new LambdaQueryWrapper<BizPromotionRequest>()
                .eq(BizPromotionRequest::getApplicantUserId, userId)
                .orderByDesc(BizPromotionRequest::getSubmitTime)
        );
        return assemblePromotionDTOs(requests, userId);
    }

    @Override
    public List<PromotionDTO> getPendingPromotions() {
        Long userId = requireLogin();
        List<BizPromotionRequest> requests = promotionRequestMapper.selectList(
            new LambdaQueryWrapper<BizPromotionRequest>()
                .lt(BizPromotionRequest::getStatus, 2)
                .orderByAsc(BizPromotionRequest::getSubmitTime)
        );
        List<PromotionDTO> dtoList = assemblePromotionDTOs(requests, userId);
        return dtoList.stream()
            .filter(dto -> Boolean.TRUE.equals(dto.getCanVote()))
            .collect(Collectors.toList());
    }

    @Override
    public PromotionDTO getPromotionDetail(Long promotionId) {
        Long userId = requireLogin();
        BizPromotionRequest request = promotionRequestMapper.selectById(promotionId);
        if (request == null) {
            throw new BusinessException(404, "晋升申请不存在");
        }
        return assemblePromotionDTOs(List.of(request), userId).get(0);
    }

    @Override
    @Transactional
    public void votePromotion(Long promotionId, PromotionVoteRequest request) {
        Long userId = requireLogin();
        BizPromotionRequest promotion = promotionRequestMapper.selectById(promotionId);
        if (promotion == null) {
            throw new BusinessException(404, "晋升申请不存在");
        }
        if (promotion.getStatus() != null && promotion.getStatus() >= 2) {
            throw new BusinessException(400, "该晋升申请已处理完成");
        }
        if (promotion.getApplicantUserId().equals(userId)) {
            throw new BusinessException(400, "申请人不能参与自身晋升的投票");
        }
        Long existed = promotionVoteMapper.selectCount(
            new LambdaQueryWrapper<BizPromotionVote>()
                .eq(BizPromotionVote::getPromotionId, promotionId)
                .eq(BizPromotionVote::getVoterUserId, userId)
        );
        if (existed != null && existed > 0) {
            throw new BusinessException(400, "您已投过票，不能重复投票");
        }

        SysEmployee voter = employeeMapper.selectOne(
            new LambdaQueryWrapper<SysEmployee>().eq(SysEmployee::getUserId, userId)
        );
        if (voter == null) {
            throw new BusinessException(400, "仅限员工参与投票");
        }
        SysEmployee applicant = employeeMapper.selectOne(
            new LambdaQueryWrapper<SysEmployee>().eq(SysEmployee::getUserId, promotion.getApplicantUserId())
        );
        if (applicant == null) {
            throw new BusinessException(400, "申请人档案信息缺失");
        }
        Map<String, Integer> gradeOrderMap = loadGradeOrderMap();
        int currentOrder = gradeOrderMap.getOrDefault(promotion.getCurrentGrade(), 0);
        int targetOrder = gradeOrderMap.getOrDefault(promotion.getTargetGrade(), 0);

        List<SysEmployee> allEmployees = employeeMapper.selectList(null);
        List<SysEmployee> eligible = computeEligibleVoters(applicant, promotion.getTargetGrade(), targetOrder, currentOrder, allEmployees, gradeOrderMap);
        Set<Long> eligibleUserIds = eligible.stream()
            .map(SysEmployee::getUserId)
            .collect(Collectors.toSet());
        if (!eligibleUserIds.contains(userId)) {
            throw new BusinessException(403, "您无权参与该晋升的投票");
        }

        BizPromotionVote vote = new BizPromotionVote();
        vote.setPromotionId(promotionId);
        vote.setVoterUserId(userId);
        vote.setDecision(Boolean.TRUE.equals(request.getApprove()) ? 1 : 0);
        vote.setRemark(StringUtils.hasText(request.getRemark()) ? request.getRemark() : null);
        vote.setVoteTime(LocalDateTime.now());
        promotionVoteMapper.insert(vote);

        if (Boolean.TRUE.equals(request.getApprove())) {
            promotion.setApproveVotes((promotion.getApproveVotes() == null ? 0 : promotion.getApproveVotes()) + 1);
        } else {
            promotion.setRejectVotes((promotion.getRejectVotes() == null ? 0 : promotion.getRejectVotes()) + 1);
        }

        int totalVotes = (promotion.getApproveVotes() == null ? 0 : promotion.getApproveVotes())
            + (promotion.getRejectVotes() == null ? 0 : promotion.getRejectVotes());
        boolean decisionReached = totalVotes >= promotion.getRequiredVotes();

        if (decisionReached) {
            boolean approved = (promotion.getApproveVotes() != null && promotion.getRejectVotes() != null)
                && promotion.getApproveVotes() > promotion.getRejectVotes();
            promotion.setStatus(approved ? 2 : 3);
            promotion.setDecideTime(LocalDateTime.now());
            if (approved) {
                // 同步员工职级
                SysPosition targetPosition = positionMapper.selectOne(
                    new LambdaQueryWrapper<SysPosition>()
                        .eq(SysPosition::getGradeCode, promotion.getTargetGrade())
                        .orderByAsc(SysPosition::getGradeOrder)
                        .last("LIMIT 1")
                );
                if (targetPosition != null) {
                    applicant.setPositionId(targetPosition.getId());
                }
                applicant.setGradeCode(promotion.getTargetGrade());
                applicant.setUpdateTime(LocalDateTime.now());
                employeeMapper.updateById(applicant);

                SysUser applicantUser = userMapper.selectById(applicant.getUserId());
                if (applicantUser != null) {
                    applicantUser.setGradeCode(promotion.getTargetGrade());
                    applicantUser.setUpdateTime(LocalDateTime.now());
                    userMapper.updateById(applicantUser);
                }
            }
        }

        promotionRequestMapper.updateById(promotion);
    }

    private Long requireLogin() {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(401, "用户未登录");
        }
        return userId;
    }

    private Map<String, Integer> loadGradeOrderMap() {
        return positionMapper.selectList(null).stream()
            .collect(Collectors.toMap(SysPosition::getGradeCode, SysPosition::getGradeOrder, Math::min));
    }

    private boolean isHighLevelPromotion(String targetGrade) {
        return "A8".equalsIgnoreCase(targetGrade) || "A9".equalsIgnoreCase(targetGrade);
    }

    private List<SysEmployee> computeEligibleVoters(SysEmployee applicant,
                                                    String targetGrade,
                                                    int targetOrder,
                                                    int currentOrder,
                                                    List<SysEmployee> allEmployees,
                                                    Map<String, Integer> gradeOrderMap) {
        if (allEmployees == null || allEmployees.isEmpty()) {
            return List.of();
        }
        Long applicantUserId = applicant.getUserId();
        List<SysEmployee> candidates = new ArrayList<>();
        boolean highLevel = isHighLevelPromotion(targetGrade);
        for (SysEmployee employee : allEmployees) {
            if (employee.getUserId().equals(applicantUserId)) {
                continue;
            }
            String grade = employee.getGradeCode();
            int gradeOrder = gradeOrderMap.getOrDefault(grade, 0);
            if (highLevel) {
                if (gradeOrder >= targetOrder) {
                    candidates.add(employee);
                }
            } else {
                if (gradeOrder >= currentOrder + 2) {
                    candidates.add(employee);
                }
            }
        }
        candidates.sort(Comparator.comparing(emp -> gradeOrderMap.getOrDefault(emp.getGradeCode(), 0), Comparator.reverseOrder()));
        return candidates;
    }

    private List<PromotionDTO> assemblePromotionDTOs(List<BizPromotionRequest> requests, Long currentUserId) {
        if (requests == null || requests.isEmpty()) {
            return List.of();
        }
        List<Long> promotionIds = requests.stream().map(BizPromotionRequest::getId).collect(Collectors.toList());
        List<BizPromotionVote> votes = promotionVoteMapper.selectList(
            new LambdaQueryWrapper<BizPromotionVote>().in(BizPromotionVote::getPromotionId, promotionIds)
        );
        Map<Long, List<BizPromotionVote>> voteGroup = votes.stream()
            .collect(Collectors.groupingBy(BizPromotionVote::getPromotionId));

        Set<Long> userIds = requests.stream().map(BizPromotionRequest::getApplicantUserId).collect(Collectors.toSet());
        votes.forEach(v -> userIds.add(v.getVoterUserId()));
        Map<Long, SysUser> userMap = userMapper.selectBatchIds(userIds).stream()
            .collect(Collectors.toMap(SysUser::getId, u -> u));

        Map<String, Integer> gradeOrderMap = loadGradeOrderMap();
        List<SysEmployee> allEmployees = employeeMapper.selectList(null);
        Map<Long, SysEmployee> employeeByUser = allEmployees.stream()
            .collect(Collectors.toMap(SysEmployee::getUserId, e -> e));

        return requests.stream().map(req -> {
            PromotionDTO dto = new PromotionDTO();
            dto.setId(req.getId());
            dto.setRequestNo(req.getRequestNo());
            dto.setApplicantUserId(req.getApplicantUserId());
            SysUser applicantUser = userMap.get(req.getApplicantUserId());
            dto.setApplicantName(applicantUser != null ? applicantUser.getRealName() : null);
            SysEmployee applicantEmployee = employeeByUser.get(req.getApplicantUserId());
            if (applicantEmployee != null) {
                SysDept dept = deptMapper.selectById(applicantEmployee.getDeptId());
                dto.setApplicantDeptName(dept != null ? dept.getDeptName() : null);
            }
            dto.setCurrentGrade(req.getCurrentGrade());
            dto.setTargetGrade(req.getTargetGrade());
            dto.setReason(req.getReason());
            dto.setStatus(req.getStatus());
            dto.setApproveVotes(req.getApproveVotes());
            dto.setRejectVotes(req.getRejectVotes());
            dto.setRequiredVotes(req.getRequiredVotes());
            dto.setSubmitTime(req.getSubmitTime());
            dto.setDecideTime(req.getDecideTime());

            List<BizPromotionVote> promotionVotes = voteGroup.getOrDefault(req.getId(), List.of());
            dto.setVotes(promotionVotes.stream().map(vote -> {
                PromotionDTO.VoteRecord record = new PromotionDTO.VoteRecord();
                record.setVoterUserId(vote.getVoterUserId());
                SysUser voterUser = userMap.get(vote.getVoterUserId());
                record.setVoterName(voterUser != null ? voterUser.getRealName() : null);
                SysEmployee voterEmployee = employeeByUser.get(vote.getVoterUserId());
                record.setVoterGrade(voterEmployee != null ? voterEmployee.getGradeCode() : null);
                record.setApprove(vote.getDecision() != null && vote.getDecision() == 1);
                record.setRemark(vote.getRemark());
                record.setVoteTime(vote.getVoteTime());
                return record;
            }).collect(Collectors.toList()));

            Set<Long> votedUserIds = promotionVotes.stream()
                .map(BizPromotionVote::getVoterUserId)
                .collect(Collectors.toSet());
            dto.setVoted(votedUserIds.contains(currentUserId));

            SysEmployee applicant = employeeByUser.get(req.getApplicantUserId());
            int currentOrder = gradeOrderMap.getOrDefault(req.getCurrentGrade(), 0);
            int targetOrder = gradeOrderMap.getOrDefault(req.getTargetGrade(), 0);
            List<SysEmployee> eligible = computeEligibleVoters(applicant, req.getTargetGrade(), targetOrder, currentOrder, allEmployees, gradeOrderMap);
            Set<Long> eligibleIds = eligible.stream().map(SysEmployee::getUserId).collect(Collectors.toSet());
            dto.setCanVote(eligibleIds.contains(currentUserId) && !dto.getVoted() && (req.getStatus() == null || req.getStatus() < 2));

            return dto;
        }).collect(Collectors.toList());
    }

    private String generatePromotionNo() {
        return "PRM" + LocalDateTime.now().format(NO_FORMATTER);
    }
}

