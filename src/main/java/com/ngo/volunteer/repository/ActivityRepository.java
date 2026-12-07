package com.ngo.volunteer.repository;

import com.ngo.volunteer.model.Activity;
import com.ngo.volunteer.model.ActivityRegistration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class ActivityRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Activity> activityRowMapper = new RowMapper<>() {
        @Override
        public Activity mapRow(ResultSet rs, int rowNum) throws SQLException {
            Activity act = new Activity();
            act.setActivityId(rs.getInt("activity_id"));
            act.setTitle(rs.getString("title"));
            act.setDescription(rs.getString("description"));
            act.setCategory(rs.getString("category"));
            act.setLocation(rs.getString("location"));
            act.setScheduleDate(rs.getString("schedule_date"));
            act.setIcon(rs.getString("icon"));
            act.setCreatedAt(rs.getTimestamp("created_at"));
            return act;
        }
    };

    private final RowMapper<ActivityRegistration> registrationRowMapper = new RowMapper<>() {
        @Override
        public ActivityRegistration mapRow(ResultSet rs, int rowNum) throws SQLException {
            ActivityRegistration reg = new ActivityRegistration();
            reg.setRegistrationId(rs.getInt("registration_id"));
            reg.setUserId(rs.getInt("user_id"));
            reg.setActivityId(rs.getInt("activity_id"));
            reg.setRegisteredAt(rs.getTimestamp("registered_at"));
            reg.setVolunteerName(rs.getString("full_name"));
            reg.setVolunteerUsername(rs.getString("username"));
            reg.setVolunteerEmail(rs.getString("email"));
            reg.setActivityTitle(rs.getString("title"));
            reg.setActivityCategory(rs.getString("category"));
            reg.setActivityScheduleDate(rs.getString("schedule_date"));
            reg.setLocation(rs.getString("location"));
            reg.setActivityIcon(rs.getString("icon"));
            return reg;
        }
    };

    public ActivityRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Activity> findAll() {
        String sql = "SELECT * FROM activities ORDER BY activity_id ASC";
        return jdbcTemplate.query(sql, activityRowMapper);
    }

    public Activity findById(int activityId) {
        String sql = "SELECT * FROM activities WHERE activity_id = ?";
        List<Activity> list = jdbcTemplate.query(sql, activityRowMapper, activityId);
        return list.isEmpty() ? null : list.get(0);
    }

    public int countActivities() {
        String sql = "SELECT COUNT(*) FROM activities";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    public boolean isUserRegistered(int userId, int activityId) {
        String sql = "SELECT COUNT(*) FROM activity_registrations WHERE user_id = ? AND activity_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId, activityId);
        return count != null && count > 0;
    }

    public boolean registerUser(int userId, int activityId) {
        if (isUserRegistered(userId, activityId)) {
            return false;
        }
        String sql = "INSERT INTO activity_registrations (user_id, activity_id) VALUES (?, ?)";
        return jdbcTemplate.update(sql, userId, activityId) > 0;
    }

    public boolean unregisterUser(int userId, int activityId) {
        String sql = "DELETE FROM activity_registrations WHERE user_id = ? AND activity_id = ?";
        return jdbcTemplate.update(sql, userId, activityId) > 0;
    }

    public List<ActivityRegistration> findRegistrationsByUserId(int userId) {
        String sql = """
            SELECT r.registration_id, r.user_id, r.activity_id, r.registered_at,
                   u.full_name, u.username, u.email,
                   a.title, a.category, a.schedule_date, a.location, a.icon
            FROM activity_registrations r
            JOIN users u ON r.user_id = u.user_id
            JOIN activities a ON r.activity_id = a.activity_id
            WHERE r.user_id = ?
            ORDER BY r.registered_at DESC
            """;
        return jdbcTemplate.query(sql, registrationRowMapper, userId);
    }

    public List<ActivityRegistration> findAllRegistrations() {
        String sql = """
            SELECT r.registration_id, r.user_id, r.activity_id, r.registered_at,
                   u.full_name, u.username, u.email,
                   a.title, a.category, a.schedule_date, a.location, a.icon
            FROM activity_registrations r
            JOIN users u ON r.user_id = u.user_id
            JOIN activities a ON r.activity_id = a.activity_id
            ORDER BY r.registered_at DESC
            """;
        return jdbcTemplate.query(sql, registrationRowMapper);
    }

    public int countRegistrations() {
        String sql = "SELECT COUNT(*) FROM activity_registrations";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    public void initDefaultActivities() {
        try {
            if (countActivities() == 0) {
                String sql = """
                    INSERT INTO activities (activity_id, title, description, category, location, schedule_date, icon)
                    VALUES 
                    (1, 'Food Distribution', 'Help pack and distribute nutritious meals and grocery kits to underprivileged families and shelters.', 'Community Support', 'City Community Hall', 'Every Saturday, 9:00 AM - 1:00 PM', '🍲'),
                    (2, 'Teaching Children', 'Conduct interactive basic English, Mathematics, and art sessions for primary school children.', 'Education', 'CareConnect Learning Center', 'Every Sunday, 10:00 AM - 12:30 PM', '📚'),
                    (3, 'Animal Care', 'Assist animal shelter staff with feeding rescued dogs and cats, light grooming, and shelter maintenance.', 'Animal Welfare', 'SafePaws Rescue Sanctuary', 'Every Saturday, 2:00 PM - 5:00 PM', '🐾'),
                    (4, 'Community Clean-up', 'Join neighborhood clean-up drives, plastic waste segregation, and tree planting along public parks.', 'Environment', 'Riverside Public Park', 'First Sunday of Month, 7:00 AM - 10:00 AM', '🌳')
                    """;
                jdbcTemplate.update(sql);
                System.out.println("[CareConnect] Seeded default activities.");
            }
        } catch (Exception e) {
            System.err.println("[CareConnect] Note: Could not auto-seed activities: " + e.getMessage());
        }
    }
}
