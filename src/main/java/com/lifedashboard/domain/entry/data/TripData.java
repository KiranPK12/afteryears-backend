package com.lifedashboard.domain.entry.data;

import com.lifedashboard.domain.entry.BaseData;
import com.lifedashboard.domain.entry.EntryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.TypeAlias;

@Data
@NoArgsConstructor
@TypeAlias("TRIP")
public class TripData implements BaseData {

  @NotBlank
  private String destination;

  @NotNull
  private LocalDate startDate;

  @NotNull
  private LocalDate endDate;

  private String notes;

  @Override
  public EntryType type() {
    return EntryType.TRIP;
  }
}
