package com.lifedashboard.repository;

import com.lifedashboard.domain.entry.Entry;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface EntryRepository extends MongoRepository<Entry, String> {

  List<Entry> findByUserIdOrderByCreatedAtDesc(String userId);
}
