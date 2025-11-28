package com.smartparkassetmanagementsystem.service;

import com.smartparkassetmanagementsystem.dto.ComplaintDTO;
import com.smartparkassetmanagementsystem.dto.ComplaintHandleRequest;
import com.smartparkassetmanagementsystem.dto.ComplaintSubmitRequest;

import java.util.List;

public interface ComplaintService {

    void submitComplaint(ComplaintSubmitRequest request);

    List<ComplaintDTO> getMyComplaints();

    List<ComplaintDTO> getComplaintList(Integer status);

    void handleComplaint(Long complaintId, ComplaintHandleRequest request);
}

