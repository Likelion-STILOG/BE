package com.stilog.be.worktype;

public record WorkTypeResponse(Long id, String name) {

    public static WorkTypeResponse from(WorkType workType) {
        return new WorkTypeResponse(workType.getId(), workType.getName());
    }
}
