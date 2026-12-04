package com.reflect.reflect;

import java.util.List;
import java.util.UUID;

public record PartnerProgressResponse(UUID partnerId, String firstName, String lastName,
		List<PartnerGoalProgress> goals) {
}
