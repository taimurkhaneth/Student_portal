package com.szabist.studentcard;

/**
 * Represents a campus facility or student card service.
 */
public class CampusService {
    private final String title;
    private final String description;
    private final String status;
    private final String location;

    public CampusService(String title, String description, String status, String location) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.location = location;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public String getLocation() {
        return location;
    }
}
