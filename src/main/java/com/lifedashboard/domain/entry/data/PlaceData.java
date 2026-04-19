package com.lifedashboard.domain.entry.data;

import com.lifedashboard.domain.entry.BaseData;
import com.lifedashboard.domain.entry.EntryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.TypeAlias;

@Data
@NoArgsConstructor
@TypeAlias("PLACE")
public class PlaceData implements BaseData {

  @NotBlank
  private String name;

  private String address;

  @NotNull
  private Double latitude;

  @NotNull
  private Double longitude;

  @Override
  public EntryType type() {
    return EntryType.PLACE;
  }
}
