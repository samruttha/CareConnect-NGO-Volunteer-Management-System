-- ========================================================
-- CareConnect – NGO Volunteer Management System
-- Complete MySQL Database Setup & Seed Script
-- Database: ngo_db
-- ========================================================

CREATE DATABASE IF NOT EXISTS `ngo_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ngo_db`;

-- --------------------------------------------------------
-- 1. Users Table (Community Volunteers - Phase 1 & 4)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `users` (
  `user_id` INT NOT NULL AUTO_INCREMENT,
  `full_name` VARCHAR(100) NOT NULL,
  `username` VARCHAR(50) NOT NULL,
  `email` VARCHAR(100) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_users_username` (`username`),
  UNIQUE KEY `uk_users_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 2. Admins Table (NGO Coordinators & Administrators)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `admins` (
  `admin_id` INT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL,
  `email` VARCHAR(100) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `full_name` VARCHAR(100) NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`admin_id`),
  UNIQUE KEY `uk_admins_username` (`username`),
  UNIQUE KEY `uk_admins_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 3. Activities Table (Predefined Volunteer Causes)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `activities` (
  `activity_id` INT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(100) NOT NULL,
  `description` TEXT NOT NULL,
  `category` VARCHAR(50) NOT NULL,
  `location` VARCHAR(100) NOT NULL,
  `schedule_date` VARCHAR(100) NOT NULL,
  `icon` VARCHAR(20) NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 4. Activity Registrations Table (Volunteer Enrollments)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `activity_registrations` (
  `registration_id` INT NOT NULL AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `activity_id` INT NOT NULL,
  `registered_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`registration_id`),
  UNIQUE KEY `uk_user_activity` (`user_id`, `activity_id`),
  CONSTRAINT `fk_reg_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_reg_activity` FOREIGN KEY (`activity_id`) REFERENCES `activities` (`activity_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 5. Safe Seed: Four Predefined Volunteer Activities
-- --------------------------------------------------------
INSERT INTO `activities` (`activity_id`, `title`, `description`, `category`, `location`, `schedule_date`, `icon`)
SELECT 1, 'Food Distribution', 'Help pack and distribute nutritious meals and essential grocery kits to underprivileged families, homeless shelters, and vulnerable elders.', 'Community Support', 'City Community Center, Sector 4', 'Every Saturday, 9:00 AM - 1:00 PM', '🍲'
WHERE NOT EXISTS (SELECT 1 FROM `activities` WHERE `activity_id` = 1);

INSERT INTO `activities` (`activity_id`, `title`, `description`, `category`, `location`, `schedule_date`, `icon`)
SELECT 2, 'Teaching Children', 'Support educational activities, basic literacy, English reading practice, fundamental math, and creative workshops for primary school students.', 'Education', 'CareConnect Learning Hub, Ward 12', 'Every Sunday, 10:00 AM - 12:30 PM', '📚'
WHERE NOT EXISTS (SELECT 1 FROM `activities` WHERE `activity_id` = 2);

INSERT INTO `activities` (`activity_id`, `title`, `description`, `category`, `location`, `schedule_date`, `icon`)
SELECT 3, 'Animal Care', 'Assist rescue sanctuary staff with feeding rescued dogs and cats, light grooming, socialization, and animal shelter maintenance.', 'Animal Welfare', 'SafePaws Rescue Sanctuary', 'Every Saturday, 2:00 PM - 5:00 PM', '🐾'
WHERE NOT EXISTS (SELECT 1 FROM `activities` WHERE `activity_id` = 3);

INSERT INTO `activities` (`activity_id`, `title`, `description`, `category`, `location`, `schedule_date`, `icon`)
SELECT 4, 'Community Clean-up', 'Participate in neighborhood clean-up drives, plastic waste segregation, recycling awareness, and tree plantation along public parks.', 'Environment', 'Riverside Green Park & Lake Area', 'First Sunday of Month, 7:00 AM - 10:00 AM', '🌳'
WHERE NOT EXISTS (SELECT 1 FROM `activities` WHERE `activity_id` = 4);

-- --------------------------------------------------------
-- 6. Safe Seed: Default Administrator (Password: Admin@123CareConnect)
-- --------------------------------------------------------
INSERT INTO `admins` (`admin_id`, `username`, `email`, `password`, `full_name`)
SELECT 1, 'admin', 'admin@careconnect.org', '$2a$10$B.qWkZtwG2X0O6fW4a7nUeZpD8eJ9fW1rT2yU3iO4pA5sD6fG7h8j', 'CareConnect Administrator'
WHERE NOT EXISTS (SELECT 1 FROM `admins` WHERE `admin_id` = 1 OR `username` = 'admin');

-- --------------------------------------------------------
-- 7. Safe Seed: Sample Volunteer (Password: Volunteer@123)
-- --------------------------------------------------------
INSERT INTO `users` (`user_id`, `full_name`, `username`, `email`, `password`)
SELECT 1, 'Aman Verma', 'aman_v', 'aman@careconnect.org', '$2a$10$wKzNnlyZpS3aQ7jK8b3u3Oe1NlJpQ0Kj81D4aG08D9N27l454K.l6'
WHERE NOT EXISTS (SELECT 1 FROM `users` WHERE `user_id` = 1 OR `username` = 'aman_v');
