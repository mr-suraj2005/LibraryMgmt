import java.util.*;

public class LibraryManager {
    private LibraryDAO dao = new LibraryDAO();
    private Scanner scanner = new Scanner(System.in);
    
    public void showMenu() {
        while (true) {
            System.out.println("\n=== LIBRARY MANAGEMENT SYSTEM ===");
            System.out.println("1. Add Book");
            System.out.println("2. View All Books");
            System.out.println("3. Search Book by Title");
            System.out.println("4. Add Member");
            System.out.println("5. View All Members");
            System.out.println("6. Issue Book");
            System.out.println("7. Exit");
            System.out.print("Choose option: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline
            
            switch (choice) {
                case 1: addBook(); break;
                case 2: viewAllBooks(); break;
                case 3: searchBook(); break;
                case 4: addMember(); break;
                case 5: viewAllMembers(); break;
                case 6: issueBook(); break;
                case 7: System.out.println("Thank you for using Library Management System!"); return;
                // Add to menu (e.g., option 8)
                case 8:
                System.out.print("Enter Issue ID to return: ");
    int issueId = scanner.nextInt();
    if (dao.returnBook(issueId)) {
        System.out.println("Book returned successfully!");
    } else {
        System.out.println("Return failed – check Issue ID or status.");
    }
    break;
                default: System.out.println("Invalid option!");
            }
        }
    }
    
    private void addBook() {
        System.out.print("Enter book title: ");
        String title = scanner.nextLine();
        System.out.print("Enter author: ");
        String author = scanner.nextLine();
        System.out.print("Enter ISBN: ");
        String isbn = scanner.nextLine();
        System.out.print("Enter category: ");
        String category = scanner.nextLine();
        System.out.print("Enter total copies: ");
        int totalCopies = scanner.nextInt();
        System.out.print("Enter price: ");
        double price = scanner.nextDouble();
        scanner.nextLine();
        System.out.print("Enter publication year: ");
        int year = scanner.nextInt();
        
        Book book = new Book(title, author, isbn, category, totalCopies, price, year);
        if (dao.addBook(book)) {
            System.out.println("✅ Book added successfully!");
        } else {
            System.out.println("❌ Error adding book!");
        }
    }
    
    private void viewAllBooks() {
        List<Book> books = dao.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("No books available!");
            return;
        }
        
        System.out.println("\n📚 ALL BOOKS");
        System.out.printf("%-5s %-30s %-20s %-10s %-10s %-10s%n", 
                        "ID", "Title", "Author", "ISBN", "Available", "Price");
        System.out.println("-----------------------------------------------------------------------");
        
        for (Book book : books) {
            System.out.printf("%-5d %-30s %-20s %-10s %-10d $%.2f%n",
                            book.getBookId(), book.getTitle(), book.getAuthor(),
                            book.getIsbn(), book.getAvailableCopies(), book.getPrice());
        }
    }
    
    private void searchBook() {
        System.out.print("Enter book title to search: ");
        String title = scanner.nextLine();
        List<Book> books = dao.searchBookByTitle(title);
        
        if (books.isEmpty()) {
            System.out.println("No books found!");
            return;
        }
        
        System.out.println("\n🔍 SEARCH RESULTS");
        System.out.printf("%-5s %-30s %-20s %-10s %-10s%n", 
                        "ID", "Title", "Author", "ISBN", "Available");
        System.out.println("-------------------------------------------------------");
        
        for (Book book : books) {
            System.out.printf("%-5d %-30s %-20s %-10s %-10d%n",
                            book.getBookId(), book.getTitle(), book.getAuthor(),
                            book.getIsbn(), book.getAvailableCopies());
        }
    }
    
    private void addMember() {
        System.out.print("Enter member name: ");
        String name = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter phone: ");
        String phone = scanner.nextLine();
        System.out.print("Enter address: ");
        String address = scanner.nextLine();
        
        Member member = new Member(name, email, phone, address);
        if (dao.addMember(member)) {
            System.out.println("✅ Member added successfully!");
        } else {
            System.out.println("❌ Error adding member!");
        }
    }
    
    private void viewAllMembers() {
        List<Member> members = dao.getAllMembers();
        if (members.isEmpty()) {
            System.out.println("No members available!");
            return;
        }
        
        System.out.println("\n👥 ALL MEMBERS");
        System.out.printf("%-5s %-20s %-25s %-15s %-10s%n", 
                        "ID", "Name", "Email", "Phone", "Status");
        System.out.println("----------------------------------------------------------------");
        
        for (Member member : members) {
            System.out.printf("%-5d %-20s %-25s %-15s %-10s%n",
                            member.getMemberId(), member.getName(),
                            member.getEmail(), member.getPhone(), member.getStatus());
        }
    }
    
    private void issueBook() {
        System.out.print("Enter Book ID: ");
        int bookId = scanner.nextInt();
        System.out.print("Enter Member ID: ");
        int memberId = scanner.nextInt();
        
        if (dao.issueBook(bookId, memberId)) {
            System.out.println("✅ Book issued successfully! Due date: 14 days from today");
        } else {
            System.out.println("❌ Error issuing book! Book may not be available.");
        }
    }
}