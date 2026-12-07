
package app;

import java.util.Scanner;
import com.ngo.volunteer.model.User;
import com.ngo.volunteer.exception.InvalidInputException;

public class Main {

    // Phase 1: Basic string validation
    public static void validateUser(String name, String username,
                                    String email, String password)
            throws InvalidInputException {

        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Name cannot be empty.");
        }

        if (username == null || username.trim().isEmpty()) {
            throw new InvalidInputException("Username cannot be empty.");
        }

        if (email == null ||
            !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new InvalidInputException("Please enter a valid email.");
        }

        if (password == null || password.length() < 8) {
            throw new InvalidInputException(
                "Password must contain at least 8 characters."
            );
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("==================================");
        System.out.println(" NGO Volunteer Management System");
        System.out.println(" Java Demonstration - Phase 1 & 2");
        System.out.println("==================================");

        try {
            System.out.print("Enter full name: ");
            String name = sc.nextLine();

            System.out.print("Enter username: ");
            String username = sc.nextLine();

            System.out.print("Enter email: ");
            String email = sc.nextLine();

            System.out.print("Enter password: ");
            String password = sc.nextLine();

            validateUser(name, username, email, password);

            User user = new User(
                name.trim(),
                username.trim(),
                email.trim(),
                password
            );

            System.out.println("\nValidation successful!");
            user.displayUser();

        } catch (InvalidInputException e) {
            System.out.println("\nInput Error: " + e.getMessage());

        } finally {
            sc.close();
        }
    }
}
