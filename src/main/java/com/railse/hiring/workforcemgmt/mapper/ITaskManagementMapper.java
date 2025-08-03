package com.railse.hiring.workforcemgmt.mapper;

import java.util.List;

import com.railse.hiring.workforcemgmt.dto.TaskActivityDto;
import com.railse.hiring.workforcemgmt.dto.TaskCommentDto;
import com.railse.hiring.workforcemgmt.dto.TaskManagementDto;
import com.railse.hiring.workforcemgmt.model.TaskActivity;
import com.railse.hiring.workforcemgmt.model.TaskComment;
import com.railse.hiring.workforcemgmt.model.TaskManagement;

import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ITaskManagementMapper {

	// Existing methods
	TaskManagementDto modelToDto(TaskManagement model);
	TaskManagement dtoToModel(TaskManagementDto dto);
	List<TaskManagementDto> modelListToDtoList(List<TaskManagement> models);

	// New methods for Feature 3 - Task Comments & Activity History
	TaskActivityDto activityToDto(TaskActivity activity);
	TaskActivity dtoToActivity(TaskActivityDto dto);
	List<TaskActivityDto> activityListToDtoList(List<TaskActivity> activities);

	TaskCommentDto commentToDto(TaskComment comment);
	TaskComment dtoToComment(TaskCommentDto dto);
	List<TaskCommentDto> commentListToDtoList(List<TaskComment> comments);
}