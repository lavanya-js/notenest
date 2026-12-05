package com.notenest.dto;

import com.notenest.entity.Note;
import java.time.LocalDateTime;

public record NoteResponse(
        Long id,
        String title,
        String description,
        String topic,
        String originalFilename,
        long fileSize,
        String fileType,
        Long subjectId,
        String subjectCode,
        String subjectName,
        Long departmentId,
        String departmentName,
        Long semesterId,
        int semesterNumber,
        String uploadedByName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        boolean canModify) {

    public static NoteResponse from(Note note, boolean canModify) {
        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getDescription(),
                note.getTopic(),
                note.getOriginalFilename(),
                note.getFileSize(),
                note.getFileType(),
                note.getSubject().getId(),
                note.getSubject().getCode(),
                note.getSubject().getName(),
                note.getSubject().getDepartment().getId(),
                note.getSubject().getDepartment().getName(),
                note.getSubject().getSemester().getId(),
                note.getSubject().getSemester().getSemesterNumber(),
                note.getUploadedBy().getFullName(),
                note.getCreatedAt(),
                note.getUpdatedAt(),
                canModify);
    }
}
