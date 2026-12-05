package com.iiitb.erp.entity;

import jakarta.persistence.*;

/**
 * Represents a scheduled weekly session (day, time, room, building) for a course.
 */
@Entity
@Table(
    name = "course_schedule",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_schedule_room_slot",
        columnNames = {"day", "time", "room", "building"}
    )
)
public class CourseSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "time", nullable = false, length = 40)
    private String time;

    @Column(name = "day", nullable = false, length = 20)
    private String day;

    @Column(name = "room", nullable = false, length = 30)
    private String room;

    @Column(name = "building", nullable = false, length = 80)
    private String building;

    public CourseSchedule() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }
}
