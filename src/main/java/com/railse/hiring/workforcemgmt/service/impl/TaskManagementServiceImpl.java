package com.railse.hiring.workforcemgmt.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.railse.hiring.workforcemgmt.dto.*;
import com.railse.hiring.workforcemgmt.model.TaskActivity;
import com.railse.hiring.workforcemgmt.model.TaskComment;
import com.railse.hiring.workforcemgmt.repository.TaskActivityRepository;
import com.railse.hiring.workforcemgmt.repository.TaskCommentRepository;
import com.railse.hiring.workforcemgmt.service.ActivityService;
import org.springframework.stereotype.Service;

import com.railse.hiring.workforcemgmt.common.exception.ResourceNotFoundException;
import com.railse.hiring.workforcemgmt.mapper.ITaskManagementMapper;
import com.railse.hiring.workforcemgmt.model.TaskManagement;
import com.railse.hiring.workforcemgmt.model.enums.Task;
import com.railse.hiring.workforcemgmt.model.enums.TaskStatus;
import com.railse.hiring.workforcemgmt.repository.TaskRepository;
import com.railse.hiring.workforcemgmt.service.TaskManagementService;

@Service
public class TaskManagementServiceImpl implements TaskManagementService {

    private final TaskRepository taskRepository;
    private final ITaskManagementMapper taskMapper;
    private final TaskActivityRepository activityRepository;
    private final TaskCommentRepository commentRepository;
    private final ActivityService activityService;

    public TaskManagementServiceImpl(TaskRepository taskRepository,
                                     ITaskManagementMapper taskMapper,
                                     TaskActivityRepository activityRepository,
                                     TaskCommentRepository commentRepository,
                                     ActivityService activityService) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
        this.activityRepository = activityRepository;
        this.commentRepository = commentRepository;
        this.activityService = activityService;
    }

    @Override
    public TaskManagementDto findTaskById(Long id) {
        TaskManagement task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.modelToDto(task);
    }


    @Override
    public List<TaskManagementDto> createTasks(TaskCreateRequest createRequest) {
        List<TaskManagement> createdTasks = new ArrayList<>();
        for (TaskCreateRequest.RequestItem item : createRequest.getRequests()) {
            TaskManagement newTask = new TaskManagement();
            newTask.setReferenceId(item.getReferenceId());
            newTask.setReferenceType(item.getReferenceType());
            newTask.setTask(item.getTask());
            newTask.setAssigneeId(item.getAssigneeId());
            newTask.setPriority(item.getPriority());
            newTask.setTaskDeadlineTime(item.getTaskDeadlineTime());
            newTask.setStatus(TaskStatus.ASSIGNED);
            newTask.setDescription("New task created.");

            TaskManagement savedTask = taskRepository.save(newTask);
            createdTasks.add(savedTask);

            // Log activity
            activityService.logActivity(savedTask.getId(), "CREATED",
                    "Task created with priority " + item.getPriority(),
                    item.getAssigneeId());
        }
        return taskMapper.modelListToDtoList(createdTasks);
    }

    @Override
    public List<TaskManagementDto> updateTasks(UpdateTaskRequest updateRequest) {
        List<TaskManagement> updatedTasks = new ArrayList<>();
        for (UpdateTaskRequest.RequestItem item : updateRequest.getRequests()) {
            TaskManagement task = taskRepository.findById(item.getTaskId())
                    .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + item.getTaskId()));

            if (item.getTaskStatus() != null) {
                task.setStatus(item.getTaskStatus());
            }
            if (item.getDescription() != null) {
                task.setDescription(item.getDescription());
            }
            updatedTasks.add(taskRepository.save(task));
        }
        return taskMapper.modelListToDtoList(updatedTasks);
    }

    @Override
    public String assignByReference(AssignByReferenceRequest request) {
        List<Task> applicableTasks = Task.getTasksByReferenceType(request.getReferenceType());
        List<TaskManagement> existingTasks = taskRepository.findByReferenceIdAndReferenceType(request.getReferenceId(),
                request.getReferenceType());

        for (Task taskType : applicableTasks) {
            List<TaskManagement> tasksOfType = existingTasks.stream()
                    .filter(t -> t.getTask() == taskType && t.getStatus() != TaskStatus.COMPLETED)
                    .collect(Collectors.toList());
            //TODO
            // BUG #1 is here. It should assign one and cancel the rest.
            // Instead, it reassigns ALL of them.

//            if (!tasksOfType.isEmpty()) {
//                for (TaskManagement taskToUpdate : tasksOfType) {
//                    taskToUpdate.setAssigneeId(request.getAssigneeId());
//                    taskRepository.save(taskToUpdate);
//                }
//            }


			if (!tasksOfType.isEmpty()) {
				TaskManagement taskManagement = tasksOfType.get(0);
				taskManagement.setAssigneeId(request.getAssigneeId());
				taskRepository.save(taskManagement);

				//Now after assigning task with same reference id should be cancelled
				// Cancel all other tasks of the same type
				for (int i = 1; i < tasksOfType.size(); i++) {
					TaskManagement taskManagement1 = tasksOfType.get(i);
					taskManagement1.setStatus(TaskStatus.CANCELLED); //cancelling the status of it
					taskRepository.save(taskManagement1);
				}

			} else{
                        // Create a new task if none exist
                        TaskManagement newTask = new TaskManagement();
                        newTask.setReferenceId(request.getReferenceId());
                        newTask.setReferenceType(request.getReferenceType());
                        newTask.setTask(taskType);
                        newTask.setAssigneeId(request.getAssigneeId());
                        newTask.setStatus(TaskStatus.ASSIGNED);
                        taskRepository.save(newTask);
                    }
                }
                return "Tasks assigned successfully for reference " + request.getReferenceId();
            }


            @Override
            public List<TaskManagementDto> fetchTasksByDate (TaskFetchByDateRequest request){
                List<TaskManagement> tasks = taskRepository.findByAssigneeIdIn(request.getAssigneeIds());
                //TODO
                // BUG #2 is here. It should filter out CANCELLED tasks but doesn't.
//		List<TaskManagement> filteredTasks = tasks.stream().filter(task -> {
//			// This logic is incomplete for the assignment.
//			// It should check against startDate and endDate.
//			// For now, it just returns all tasks for the assignees.
//			return true;
//		}).collect(Collectors.toList());

                //fixing the bug and implemented the feature
                List<TaskManagement> filteredTasks = tasks.stream().filter(task -> {
                    // Exclude CANCELLED tasks
                    if (task.getStatus() == TaskStatus.CANCELLED) {
                        return false;
                    }

                    // Filter by date range if task has a deadline
                    if (task.getTaskDeadlineTime() != null) {
                        long taskDeadLineDateTime = task.getTaskDeadlineTime();

                        // Include tasks that:
                        // 1. Started within the date range, OR
                        // 2. Started before the range but are still open (not completed)
                        boolean startedWithDateRange = (taskDeadLineDateTime >= request.getStartDate() &&
                                taskDeadLineDateTime <= request.getEndDate());

                        boolean startedBeforeDateNotCompleted = (taskDeadLineDateTime < request.getStartDate() &&
                                (task.getStatus() == TaskStatus.ASSIGNED || task.getStatus() == TaskStatus.STARTED));

                        return (startedWithDateRange || startedBeforeDateNotCompleted);
                    }
                    return false;

                }).collect(Collectors.toList());

                return taskMapper.modelListToDtoList(filteredTasks);
            }

            @Override
            public TaskManagementDto updateTaskPriority (UpdateTaskPriorityRequest request){
                TaskManagement task = taskRepository.findById(request.getTaskId())
                        .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + request.getTaskId()));

                task.setPriority(request.getPriority());
                taskRepository.save(task);

                return taskMapper.modelToDto(task);
            }

            @Override
            public List<TaskManagementDto> fetchTasksByPriority (TasksByPriorityRequest request){
                List<TaskManagement> tasks;

                tasks = taskRepository.findByPriority(request.getPriority());

                return taskMapper.modelListToDtoList(tasks);
            }

            @Override
            public TaskCommentDto addComment (AddCommentRequest request){
                TaskComment comment = new TaskComment();
                comment.setTaskId(request.getTaskId());
                comment.setComment(request.getComment());
                comment.setUserId(request.getUserId());
                comment.setTimestamp(System.currentTimeMillis());

                TaskComment savedComment = commentRepository.save(comment);

                // Log activity
                activityService.logActivity(request.getTaskId(), "COMMENT_ADDED",
                        "User " + request.getUserId() + " added a comment",
                        request.getUserId());

                return taskMapper.commentToDto(savedComment);
            }

            @Override
            public TaskManagementDto findTaskByIdWithHistory (Long id){
                TaskManagement task = taskRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

                TaskManagementDto dto = taskMapper.modelToDto(task);

                // Add activities and comments
                List<TaskActivity> activities = activityRepository.findByTaskIdOrderByTimestamp(id);
                List<TaskComment> comments = commentRepository.findByTaskIdOrderByTimestamp(id);

                dto.setActivities(taskMapper.activityListToDtoList(activities));
                dto.setComments(taskMapper.commentListToDtoList(comments));

                return dto;
            }
        }
