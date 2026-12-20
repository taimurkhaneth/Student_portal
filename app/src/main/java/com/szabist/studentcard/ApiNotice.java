package com.szabist.studentcard;

/**
 * Model representing a campus notice / post returned by the REST API.
 */
public class ApiNotice {
    private final long id;
    private final int userId;
    private String title;
    private String body;

    public ApiNotice(long id, int userId, String title, String body) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.body = body;
    }

    public long getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }
}
