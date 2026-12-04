package com.reflect.reflect;

import jakarta.validation.constraints.NotNull;

public record TaskCompletionRequest(@NotNull Boolean completed) {
}
