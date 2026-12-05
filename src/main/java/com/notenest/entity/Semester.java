package com.notenest.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "semesters")
public class Semester {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "semester_number", nullable = false, unique = true)
    private int semesterNumber;

    @Column(nullable = false, length = 30)
    private String name;

    protected Semester() {
        // required by JPA
    }

    public Long getId() {
        return id;
    }

    public int getSemesterNumber() {
        return semesterNumber;
    }

    public String getName() {
        return name;
    }
}
