package com.lifedashboard.domain.entry.data;

import com.lifedashboard.domain.entry.BaseData;
import com.lifedashboard.domain.entry.EntryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.TypeAlias;

@Data
@NoArgsConstructor
@TypeAlias("FITNESS")
public class FitnessData implements BaseData {

  @NotBlank
  private String activity;

  @NotNull
  @PositiveOrZero
  private Integer durationMinutes;

  private Double distanceKm;

  @Override
  public EntryType type() {
    return EntryType.FITNESS;
  }
}
