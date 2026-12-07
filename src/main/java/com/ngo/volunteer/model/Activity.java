package com.ngo.volunteer.model;

import java.sql.Timestamp;

public class Activity {

    private int activityId;
    private String title;
    private String description;
    private String category;
    private String location;
    private String scheduleDate;
    private String icon;
    private Timestamp createdAt;

    public Activity() {
    }

    public Activity(int activityId, String title, String description, String category,
                    String location, String scheduleDate, String icon) {
        this.activityId = activityId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.location = location;
        this.scheduleDate = scheduleDate;
        this.icon = icon;
    }

    public int getActivityId() {
        return activityId;
    }

    public void setActivityId(int activityId) {
        this.activityId = activityId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getScheduleDate() {
        return scheduleDate;
    }

    public void setScheduleDate(String scheduleDate) {
        this.scheduleDate = scheduleDate;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
