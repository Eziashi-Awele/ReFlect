package com.reflect.reflect;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record PartnershipRequestCreate(@NotNull UUID recipientId) {
}
