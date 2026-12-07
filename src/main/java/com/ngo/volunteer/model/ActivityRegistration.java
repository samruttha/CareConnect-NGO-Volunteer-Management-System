package com.ngo.volunteer.model;

import java.sql.Timestamp;

public class ActivityRegistration {

    private int registrationId;
    private int userId;
    private int activityId;
    private Timestamp registeredAt;

    // Additional display fields for views
    private String volunteerName;
    private String volunteerUsername;
    private String volunteerEmail;
    private String activityTitle;
    private String activityCategory;
    private String activityScheduleDate;
    private String activityLocation;
    private String activityIcon;

    public ActivityRegistration() {
    }

    public ActivityRegistration(int registrationId, int userId, int activityId, Timestamp registeredAt) {
        this.registrationId = registrationId;
        this.userId = userId;
        this.activityId = activityId;
        this.registeredAt = registeredAt;
    }

    public int getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(int registrationId) {
        this.registrationId = registrationId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getActivityId() {
        return activityId;
    }

    public void setActivityId(int activityId) {
        this.activityId = activityId;
    }

    public Timestamp getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(Timestamp registeredAt) {
        this.registeredAt = registeredAt;
    }

    public String getVolunteerName() {
        return volunteerName;
    }

    public void setVolunteerName(String volunteerName) {
        this.volunteerName = volunteerName;
    }

    public String getVolunteerUsername() {
        return volunteerUsername;
    }

    public void setVolunteerUsername(String volunteerUsername) {
        this.volunteerUsername = volunteerUsername;
    }

    public String getVolunteerEmail() {
        return volunteerEmail;
    }

    public void setVolunteerEmail(String volunteerEmail) {
        this.volunteerEmail = volunteerEmail;
    }

    public String getActivityTitle() {
        return activityTitle;
    }

    public void setActivityTitle(String activityTitle) {
        this.activityTitle = activityTitle;
    }

    public String getActivityCategory() {
        return activityCategory;
    }

    public void setActivityCategory(String activityCategory) {
        this.activityCategory = activityCategory;
    }

    public String getActivityScheduleDate() {
        return activityScheduleDate;
    }

    public void setActivityScheduleDate(String activityScheduleDate) {
        this.activityScheduleDate = activityScheduleDate;
    }

    public String getActivityLocation() {
        return activityLocation;
    }

    public void setLocation(String activityLocation) {
        this.activityLocation = activityLocation;
    }

    public String getActivityIcon() {
        return activityIcon;
    }

    public void setActivityIcon(String activityIcon) {
        this.activityIcon = activityIcon;
    }
}
