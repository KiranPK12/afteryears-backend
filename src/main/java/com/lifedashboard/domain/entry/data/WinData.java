package com.lifedashboard.domain.entry.data;

import com.lifedashboard.domain.entry.BaseData;
import com.lifedashboard.domain.entry.EntryType;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.TypeAlias;

@Data
@NoArgsConstructor
@TypeAlias("WIN")
public class WinData implements BaseData {

  @NotBlank
  private String title;

  private String description;

  @Override
  public EntryType type() {
    return EntryType.WIN;
  }
}
