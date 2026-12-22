package com.stilog.be.worktype;

public record WorkTypeResponse(Long id, String name, long workCount) {

    public static WorkTypeResponse from(WorkType workType) {
        return new WorkTypeResponse(workType.getId(), workType.getName(), 0);
    }
}
