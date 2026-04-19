package com.lifedashboard.domain.entry.data;

import com.lifedashboard.domain.entry.BaseData;
import com.lifedashboard.domain.entry.EntryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.TypeAlias;

@Data
@NoArgsConstructor
@TypeAlias("PURCHASE")
public class PurchaseData implements BaseData {

  @NotBlank
  private String item;

  @NotNull
  @Positive
  private BigDecimal amount;

  @NotBlank
  private String currency;

  @Override
  public EntryType type() {
    return EntryType.PURCHASE;
  }
}
