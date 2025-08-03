package com.railse.hiring.workforcemgmt.service;

import java.util.List;

import com.railse.hiring.workforcemgmt.dto.*;

public interface TaskManagementService {
    List<TaskManagementDto> createTasks(TaskCreateRequest request);

    List<TaskManagementDto> updateTasks(UpdateTaskRequest request);

    String assignByReference(AssignByReferenceRequest request);

    List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request);

    TaskManagementDto findTaskById(Long id);

    TaskManagementDto updateTaskPriority(UpdateTaskPriorityRequest request);

    List<TaskManagementDto> fetchTasksByPriority(TasksByPriorityRequest request);

    TaskCommentDto addComment(AddCommentRequest request);

    TaskManagementDto findTaskByIdWithHistory(Long id);

}
