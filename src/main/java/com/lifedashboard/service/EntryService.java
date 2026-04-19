package com.lifedashboard.service;

import com.lifedashboard.domain.entry.Entry;
import com.lifedashboard.domain.entry.EntryType;
import com.lifedashboard.error.BadRequestException;
import com.lifedashboard.repository.EntryRepository;
import com.lifedashboard.web.dto.CreateEntryRequest;
import com.lifedashboard.web.dto.EntryResponse;
import com.lifedashboard.web.dto.StatsResponse;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EntryService {

  private final EntryRepository entryRepository;
  private final MongoTemplate mongoTemplate;
  private final UserService userService;

  public EntryResponse create(String auth0Subject, Optional<String> email, Optional<String> name,
      CreateEntryRequest request) {
    log.info("create entry sub={} type={}", auth0Subject, request.type());
    userService.ensureUser(auth0Subject, email, name);
    if (request.type() != request.data().type()) {
      throw new BadRequestException("Field 'type' must match the concrete payload type of 'data'");
    }
    Entry saved = entryRepository.save(new Entry(auth0Subject, request.type(), request.data()));
    log.debug("create entry saved id={}", saved.getId());
    return EntryResponse.from(saved);
  }

  public List<EntryResponse> listForUser(String auth0Subject, Optional<String> email,
      Optional<String> name) {
    log.debug("list entries sub={}", auth0Subject);
    userService.ensureUser(auth0Subject, email, name);
    return entryRepository.findByUserIdOrderByCreatedAtDesc(auth0Subject).stream()
        .map(EntryResponse::from).toList();
  }

  public StatsResponse statsForUser(String auth0Subject, Optional<String> email,
      Optional<String> name) {
    log.debug("stats sub={}", auth0Subject);
    userService.ensureUser(auth0Subject, email, name);
    Aggregation aggregation =
        Aggregation.newAggregation(Aggregation.match(Criteria.where("userId").is(auth0Subject)),
            Aggregation.group("type").count().as("count"),
            Aggregation.project("count").and("_id").as("type").andExclude("_id"));

    AggregationResults<Document> results =
        mongoTemplate.aggregate(aggregation, "entries", Document.class);

    Map<EntryType, Long> counts = new EnumMap<>(EntryType.class);
    for (EntryType t : EntryType.values()) {
      counts.put(t, 0L);
    }
    for (Document row : results.getMappedResults()) {
      String typeKey = row.getString("type");
      Number n = row.get("count", Number.class);
      long c = n == null ? 0L : n.longValue();
      counts.put(EntryType.valueOf(typeKey), c);
    }
    return new StatsResponse(Map.copyOf(counts));
  }
}
