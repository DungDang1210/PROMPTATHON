package com.unibutler.repo;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.unibutler.model.Schedule;

@Repository
public interface ScheduleRepo extends MongoRepository<Schedule, String> {
    List<Schedule> findByUserIdAndIsActiveTrueOrderByUploadedAtDesc(String userId);
    List<Schedule> findByUserIdOrderByUploadedAtDesc(String userId);
}
