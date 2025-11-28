package com.smartparkassetmanagementsystem.controller;

import com.smartparkassetmanagementsystem.common.Result;
import com.smartparkassetmanagementsystem.dto.ComplaintDTO;
import com.smartparkassetmanagementsystem.dto.ComplaintHandleRequest;
import com.smartparkassetmanagementsystem.dto.ComplaintSubmitRequest;
import com.smartparkassetmanagementsystem.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/complaint")
@Validated
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('complaint:submit')")
    public Result<Void> submitComplaint(@Valid @RequestBody ComplaintSubmitRequest request) {
        complaintService.submitComplaint(request);
        return Result.success();
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('complaint:submit')")
    public Result<List<ComplaintDTO>> myComplaints() {
        return Result.success(complaintService.getMyComplaints());
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('complaint:list')")
    public Result<List<ComplaintDTO>> listComplaints(@RequestParam(required = false) Integer status) {
        return Result.success(complaintService.getComplaintList(status));
    }

    @PostMapping("/{id}/handle")
    @PreAuthorize("hasAuthority('complaint:handle')")
    public Result<Void> handleComplaint(@PathVariable Long id, @Valid @RequestBody ComplaintHandleRequest request) {
        complaintService.handleComplaint(id, request);
        return Result.success();
    }
}

