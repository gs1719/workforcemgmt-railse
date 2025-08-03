package com.railse.hiring.workforcemgmt.service;

import com.railse.hiring.workforcemgmt.model.TaskActivity;
import com.railse.hiring.workforcemgmt.repository.TaskActivityRepository;
import org.springframework.stereotype.Service;

@Service
public class ActivityService {
    private final TaskActivityRepository activityRepository;

    public ActivityService(TaskActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    public void logActivity(Long taskId, String activityType, String description, Long userId) {
        TaskActivity activity = new TaskActivity();
        activity.setTaskId(taskId);
        activity.setActivityType(activityType);
        activity.setDescription(description);
        activity.setUserId(userId);
        activity.setTimestamp(System.currentTimeMillis());
        activityRepository.save(activity);
    }
}