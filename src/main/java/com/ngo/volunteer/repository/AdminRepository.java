package com.ngo.volunteer.repository;

import com.ngo.volunteer.model.Admin;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class AdminRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Admin> adminRowMapper = new RowMapper<>() {
        @Override
        public Admin mapRow(ResultSet rs, int rowNum) throws SQLException {
            Admin admin = new Admin();
            admin.setAdminId(rs.getInt("admin_id"));
            admin.setUsername(rs.getString("username"));
            admin.setEmail(rs.getString("email"));
            admin.setPassword(rs.getString("password"));
            admin.setFullName(rs.getString("full_name"));
            admin.setCreatedAt(rs.getTimestamp("created_at"));
            return admin;
        }
    };

    public AdminRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Admin findByUsernameOrEmail(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return null;
        }
        String sql = """
            SELECT admin_id, username, email, password, full_name, created_at
            FROM admins
            WHERE username = ? OR email = ?
            """;
        List<Admin> list = jdbcTemplate.query(sql, adminRowMapper, identifier.trim(), identifier.trim());
        return list.isEmpty() ? null : list.get(0);
    }

    public Admin findById(int adminId) {
        String sql = """
            SELECT admin_id, username, email, password, full_name, created_at
            FROM admins
            WHERE admin_id = ?
            """;
        List<Admin> list = jdbcTemplate.query(sql, adminRowMapper, adminId);
        return list.isEmpty() ? null : list.get(0);
    }

    public void saveAdmin(Admin admin) {
        String sql = """
            INSERT INTO admins (username, email, password, full_name)
            VALUES (?, ?, ?, ?)
            """;
        jdbcTemplate.update(
            sql,
            admin.getUsername(),
            admin.getEmail(),
            admin.getPassword(),
            admin.getFullName()
        );
    }

    public int countAdmins() {
        String sql = "SELECT COUNT(*) FROM admins";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    public void initDefaultAdmin(BCryptPasswordEncoder passwordEncoder) {
        try {
            if (countAdmins() == 0) {
                String defaultUsername = "admin";
                String defaultEmail = "admin@careconnect.org";
                String defaultFullName = "CareConnect Administrator";
                String rawPassword = "Admin@123CareConnect";
                String hashedPassword = passwordEncoder.encode(rawPassword);

                saveAdmin(new Admin(defaultUsername, defaultEmail, hashedPassword, defaultFullName));
                System.out.println("[CareConnect] Initialized default administrator: " + defaultUsername);
            }
        } catch (Exception e) {
            System.err.println("[CareConnect] Note: Could not auto-initialize default admin: " + e.getMessage());
        }
    }
}
