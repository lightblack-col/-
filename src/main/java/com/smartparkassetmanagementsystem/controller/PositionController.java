package com.smartparkassetmanagementsystem.controller;

import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.dto.PositionOptionDTO;
import com.smartparkassetmanagementsystem.dto.PositionSaveRequest;
import com.smartparkassetmanagementsystem.entity.SysPosition;
import com.smartparkassetmanagementsystem.service.PositionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 职位体系控制器
 */
@RestController
@RequestMapping("/api/hr/position")
public class PositionController {

    private final PositionService positionService;

    public PositionController(PositionService positionService) {
        this.positionService = positionService;
    }

    @GetMapping("/list")
    @PreAuthorize("hasAnyAuthority('hr:position:list','system:dept:list','system:dept:edit')")
    public Result<List<SysPosition>> listPositions() {
        return Result.success(positionService.getAllPositions());
    }

    @GetMapping("/options")
    @PreAuthorize("hasAnyAuthority('hr:position:list','system:dept:list','system:dept:edit','promotion:apply')")
    public Result<List<PositionOptionDTO>> getPositionOptions() {
        return Result.success(positionService.getPositionOptions());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('hr:position:list')")
    public Result<SysPosition> getPosition(@PathVariable Long id) {
        return Result.success(positionService.getPosition(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('hr:position:edit')")
    public Result<?> savePosition(@RequestBody PositionSaveRequest request) {
        positionService.savePosition(request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('hr:position:edit')")
    public Result<?> deletePosition(@PathVariable Long id) {
        positionService.deletePosition(id);
        return Result.success();
    }
}

