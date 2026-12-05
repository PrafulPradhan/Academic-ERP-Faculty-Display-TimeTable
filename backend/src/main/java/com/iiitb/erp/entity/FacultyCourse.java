package com.iiitb.erp.entity;

import jakarta.persistence.*;

/**
 * Join entity mapping faculty (Employees) to the courses they teach.
 */
@Entity
@Table(
    name = "faculty_courses",
    uniqueConstraints = @UniqueConstraint(name = "uq_faculty_course", columnNames = {"faculty", "course_id"})
)
public class FacultyCourse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "faculty", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    public FacultyCourse() {
    }

    public FacultyCourse(Employee employee, Course course) {
        this.employee = employee;
        this.course = course;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }
}
