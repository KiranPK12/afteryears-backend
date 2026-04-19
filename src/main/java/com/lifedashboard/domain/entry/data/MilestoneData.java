package com.lifedashboard.domain.entry.data;

import com.lifedashboard.domain.entry.BaseData;
import com.lifedashboard.domain.entry.EntryType;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.TypeAlias;

@Data
@NoArgsConstructor
@TypeAlias("MILESTONE")
public class MilestoneData implements BaseData {

  @NotBlank
  private String title;

  private String significance;

  @Override
  public EntryType type() {
    return EntryType.MILESTONE;
  }
}
