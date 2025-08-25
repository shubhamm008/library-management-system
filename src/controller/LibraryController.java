package controller;
import model.Book;
import view.LibraryView;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
public class LibraryController
{
    private static final Scanner scanner = new Scanner(System.in);
    private static LibraryView libraryView = new LibraryView();
    private static int currentUserId = -1;

    public static int getUserId()
    {
        return currentUserId;
    }
    public static String getUserNameOrRegister(int userId)
    {
        if (userId != 0)
        {
            System.out.print("Enter your password: ");
            String password = scanner.nextLine().trim();
            String query = "SELECT name FROM users WHERE id = ? AND password = ?";
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/librarydb", "root", "Shubham@2005");
                 PreparedStatement stmt = conn.prepareStatement(query))
            {
                stmt.setInt(1, userId);
                stmt.setString(2, password);
                ResultSet rs = stmt.executeQuery();
                if (rs.next())
                {
                    currentUserId = userId;
                    return rs.getString("name");
                }
                else
                {
                    System.out.println("Invalid user ID or password.");
                    return null;
                }

            }
            catch (SQLException e)
            {
                System.err.println("Database error: " + e.getMessage());
                return null;
            }
        }
        else
        {
            System.out.println("Registering new user...");
            System.out.print("Enter your name: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty())
            {
                System.out.println("Name cannot be empty.");
                return null;
            }
            System.out.print("Enter your mobile number: ");
            String mobileNumber = scanner.nextLine().trim();

            System.out.print("Enter your address: ");
            String address = scanner.nextLine().trim();

            System.out.print("Enter your password: ");
            String password = scanner.nextLine().trim();

            String getMaxIdQuery = "SELECT MAX(id) FROM users";
            String insertQuery = "INSERT INTO users (id, name, phnumber , address ,password ) VALUES (?, ?, ?, ?, ?)";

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
                    insertStmt.setString(3, mobileNumber);
                    insertStmt.setString(4, address);
                    insertStmt.setString(5, password);
                    insertStmt.executeUpdate();
                    currentUserId = newId;
                    System.out.println("Registration successful. Your user ID is: " + newId);
                    return name;
                }
            }
            catch (SQLException e)
            {
                System.err.println("Database error during registration: " + e.getMessage());
                return null;
            }
        }
    }
    public static void issueBook(int userId)
    {
        List<String> genres = Book.getAvailableGenres();
        libraryView.showAvailableGenres(genres);
        System.out.print("Select a genre by number: ");
        int genreChoice = scanner.nextInt();
        scanner.nextLine();
        if (genreChoice < 1 || genreChoice > genres.size())
        {
            System.out.println("Invalid genre selection.");
            return;
        }
        String selectedGenre = genres.get(genreChoice - 1);
        List<Book> availableBooks = Book.getBooksByGenre(selectedGenre);
        libraryView.showAvailableBooks(availableBooks);
        System.out.print("Enter Book ID to issue: ");
        int bookId = scanner.nextInt();
        scanner.nextLine();
        Book bookToIssue = Book.getBookById(bookId);
        if (bookToIssue != null && bookToIssue.getQuantity() > 0)
        {
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/librarydb", "root", "Shubham@2005")) {
                PreparedStatement updateBook = conn.prepareStatement("UPDATE books SET quantity = quantity - 1 WHERE id = ?");
                updateBook.setInt(1, bookId);
                updateBook.executeUpdate();
                PreparedStatement insertIssue = conn.prepareStatement("INSERT INTO issued_books (user_id, book_id, issue_date, return_date) VALUES (?, ?, ?, ?)");
                insertIssue.setInt(1, userId);
                insertIssue.setInt(2, bookId);
                LocalDate today = LocalDate.now();
                insertIssue.setDate(3, java.sql.Date.valueOf(today));
                insertIssue.setDate(4, java.sql.Date.valueOf(today.plusDays(14)));
                insertIssue.executeUpdate();
                bookToIssue.setQuantity(bookToIssue.getQuantity() - 1);
                System.out.println("Book issued. Return by: " + today.plusDays(14));
            }
            catch (SQLException e)
            {
                System.err.println("Error issuing book: " + e.getMessage());
            }
        }
        else
        {
            System.out.println("Book not available.");
        }
    }
    public static void returnBook(int userId) throws SQLException {
        Book.returnBook(userId);
    }
    public static void searchBookByTitle(Scanner scanner)
    {
        System.out.print("Enter book title to search: ");
        String title = scanner.nextLine().trim();
        if (title.isEmpty())
        {
            System.out.println("Title cannot be empty.");
            return;
        }
        List<Book> booksFound = Book.getBooksByTitle(title);
        if (booksFound.isEmpty())
        {
            System.out.println("No books found with the title: " + title);
        }
        else
        {
            System.out.println("Books found:");
            for (Book book : booksFound)
            {
                System.out.println("ID: " + book.getId() + ", Title: " + book.getTitle() + ", Author: " + book.getAuthor());
            }
        }
    }
}
