package com.notenest.repository;

import com.notenest.entity.Note;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NoteRepository extends JpaRepository<Note, Long> {

    @Query("""
            SELECT n FROM Note n
            WHERE (LOWER(n.title) LIKE :keyword
                   OR LOWER(n.topic) LIKE :keyword
                   OR LOWER(COALESCE(n.description, '')) LIKE :keyword)
              AND LOWER(n.topic) LIKE :topic
              AND (:departmentId IS NULL OR n.subject.department.id = :departmentId)
              AND (:semesterId IS NULL OR n.subject.semester.id = :semesterId)
              AND (:subjectId IS NULL OR n.subject.id = :subjectId)
            """)
    Page<Note> search(@Param("keyword") String keyword,
                      @Param("topic") String topic,
                      @Param("departmentId") Long departmentId,
                      @Param("semesterId") Long semesterId,
                      @Param("subjectId") Long subjectId,
                      Pageable pageable);

    Page<Note> findByUploadedById(Long userId, Pageable pageable);
}
