package com.lifedashboard.web.dto;

import com.lifedashboard.domain.entry.BaseData;
import com.lifedashboard.domain.entry.Entry;
import com.lifedashboard.domain.entry.EntryType;

import java.time.Instant;

public record EntryResponse(String id, EntryType type, BaseData data, Instant createdAt,
                            Instant updatedAt) {

  public static EntryResponse from(Entry entry) {
    return new EntryResponse(entry.getId(), entry.getType(), entry.getData(), entry.getCreatedAt(),
        entry.getUpdatedAt());
  }
}
