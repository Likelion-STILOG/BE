package com.stilog.be.work;

import jakarta.validation.constraints.Size;

public record WorkUpdateRequest(@Size(max = 100) String name, @Size(max = 30) String type,
                                @Size(max = 500) String goal, WorkStatus status) {
    boolean invalid() {
        return (name == null && type == null && goal == null && status == null)
                || (name != null && name.isBlank()) || (type != null && type.isBlank())
                || (goal != null && goal.isBlank());
    }
}
