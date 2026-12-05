package com.notenest.repository;

import com.notenest.entity.Semester;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SemesterRepository extends JpaRepository<Semester, Long> {

    List<Semester> findAllByOrderBySemesterNumberAsc();
}
