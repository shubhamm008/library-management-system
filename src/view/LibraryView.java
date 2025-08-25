package view;
import model.Book;
import java.util.List;
public class LibraryView
{
    public void showAvailableGenres(List<String> genres)
    {
        if (genres.isEmpty())
        {
            System.out.println("No genres available.");
        }
        else
        {
            System.out.println("Available genres:");
            for (int i = 0; i < genres.size(); i++)
            {
                System.out.println((i + 1) + ". " + genres.get(i));
            }
        }
    }
    public void showAvailableBooks(List<Book> books)
    {
        if (books.isEmpty())
        {
            System.out.println("No books available.");
        }
        else
        {
            System.out.println("Available books:");
            for (Book book : books)
            {
                System.out.println("ID: " + book.getId() + " | Title: " + book.getTitle() + " | Author: " + book.getAuthor());
            }
        }
    }
}
