package controller;

import model.Book;

import java.sql.*;
import java.util.Scanner;

public class AdminController
{
    private static final Scanner scanner = new Scanner(System.in);
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";
    public static void adminMenu()
    {
        System.out.print("Enter admin username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter admin password: ");
        String password = scanner.nextLine().trim();
        if (!username.equals(ADMIN_USERNAME) || !password.equals(ADMIN_PASSWORD))
        {
            System.out.println("Access denied. Invalid credentials.");
            return;
        }
        System.out.println("Welcome, Admin!");
        while (true) {
            System.out.println("\nAdmin Menu:");
            System.out.println("1. Add Book");
            System.out.println("2. Update Book Title");
            System.out.println("3. Update Book Author");
            System.out.println("4. Add Book Quantity");
            System.out.println("5. Add New Student");
            System.out.println("6. Exit Admin Menu");
            System.out.print("Enter choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine();
            switch (choice)
            {
                case 1:
                    addBook();
                    break;
                case 2:
                    updateBookTitle();
                    break;
                case 3:
                    updateBookAuthor();
                    break;
                case 4:
                    addQuantity();
                    break;
                case 5:
                    addStudent();
                    break;
                case 6:
                    System.out.println("Goodbye! Admin");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
    private static void addBook()
    {
        System.out.print("Enter title: ");
        String title = scanner.nextLine();
        System.out.print("Enter author: ");
        String author = scanner.nextLine();
        System.out.print("Enter genre: ");
        String genre = scanner.nextLine();
        System.out.print("Enter quantity: ");
        int quantity = scanner.nextInt();
        scanner.nextLine();
        String getMaxIdQuery = "SELECT MAX(id) FROM books";
        String insertQuery = "INSERT INTO books (id, title, author, genre, quantity) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/librarydb", "root", "Shubham@2005");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(getMaxIdQuery))
        {
            int newId = 1;
            if (rs.next() && rs.getInt(1) != 0)
            {
                newId = rs.getInt(1) + 1;
            }
            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery))
            {
                insertStmt.setInt(1, newId);
                insertStmt.setString(2, title);
                insertStmt.setString(3, author);
                insertStmt.setString(4, genre);
                insertStmt.setInt(5, quantity);
                insertStmt.executeUpdate();
                System.out.println("Book added successfully with ID: " + newId);
            }
        }
        catch (SQLException e)
        {
            System.err.println("Error adding book: " + e.getMessage());
        }
    }



    private static void updateBookTitle()
    {
        System.out.print("Enter Book ID to update title: ");
        int bookId = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter new title: ");
        String newTitle = scanner.nextLine();
        String sql = "UPDATE books SET title = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/librarydb", "root", "Shubham@2005");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newTitle);
            stmt.setInt(2, bookId);
            int rows = stmt.executeUpdate();
            if (rows > 0)
            {
                System.out.println("Book title updated.");
            }
            else
            {
                System.out.println("Book not found.");
            }
        }
        catch (SQLException e)
        {
            System.err.println("Error updating title: " + e.getMessage());
        }
    }

    private static void updateBookAuthor()
    {
        System.out.print("Enter Book ID to update author: ");
        int bookId = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter new author: ");
        String newAuthor = scanner.nextLine();

        String sql = "UPDATE books SET author = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/librarydb", "root", "Shubham@2005");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newAuthor);
            stmt.setInt(2, bookId);
            int rows = stmt.executeUpdate();
            if (rows > 0)
            {
                System.out.println("Book author updated.");
            }
            else
            {
                System.out.println("Book not found.");
            }
        }
        catch (SQLException e)
        {
            System.err.println("Error updating author: " + e.getMessage());
        }
    }

    private static void addQuantity()
    {
        System.out.print("Enter Book ID to add quantity: ");
        int bookId = scanner.nextInt();
        System.out.print("Enter quantity to add: ");
        int quantity = scanner.nextInt();
        scanner.nextLine();

        String sql = "UPDATE books SET quantity = quantity + ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/librarydb", "root", "Shubham@2005");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, quantity);
            stmt.setInt(2, bookId);
            int rows = stmt.executeUpdate();
            if (rows > 0)
            {
                System.out.println("Quantity updated.");
            }
            else
            {
                System.out.println("Book not found.");
            }
        }
        catch (SQLException e)
        {
            System.err.println("Error updating quantity: " + e.getMessage());
        }
    }

    private static void addStudent()
    {
        System.out.print("Enter name: ");
        String name = scanner.nextLine();
        System.out.print("Enter mobile number: ");
        String mobile = scanner.nextLine();
        System.out.print("Enter address: ");
        String address = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        String getMaxIdQuery = "SELECT MAX(id) FROM users";
        String insertQuery = "INSERT INTO users (id, name, phnumber, address, password) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/librarydb", "root", "Shubham@2005");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(getMaxIdQuery))
        {
            int newId = 1;
            if (rs.next())
            {
                newId = rs.getInt(1) + 1;
            }
            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery))
            {
                insertStmt.setInt(1, newId);
                insertStmt.setString(2, name);
                insertStmt.setString(3, mobile);
                insertStmt.setString(4, address);
                insertStmt.setString(5, password);
                insertStmt.executeUpdate();
                System.out.println("Student added with ID: " + newId);
            }
        }
        catch (SQLException e)
        {
            System.err.println("Error adding student: " + e.getMessage());
        }
    }
}
