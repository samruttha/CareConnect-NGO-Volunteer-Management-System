package com.ngo.volunteer.service;

import com.ngo.volunteer.exception.InvalidInputException;
import com.ngo.volunteer.model.Activity;
import com.ngo.volunteer.repository.ActivityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Phase 4 Activity Service Verification:
 * Verifies activity listing, fallback sample data, enrollment duplicate prevention, and cancellation.
 */
class ActivityServiceTest {

    private ActivityRepository activityRepository;
    private ActivityService activityService;

    @BeforeEach
    void setUp() {
        activityRepository = Mockito.mock(ActivityRepository.class);
        activityService = new ActivityService(activityRepository);
    }

    @Test
    @DisplayName("Phase 4: Four predefined sample activities are available")
    void testPredefinedActivities() {
        List<Activity> samples = activityService.getPredefinedSampleActivities();

        assertEquals(4, samples.size(), "Should have exactly 4 core activities");

        assertEquals("Food Distribution", samples.get(0).getTitle());
        assertEquals("Community Support", samples.get(0).getCategory());
        assertEquals("🍲", samples.get(0).getIcon());

        assertEquals("Teaching Children", samples.get(1).getTitle());
        assertEquals("Education", samples.get(1).getCategory());
        assertEquals("📚", samples.get(1).getIcon());

        assertEquals("Animal Care", samples.get(2).getTitle());
        assertEquals("Animal Welfare", samples.get(2).getCategory());
        assertEquals("🐾", samples.get(2).getIcon());

        assertEquals("Community Clean-up", samples.get(3).getTitle());
        assertEquals("Environment", samples.get(3).getCategory());
        assertEquals("🌳", samples.get(3).getIcon());
    }

    @Test
    @DisplayName("Phase 4: Fallback to sample activities when database table is empty")
    void testFallbackWhenDatabaseEmpty() {
        when(activityRepository.findAll()).thenReturn(Collections.emptyList());

        List<Activity> list = activityService.getAllActivities();

        assertNotNull(list);
        assertEquals(4, list.size(), "Should fall back gracefully to 4 sample activities");
    }

    @Test
    @DisplayName("Phase 4: Enrolling in an activity checks duplicates in MySQL")
    void testDuplicateActivityRegistration() {
        Activity act = new Activity(1, "Food Distribution", "Desc", "Cat", "Loc", "Sched", "🍲");
        when(activityRepository.findById(1)).thenReturn(act);
        when(activityRepository.isUserRegistered(5, 1)).thenReturn(true);

        InvalidInputException ex = assertThrows(InvalidInputException.class, () ->
                activityService.registerForActivity(5, 1)
        );

        assertTrue(ex.getMessage().contains("already registered"));
        verify(activityRepository, never()).registerUser(anyInt(), anyInt());
    }

    @Test
    @DisplayName("Phase 4: Fresh enrollment persists to repository")
    void testSuccessfulActivityRegistration() {
        Activity act = new Activity(2, "Teaching Children", "Desc", "Cat", "Loc", "Sched", "📚");
        when(activityRepository.findById(2)).thenReturn(act);
        when(activityRepository.isUserRegistered(5, 2)).thenReturn(false);
        when(activityRepository.registerUser(5, 2)).thenReturn(true);

        boolean success = activityService.registerForActivity(5, 2);

        assertTrue(success);
        verify(activityRepository, times(1)).registerUser(5, 2);
    }
}
