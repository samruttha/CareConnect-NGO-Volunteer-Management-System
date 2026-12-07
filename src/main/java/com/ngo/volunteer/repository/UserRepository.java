package com.ngo.volunteer.repository;

import com.ngo.volunteer.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<User> userRowMapper = new RowMapper<>() {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            User user = new User();
            user.setUserId(rs.getInt("user_id"));
            user.setName(rs.getString("full_name"));
            user.setUsername(rs.getString("username"));
            user.setEmail(rs.getString("email"));
            user.setPassword(rs.getString("password"));
            return user;
        }
    };

    private final RowMapper<User> safeUserRowMapper = new RowMapper<>() {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            User user = new User();
            user.setUserId(rs.getInt("user_id"));
            user.setName(rs.getString("full_name"));
            user.setUsername(rs.getString("username"));
            user.setEmail(rs.getString("email"));
            user.setPassword(null); // Never expose password in bulk/listing views
            return user;
        }
    };

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Save a new user into MySQL
    public void saveUser(User user) {
        String sql = """
            INSERT INTO users (full_name, username, email, password)
            VALUES (?, ?, ?, ?)
            """;

        jdbcTemplate.update(
            sql,
            user.getName(),
            user.getUsername(),
            user.getEmail(),
            user.getPassword()
        );
    }

    // Find a user using email (includes password for authentication)
    public User findByEmail(String email) {
        String sql = """
            SELECT user_id, full_name, username, email, password
            FROM users
            WHERE email = ?
            """;

        List<User> list = jdbcTemplate.query(sql, userRowMapper, email);
        return list.isEmpty() ? null : list.get(0);
    }

    // Find a user using username (includes password for authentication)
    public User findByUsername(String username) {
        String sql = """
            SELECT user_id, full_name, username, email, password
            FROM users
            WHERE username = ?
            """;

        List<User> list = jdbcTemplate.query(sql, userRowMapper, username);
        return list.isEmpty() ? null : list.get(0);
    }

    // Find user by ID (safe view without password)
    public User findById(int userId) {
        String sql = """
            SELECT user_id, full_name, username, email, password
            FROM users
            WHERE user_id = ?
            """;

        List<User> list = jdbcTemplate.query(sql, userRowMapper, userId);
        return list.isEmpty() ? null : list.get(0);
    }

    // Check whether a username already exists
    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username);
        return count != null && count > 0;
    }

    // Check whether an email already exists
    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }

    // Check whether username is taken by another user
    public boolean existsByUsernameExcluding(String username, int userId) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ? AND user_id <> ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username, userId);
        return count != null && count > 0;
    }

    // Check whether email is taken by another user
    public boolean existsByEmailExcluding(String email, int userId) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ? AND user_id <> ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email, userId);
        return count != null && count > 0;
    }

    // Find all users (safe view, sorted by ID descending)
    public List<User> findAll() {
        String sql = """
            SELECT user_id, full_name, username, email, '' AS password
            FROM users
            ORDER BY user_id DESC
            """;
        return jdbcTemplate.query(sql, safeUserRowMapper);
    }

    // Search users by name, username, or email
    public List<User> search(String query) {
        String wildcard = "%" + (query == null ? "" : query.trim()) + "%";
        String sql = """
            SELECT user_id, full_name, username, email, '' AS password
            FROM users
            WHERE full_name LIKE ? OR username LIKE ? OR email LIKE ?
            ORDER BY user_id DESC
            """;
        return jdbcTemplate.query(sql, safeUserRowMapper, wildcard, wildcard, wildcard);
    }

    // Update user's profile details
    public int updateUser(User user) {
        String sql = """
            UPDATE users
            SET full_name = ?, username = ?, email = ?
            WHERE user_id = ?
            """;
        return jdbcTemplate.update(
            sql,
            user.getName(),
            user.getUsername(),
            user.getEmail(),
            user.getUserId()
        );
    }

    // Update user's password (used for legacy migration and password resets)
    public int updatePassword(int userId, String newHashedPassword) {
        String sql = "UPDATE users SET password = ? WHERE user_id = ?";
        return jdbcTemplate.update(sql, newHashedPassword, userId);
    }

    // Delete user by ID
    public int deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE user_id = ?";
        return jdbcTemplate.update(sql, userId);
    }

    // Total count of volunteers
    public int countUsers() {
        String sql = "SELECT COUNT(*) FROM users";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }
}
