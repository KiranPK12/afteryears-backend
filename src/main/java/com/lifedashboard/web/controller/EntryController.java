package com.lifedashboard.web.controller;

import com.lifedashboard.service.EntryService;
import com.lifedashboard.web.dto.CreateEntryRequest;
import com.lifedashboard.web.dto.EntryResponse;
import com.lifedashboard.web.dto.StatsResponse;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/entries")
@RequiredArgsConstructor
public class EntryController {

  private final EntryService entryService;

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public EntryResponse create(@AuthenticationPrincipal Jwt jwt,
      @Valid @RequestBody CreateEntryRequest request) {
    String subject = jwt.getSubject();
    log.debug("POST /entries sub={}", subject);
    return entryService.create(subject, Optional.ofNullable(jwt.getClaimAsString("email")),
        nameClaim(jwt), request);
  }

  @GetMapping
  public List<EntryResponse> list(@AuthenticationPrincipal Jwt jwt) {
    String subject = jwt.getSubject();
    log.debug("GET /entries sub={}", subject);
    return entryService.listForUser(subject, Optional.ofNullable(jwt.getClaimAsString("email")),
        nameClaim(jwt));
  }

  @GetMapping("/stats")
  public StatsResponse stats(@AuthenticationPrincipal Jwt jwt) {
    String subject = jwt.getSubject();
    log.debug("GET /entries/stats sub={}", subject);
    return entryService.statsForUser(subject, Optional.ofNullable(jwt.getClaimAsString("email")),
        nameClaim(jwt));
  }

  private static Optional<String> nameClaim(Jwt jwt) {
    String name = jwt.getClaimAsString("name");
    if (name != null && !name.isBlank()) {
      return Optional.of(name);
    }
    return Optional.ofNullable(jwt.getClaimAsString("nickname"));
  }
}
