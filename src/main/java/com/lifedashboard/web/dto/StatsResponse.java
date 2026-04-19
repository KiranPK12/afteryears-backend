package com.lifedashboard.web.dto;

import com.lifedashboard.domain.entry.EntryType;

import java.util.Map;

/**
 * Counts of entries per type for the authenticated user.
 */
public record StatsResponse(Map<EntryType, Long> countsByType) {
}
