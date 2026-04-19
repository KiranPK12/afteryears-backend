package com.lifedashboard.web.dto;

import com.lifedashboard.domain.entry.BaseData;
import com.lifedashboard.domain.entry.EntryType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * Create payload. {@code type} drives Jackson polymorphism for {@code data}
 * ({@link com.fasterxml.jackson.annotation.JsonTypeInfo.As#EXTERNAL_PROPERTY} on {@link BaseData}).
 */
public record CreateEntryRequest(@NotNull EntryType type, @NotNull @Valid BaseData data) {
}
