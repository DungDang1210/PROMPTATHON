package com.unibutler.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.unibutler.model.Schedule;
import com.unibutler.model.User;
import com.unibutler.service.AuthService;
import com.unibutler.service.ScheduleService;

@RestController
@RequestMapping("/api/schedules")
public class ScheduleController {

    private final ScheduleService scheduleService;
    private final AuthService authService;

    public ScheduleController(ScheduleService scheduleService, AuthService authService) {
        this.scheduleService = scheduleService;
        this.authService = authService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadSchedule(
            @RequestHeader("X-Auth-Token") String token,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) {
        try {
            User user = authService.requireUser(token);
            String userId = user.getId();

            Schedule schedule = scheduleService.uploadSchedule(userId, file, description);

            return ResponseEntity.ok(Map.of(
                "message", "Schedule uploaded successfully",
                "schedule", schedule
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Internal server error"));
        }
    }

    @GetMapping
    public ResponseEntity<?> getUserSchedules(@RequestHeader("X-Auth-Token") String token) {
        try {
            User user = authService.requireUser(token);
            String userId = user.getId();

            List<Schedule> schedules = scheduleService.getUserSchedules(userId);

            return ResponseEntity.ok(Map.of("schedules", schedules));

        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getScheduleById(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable String id) {
        try {
            User user = authService.requireUser(token);
            String userId = user.getId();

            Schedule schedule = scheduleService.getScheduleById(id);

            // Check if user owns this schedule
            if (!schedule.getUserId().equals(userId)) {
                return ResponseEntity.status(403).body(Map.of("error", "Unauthorized"));
            }

            return ResponseEntity.ok(schedule);

        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSchedule(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable String id) {
        try {
            User user = authService.requireUser(token);
            String userId = user.getId();

            scheduleService.deleteSchedule(id, userId);

            return ResponseEntity.ok(Map.of("message", "Schedule deleted successfully"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Internal server error"));
        }
    }
}
