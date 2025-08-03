package com.railse.hiring.workforcemgmt.model;



import lombok.Data;

@Data
public class TaskComment {
    //Adding the comment
    private Long id;
    private Long taskId;
    private String comment;
    private Long userId; // Who added the comment
    private Long timestamp;
}
