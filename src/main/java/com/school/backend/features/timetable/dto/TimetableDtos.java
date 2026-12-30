package com.school.backend.features.timetable.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Builder;
import lombok.Data;

public class TimetableDtos {

    @Data
    public static class SlotRequest {
        @NotBlank private String name;
        private Integer slotOrder;
        @NotNull private LocalTime startTime;
        @NotNull private LocalTime endTime;
        private Boolean breakSlot;
    }

    @Data
    public static class EntryRequest {
        @NotNull private Long classId;
        private Long sectionId;
        @NotNull private DayOfWeek dayOfWeek;
        @NotNull private Long periodSlotId;
        @NotNull private Long subjectId;
        private String subjectName;
        private Long teacherId;
        private String teacherName;
        private String roomNumber;
    }

    @Data
    public static class SubstituteRequest {
        @NotNull private Long timetableEntryId;
        @NotNull private LocalDate allocationDate;
        private Long originalTeacherId;
        @NotNull private Long substituteTeacherId;
        private String substituteTeacherName;
        private String remarks;
    }

    @Data
    @Builder
    public static class Request {
        private SlotRequest slot;
        private EntryRequest entry;
        private SubstituteRequest substitute;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String message;
    }
}