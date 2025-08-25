import controller.AdminController;
import controller.LibraryController;
import java.sql.SQLException;
import java.util.Scanner;
public class Main
{
    public static void main(String[] args) throws SQLException
    {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter your user ID (or 0 if new user): ");
        int userId = scanner.nextInt();
        if(userId==-1)
        {
            AdminController.adminMenu();
        }
        else
        {
            String name=LibraryController.getUserNameOrRegister(userId);
            if (name == null)
            {
                System.out.println("Exiting...");
                return;
            }
            userId = LibraryController.getUserId();
            System.out.println("Welcome, " + name + "!");
            while (true)
            {
                System.out.println("\nMenu:");
                System.out.println("1. Issue a Book");
                System.out.println("2. Return a Book");
                System.out.println("3. Search for a Book by Title");
                System.out.println("4. Exit");
                System.out.print("Enter your choice: ");
                int choice = scanner.nextInt();
                scanner.nextLine();
                switch (choice)
                {
                    case 1:
                        LibraryController.issueBook(userId);
                        break;
                    case 2:
                        LibraryController.returnBook(userId);
                        break;
                    case 3:
                        LibraryController.searchBookByTitle(scanner);
                        break;
                    case 4:
                        System.out.println("Goodbye, " + name + "!");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            }
        }
    }
}
