package com.smartparkassetmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartparkassetmanagementsystem.common.exception.BusinessException;
import com.smartparkassetmanagementsystem.dto.PositionOptionDTO;
import com.smartparkassetmanagementsystem.dto.PositionSaveRequest;
import com.smartparkassetmanagementsystem.entity.SysPosition;
import com.smartparkassetmanagementsystem.mapper.SysPositionMapper;
import com.smartparkassetmanagementsystem.service.PositionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PositionServiceImpl implements PositionService {

    private final SysPositionMapper positionMapper;

    public PositionServiceImpl(SysPositionMapper positionMapper) {
        this.positionMapper = positionMapper;
    }

    @Override
    public List<SysPosition> getAllPositions() {
        LambdaQueryWrapper<SysPosition> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SysPosition::getGradeOrder);
        return positionMapper.selectList(wrapper);
    }

    @Override
    public SysPosition getPosition(Long id) {
        SysPosition position = positionMapper.selectById(id);
        if (position == null) {
            throw new BusinessException(404, "职位不存在");
        }
        return position;
    }

    @Override
    public void savePosition(PositionSaveRequest request) {
        if (request == null) {
            throw new BusinessException(400, "职位信息不能为空");
        }
        validateRequest(request);

        SysPosition position = new SysPosition();
        position.setId(request.getId());
        position.setPositionName(request.getPositionName());
        position.setGradeCode(request.getGradeCode());
        position.setGradeOrder(request.getGradeOrder());
        position.setDescription(request.getDescription());
        position.setResponsibility(request.getResponsibility());
        position.setDefaultRouter(request.getDefaultRouter());
        position.setFeatureFlags(request.getFeatureFlags());

        if (request.getId() == null) {
            position.setCreateTime(LocalDateTime.now());
            position.setUpdateTime(LocalDateTime.now());
            positionMapper.insert(position);
        } else {
            SysPosition exist = positionMapper.selectById(request.getId());
            if (exist == null) {
                throw new BusinessException(404, "职位不存在");
            }
            position.setUpdateTime(LocalDateTime.now());
            positionMapper.updateById(position);
        }
    }

    @Override
    public void deletePosition(Long id) {
        if (id == null) {
            throw new BusinessException(400, "职位ID不能为空");
        }
        SysPosition exist = positionMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(404, "职位不存在");
        }
        positionMapper.deleteById(id);
    }

    @Override
    public List<PositionOptionDTO> getPositionOptions() {
        return getAllPositions().stream().map(position -> {
            PositionOptionDTO dto = new PositionOptionDTO();
            dto.setId(position.getId());
            dto.setPositionName(position.getPositionName());
            dto.setGradeCode(position.getGradeCode());
            dto.setGradeOrder(position.getGradeOrder());
            return dto;
        }).collect(Collectors.toList());
    }

    private void validateRequest(PositionSaveRequest request) {
        if (request.getPositionName() == null || request.getPositionName().isBlank()) {
            throw new BusinessException(400, "职位名称不能为空");
        }
        if (request.getGradeCode() == null || request.getGradeCode().isBlank()) {
            throw new BusinessException(400, "职位等级不能为空");
        }
        if (request.getGradeOrder() == null) {
            throw new BusinessException(400, "职位排序不能为空");
        }

        LambdaQueryWrapper<SysPosition> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPosition::getGradeCode, request.getGradeCode());
        if (request.getId() != null) {
            wrapper.ne(SysPosition::getId, request.getId());
        }
        Long count = positionMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException(400, "职位等级编码已存在");
        }
    }
}

