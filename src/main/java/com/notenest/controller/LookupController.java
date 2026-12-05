package com.notenest.controller;

import com.notenest.repository.DepartmentRepository;
import com.notenest.repository.SemesterRepository;
import com.notenest.repository.SubjectRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lookups")
public class LookupController {

    public record DepartmentDto(Long id, String name) {
    }

    public record SemesterDto(Long id, int number, String name) {
    }

    public record SubjectDto(Long id, String code, String name, Long departmentId, Long semesterId) {
    }

    public record LookupResponse(List<DepartmentDto> departments,
                                 List<SemesterDto> semesters,
                                 List<SubjectDto> subjects) {
    }

    private final DepartmentRepository departmentRepository;
    private final SemesterRepository semesterRepository;
    private final SubjectRepository subjectRepository;

    public LookupController(DepartmentRepository departmentRepository,
                            SemesterRepository semesterRepository,
                            SubjectRepository subjectRepository) {
        this.departmentRepository = departmentRepository;
        this.semesterRepository = semesterRepository;
        this.subjectRepository = subjectRepository;
    }

    @GetMapping
    public LookupResponse lookups() {
        return new LookupResponse(
                departmentRepository.findAllByOrderByNameAsc().stream()
                        .map(d -> new DepartmentDto(d.getId(), d.getName())).toList(),
                semesterRepository.findAllByOrderBySemesterNumberAsc().stream()
                        .map(s -> new SemesterDto(s.getId(), s.getSemesterNumber(), s.getName())).toList(),
                subjectRepository.findAllByOrderByCodeAsc().stream()
                        .map(s -> new SubjectDto(s.getId(), s.getCode(), s.getName(),
                                s.getDepartment().getId(), s.getSemester().getId())).toList());
    }
}
