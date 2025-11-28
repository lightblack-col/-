package com.smartparkassetmanagementsystem.service;

import com.smartparkassetmanagementsystem.dto.PositionOptionDTO;
import com.smartparkassetmanagementsystem.dto.PositionSaveRequest;
import com.smartparkassetmanagementsystem.entity.SysPosition;

import java.util.List;

public interface PositionService {
    List<SysPosition> getAllPositions();

    SysPosition getPosition(Long id);

    void savePosition(PositionSaveRequest request);

    void deletePosition(Long id);

    List<PositionOptionDTO> getPositionOptions();
}

