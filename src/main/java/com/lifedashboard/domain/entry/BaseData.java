package com.lifedashboard.domain.entry;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.lifedashboard.domain.entry.data.FitnessData;
import com.lifedashboard.domain.entry.data.MemoryData;
import com.lifedashboard.domain.entry.data.MilestoneData;
import com.lifedashboard.domain.entry.data.PlaceData;
import com.lifedashboard.domain.entry.data.PurchaseData;
import com.lifedashboard.domain.entry.data.SalaryData;
import com.lifedashboard.domain.entry.data.SocialData;
import com.lifedashboard.domain.entry.data.TripData;
import com.lifedashboard.domain.entry.data.WinData;

/**
 * Polymorphic payload for an {@link com.lifedashboard.domain.entry.Entry}.
 * <p>
 * Jackson: {@code type} is supplied by the parent
 * {@link com.lifedashboard.web.dto.CreateEntryRequest}
 * ({@link JsonTypeInfo.As#EXTERNAL_PROPERTY}), so clients send one {@code type} at the top level
 * and
 * type-specific fields nested under {@code data}.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXTERNAL_PROPERTY,
    property = "type")
@JsonSubTypes({@JsonSubTypes.Type(value = TripData.class, name = "TRIP"),
    @JsonSubTypes.Type(value = PlaceData.class, name = "PLACE"),
    @JsonSubTypes.Type(value = SocialData.class, name = "SOCIAL"),
    @JsonSubTypes.Type(value = PurchaseData.class, name = "PURCHASE"),
    @JsonSubTypes.Type(value = SalaryData.class, name = "SALARY"),
    @JsonSubTypes.Type(value = WinData.class, name = "WIN"),
    @JsonSubTypes.Type(value = MemoryData.class, name = "MEMORY"),
    @JsonSubTypes.Type(value = FitnessData.class, name = "FITNESS"),
    @JsonSubTypes.Type(value = MilestoneData.class, name = "MILESTONE")})
public interface BaseData {

  /**
   * Discriminator aligned with {@link EntryType} for validation and queries.
   */
  EntryType type();
}
