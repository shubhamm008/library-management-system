package model;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;
public class Book
{
    private int id;
    private String title;
    private String author;
    private String genre;
    private int quantity;
    public Book(int id, String title, String author, String genre, int quantity)
    {
        this.id = id;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.quantity = quantity;
    }
    public int getId()
    {
        return id;
    }
    public String getTitle()
    {
        return title;
    }
    public String getAuthor()
    {
        return author;
    }
    public int getQuantity()
    {
        return quantity;
    }
    public void setQuantity(int quantity)
    {
        this.quantity = quantity;
    }
    public static List<String> getAvailableGenres()
    {
        List<String> genres = new ArrayList<>();
        String query = "SELECT DISTINCT genre FROM books";
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/librarydb", "root", "Shubham@2005");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query))
        {
            while (rs.next())
            {
                genres.add(rs.getString("genre"));
            }

        }
        catch (SQLException e)
        {
            System.err.println("Error fetching genres: " + e.getMessage());
        }
        return genres;
    }
    public static List<Book> getBooksByGenre(String genre)
    {
        List<Book> books = new ArrayList<>();
        String query = "SELECT * FROM books WHERE genre = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/librarydb", "root", "Shubham@2005");
             PreparedStatement stmt = conn.prepareStatement(query))
        {
            stmt.setString(1, genre);
            ResultSet rs = stmt.executeQuery();

            while (rs.next())
            {
                books.add(new Book(rs.getInt("id"), rs.getString("title"), rs.getString("author"), rs.getString("genre"), rs.getInt("quantity")));
            }

        }
        catch (SQLException e)
        {
            System.err.println("Error fetching books by genre: " + e.getMessage());
        }
        return books;
    }
    public static Book getBookById(int bookId)
    {
        Book book = null;
        String query = "SELECT * FROM books WHERE id = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/librarydb", "root", "Shubham@2005");
             PreparedStatement stmt = conn.prepareStatement(query))
        {
            stmt.setInt(1, bookId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next())
            {
                book = new Book(rs.getInt("id"), rs.getString("title"), rs.getString("author"), rs.getString("genre"), rs.getInt("quantity"));
            }

        }
        catch (SQLException e)
        {
            System.err.println("Error fetching book by ID: " + e.getMessage());
        }
        return book;
    }
    public static void returnBook(int userId) throws SQLException
    {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter Book ID to return: ");
        int bookId = scanner.nextInt();
        scanner.nextLine();
        Book bookToReturn = getBookById(bookId);
        if (bookToReturn != null)
        {
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/librarydb", "root", "Shubham@2005"))
            {
                String fetchDateQuery = "SELECT return_date FROM issued_books WHERE user_id = ? AND book_id = ?";
                PreparedStatement fetchStmt = conn.prepareStatement(fetchDateQuery);
                fetchStmt.setInt(1, userId);
                fetchStmt.setInt(2, bookId);
                ResultSet rs = fetchStmt.executeQuery();
                if (rs.next())
                {
                    Date returnDate = rs.getDate("return_date");
                    LocalDate dueDate = returnDate.toLocalDate();
                    LocalDate today = LocalDate.now();
                    long differenceInMs = Date.valueOf(today).getTime() - Date.valueOf(dueDate).getTime();
                    long daysLate = differenceInMs / (1000 * 60 * 60 * 24);
                    if (daysLate > 0)
                    {
                        int fine = (int) daysLate * 3;
                        System.out.println("Book returned late by " + daysLate + " days. Fine: ₹" + fine);
                    }
                    else
                    {
                        System.out.println("Book returned on time.");
                    }
                }
            }
        }
    }
    public static List<Book> getBooksByTitle(String title)
    {
        List<Book> books = new ArrayList<>();
        String query = "SELECT * FROM books WHERE title LIKE ?";
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/librarydb", "root", "Shubham@2005");
             PreparedStatement stmt = conn.prepareStatement(query))
        {
            stmt.setString(1, "%" + title + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next())
            {
                books.add(new Book(rs.getInt("id"), rs.getString("title"), rs.getString("author"), rs.getString("genre"), rs.getInt("quantity")));
            }
        }
        catch (SQLException e)
        {
            System.err.println("Error fetching books by title: " + e.getMessage());
        }
        return books;
    }
}
