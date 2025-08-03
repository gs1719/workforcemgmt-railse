package com.railse.hiring.workforcemgmt.model;


import lombok.Data;

@Data
public class TaskActivity {
    //Logging
    private Long id;
    private Long taskId;
    private String activityType; // values like "CREATED", "STATUS_CHANGED",
                                    // "PRIORITY_CHANGED", "COMMENT_ADDED"
    private String description;
    private Long userId; // User Who has performed the action
    private Long timestamp;
}