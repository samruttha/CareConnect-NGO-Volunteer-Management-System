package com.ngo.volunteer.service;

import com.ngo.volunteer.exception.InvalidInputException;
import com.ngo.volunteer.model.Activity;
import com.ngo.volunteer.model.ActivityRegistration;
import com.ngo.volunteer.repository.ActivityRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * ActivityService - Phase 4 Volunteer Activities Management
 * Manages predefined sample causes and handles volunteer enrollments in MySQL.
 */
@Service
public class ActivityService {

    private final ActivityRepository activityRepository;

    public ActivityService(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
        this.activityRepository.initDefaultActivities();
    }

    /**
     * Returns activities from MySQL, with automatic fallback to realistic predefined sample content.
     */
    public List<Activity> getAllActivities() {
        try {
            List<Activity> list = activityRepository.findAll();
            if (list != null && !list.isEmpty()) {
                return list;
            }
        } catch (Exception e) {
            System.err.println("[CareConnect] Warning: Could not retrieve activities from database (" + e.getMessage() + "). Providing predefined sample content.");
        }
        return getPredefinedSampleActivities();
    }

    public Activity getActivityById(int activityId) {
        try {
            Activity act = activityRepository.findById(activityId);
            if (act != null) return act;
        } catch (Exception ignored) {
        }
        for (Activity a : getPredefinedSampleActivities()) {
            if (a.getActivityId() == activityId) {
                return a;
            }
        }
        return null;
    }

    public boolean registerForActivity(int userId, int activityId) {
        if (userId <= 0 || activityId <= 0) {
            throw new InvalidInputException("Invalid volunteer or activity ID.");
        }

        Activity activity = getActivityById(activityId);
        if (activity == null) {
            throw new InvalidInputException("The specified activity does not exist.");
        }

        if (activityRepository.isUserRegistered(userId, activityId)) {
            throw new InvalidInputException("You are already registered for '" + activity.getTitle() + "'.");
        }

        return activityRepository.registerUser(userId, activityId);
    }

    public boolean cancelRegistration(int userId, int activityId) {
        if (userId <= 0 || activityId <= 0) {
            throw new InvalidInputException("Invalid volunteer or activity ID.");
        }
        return activityRepository.unregisterUser(userId, activityId);
    }

    public List<ActivityRegistration> getRegistrationsForUser(int userId) {
        if (userId <= 0) {
            return new ArrayList<>();
        }
        try {
            return activityRepository.findRegistrationsByUserId(userId);
        } catch (Exception e) {
            System.err.println("[CareConnect] Could not fetch user registrations: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Four realistic sample volunteer activities according to prompt specifications.
     */
    public List<Activity> getPredefinedSampleActivities() {
        List<Activity> sampleList = new ArrayList<>();
        sampleList.add(new Activity(
                1,
                "Food Distribution",
                "Help pack and distribute nutritious meals and essential grocery kits to underprivileged families, homeless shelters, and vulnerable elders.",
                "Community Support",
                "City Community Center, Sector 4",
                "Every Saturday, 9:00 AM - 1:00 PM",
                "🍲"
        ));
        sampleList.add(new Activity(
                2,
                "Teaching Children",
                "Support educational activities, English reading practice, fundamental math, and creative workshops for primary school students.",
                "Education",
                "CareConnect Learning Hub, Ward 12",
                "Every Sunday, 10:00 AM - 12:30 PM",
                "📚"
        ));
        sampleList.add(new Activity(
                3,
                "Animal Care",
                "Assist rescue sanctuary staff with feeding rescued dogs and cats, light grooming, socialization, and animal shelter maintenance.",
                "Animal Welfare",
                "SafePaws Rescue Sanctuary",
                "Every Saturday, 2:00 PM - 5:00 PM",
                "🐾"
        ));
        sampleList.add(new Activity(
                4,
                "Community Clean-up",
                "Participate in neighborhood clean-up drives, plastic waste segregation, recycling awareness, and tree plantation along public parks.",
                "Environment",
                "Riverside Green Park & Lake Area",
                "First Sunday of Month, 7:00 AM - 10:00 AM",
                "🌳"
        ));
        return sampleList;
    }
}
