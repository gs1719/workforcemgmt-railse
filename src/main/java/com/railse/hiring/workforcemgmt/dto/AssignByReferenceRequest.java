package com.railse.hiring.workforcemgmt.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.railse.hiring.workforcemgmt.model.enums.ReferenceType;

import lombok.Data;
import lombok.Getter;

@Data  // This provides both getters AND setters
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class AssignByReferenceRequest {
	private Long referenceId;
	   private ReferenceType referenceType;
	   private Long assigneeId;
}
