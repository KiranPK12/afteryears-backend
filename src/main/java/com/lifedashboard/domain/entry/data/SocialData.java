package com.lifedashboard.domain.entry.data;

import com.lifedashboard.domain.entry.BaseData;
import com.lifedashboard.domain.entry.EntryType;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.TypeAlias;

@Data
@NoArgsConstructor
@TypeAlias("SOCIAL")
public class SocialData implements BaseData {

  @NotBlank
  private String personOrGroup;

  private String context;

  @Override
  public EntryType type() {
    return EntryType.SOCIAL;
  }
}
