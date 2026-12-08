package com.pet.habits_spring.dto;

import java.util.List;

public record ReorderTasksRequest(
        List<Long> taskIds
) {
}
