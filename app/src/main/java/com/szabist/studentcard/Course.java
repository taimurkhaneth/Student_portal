package com.szabist.studentcard;

/**
 * Represents an enrolled academic course for the student.
 */
public class Course {
    private final String code;
    private final String title;
    private final String instructor;
    private final String schedule;
    private final int creditHours;

    public Course(String code, String title, String instructor, String schedule, int creditHours) {
        this.code = code;
        this.title = title;
        this.instructor = instructor;
        this.schedule = schedule;
        this.creditHours = creditHours;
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
}
