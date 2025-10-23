package com.unibutler.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.unibutler.model.Schedule;
import com.unibutler.repo.ScheduleRepo;

@Service
public class ScheduleService {

    private final ScheduleRepo scheduleRepo;
    private final Path uploadPath = Paths.get("uploads/schedules");

    public ScheduleService(ScheduleRepo scheduleRepo) {
        this.scheduleRepo = scheduleRepo;
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    public Schedule uploadSchedule(String userId, MultipartFile file, String description) {
        try {
            // Validate file
            if (file.isEmpty()) {
                throw new RuntimeException("File is empty");
            }

            // Generate unique filename
            String originalFileName = file.getOriginalFilename();
            String fileExtension = getFileExtension(originalFileName);
            String uniqueFileName = UUID.randomUUID().toString() + "." + fileExtension;
            Path filePath = uploadPath.resolve(uniqueFileName);

            // Save file
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Create schedule record
            Schedule schedule = new Schedule();
            schedule.setUserId(userId);
            schedule.setFileName(uniqueFileName);
            schedule.setOriginalFileName(originalFileName);
            schedule.setFileType(file.getContentType());
            schedule.setFileSize(file.getSize());
            schedule.setFilePath(filePath.toString());
            schedule.setDescription(description);
            schedule.setUploadedAt(LocalDateTime.now());
            schedule.setUpdatedAt(LocalDateTime.now());
            schedule.setActive(true);

            return scheduleRepo.save(schedule);

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    public List<Schedule> getUserSchedules(String userId) {
        return scheduleRepo.findByUserIdAndIsActiveTrueOrderByUploadedAtDesc(userId);
    }

    public Schedule getScheduleById(String scheduleId) {
        return scheduleRepo.findById(scheduleId)
                .filter(Schedule::isActive)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));
    }

    public void deleteSchedule(String scheduleId, String userId) {
        Schedule schedule = getScheduleById(scheduleId);

        if (!schedule.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized to delete this schedule");
        }

        // Mark as inactive instead of deleting
        schedule.setActive(false);
        schedule.setUpdatedAt(LocalDateTime.now());
        scheduleRepo.save(schedule);

        // Optionally delete the file
        try {
            Files.deleteIfExists(Paths.get(schedule.getFilePath()));
        } catch (IOException e) {
            // Log error but don't fail the operation
            System.err.println("Failed to delete file: " + schedule.getFilePath());
        }
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf('.') == -1) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1);
    }
}
