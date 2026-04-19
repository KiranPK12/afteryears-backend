package com.lifedashboard.domain.entry;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "entries")
@CompoundIndex(name = "user_type_created", def = "{'userId': 1, 'type': 1, 'createdAt': -1}")
@Getter
@Setter
@NoArgsConstructor
public class Entry {

  @Id
  private String id;

  @Indexed
  @NotNull
  private String userId;

  @Indexed
  @NotNull
  private EntryType type;

  @NotNull
  @Valid
  private BaseData data;

  @CreatedDate
  private Instant createdAt;

  @LastModifiedDate
  private Instant updatedAt;

  public Entry(String userId, EntryType type, BaseData data) {
    this.userId = userId;
    this.type = type;
    this.data = data;
  }
}
