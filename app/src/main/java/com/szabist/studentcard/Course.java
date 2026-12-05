package com.szabist.studentcard;

/**
 * Represents an enrolled academic course stored in SQLite.
 */
public class Course {
    private final long id;
    private final String code;
    private final String title;
    private final String instructor;
    private final String schedule;
    private final int creditHours;
    private String status;

    public Course(long id, String code, String title, String instructor,
                  String schedule, int creditHours, String status) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.instructor = instructor;
        this.schedule = schedule;
        this.creditHours = creditHours;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public String getInstructor() {
        return instructor;
    }

    public String getSchedule() {
        return schedule;
    }

    public int getCreditHours() {
        return creditHours;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
