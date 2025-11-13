import java.sql.*;
import java.util.*;

public class LibraryDAO {
    
    // Add Book
    public boolean addBook(Book book) {
        String sql = "INSERT INTO Books (title, author, isbn, category, total_copies, available_copies, price, publication_year) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getAuthor());
            pstmt.setString(3, book.getIsbn());
            pstmt.setString(4, book.getCategory());
            pstmt.setInt(5, book.getTotalCopies());
            pstmt.setInt(6, book.getAvailableCopies());
            pstmt.setDouble(7, book.getPrice());
            pstmt.setInt(8, book.getPublicationYear());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error adding book: " + e.getMessage());
            return false;
        }
    }
    
    // View All Books
    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM Books";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Book book = new Book();
                book.setBookId(rs.getInt("book_id"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setIsbn(rs.getString("isbn"));
                book.setCategory(rs.getString("category"));
                book.setTotalCopies(rs.getInt("total_copies"));
                book.setAvailableCopies(rs.getInt("available_copies"));
                book.setPrice(rs.getDouble("price"));
                book.setPublicationYear(rs.getInt("publication_year"));
                books.add(book);
            }
        } catch (SQLException e) {
            System.out.println("Error fetching books: " + e.getMessage());
        }
        return books;
    }
    
    // Search Book by Title
    public List<Book> searchBookByTitle(String title) {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM Books WHERE title LIKE ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + title + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Book book = new Book();
                book.setBookId(rs.getInt("book_id"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setIsbn(rs.getString("isbn"));
                book.setCategory(rs.getString("category"));
                book.setTotalCopies(rs.getInt("total_copies"));
                book.setAvailableCopies(rs.getInt("available_copies"));
                book.setPrice(rs.getDouble("price"));
                book.setPublicationYear(rs.getInt("publication_year"));
                books.add(book);
            }
        } catch (SQLException e) {
            System.out.println("Error searching book: " + e.getMessage());
        }
        return books;
    }
    
    // Issue Book
    public boolean issueBook(int bookId, int memberId) {
        String sql1 = "UPDATE Books SET available_copies = available_copies - 1 WHERE book_id = ? AND available_copies > 0";
        String sql2 = "INSERT INTO Issues (book_id, member_id, due_date) VALUES (?, ?, DATE_ADD(CURDATE(), INTERVAL 14 DAY))";
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            PreparedStatement pstmt1 = conn.prepareStatement(sql1);
            pstmt1.setInt(1, bookId);
            int rows1 = pstmt1.executeUpdate();
            
            if (rows1 > 0) {
                PreparedStatement pstmt2 = conn.prepareStatement(sql2);
                pstmt2.setInt(1, bookId);
                pstmt2.setInt(2, memberId);
                pstmt2.executeUpdate();
                conn.commit();
                return true;
            } else {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Error issuing book: " + e.getMessage());
            return false;
        }
    }
    
    // Add Member
    public boolean addMember(Member member) {
        String sql = "INSERT INTO Members (name, email, phone, address) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, member.getName());
            pstmt.setString(2, member.getEmail());
            pstmt.setString(3, member.getPhone());
            pstmt.setString(4, member.getAddress());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error adding member: " + e.getMessage());
            return false;
        }
    }
    
    // Get All Members
    public List<Member> getAllMembers() {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM Members";
        
        try (Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Member member = new Member();
                member.setMemberId(rs.getInt("member_id"));
                member.setName(rs.getString("name"));
                member.setEmail(rs.getString("email"));
                member.setPhone(rs.getString("phone"));
                member.setAddress(rs.getString("address"));
                member.setStatus(rs.getString("status"));
                members.add(member);
            }
        } catch (SQLException e) {
            System.out.println("Error fetching members: " + e.getMessage());
        }
        return members;
    }
    // ---------- RETURN A BOOK ----------
public boolean returnBook(int issueId) {
    String sql = """
        UPDATE Issues
        SET return_date = CURDATE(),
            status = 'Returned',
            fine_amount = CASE
                WHEN CURDATE() > due_date
                THEN DATEDIFF(CURDATE(), due_date) * 1.00   -- $1 per day
                ELSE 0
            END
        WHERE issue_id = ? AND status = 'Issued'
        """;

    String updateCopies = "UPDATE Books b JOIN Issues i ON b.book_id = i.book_id " +
                          "SET b.available_copies = b.available_copies + 1 " +
                          "WHERE i.issue_id = ?";

    try (Connection conn = DatabaseConnection.getConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement ps1 = conn.prepareStatement(sql);
             PreparedStatement ps2 = conn.prepareStatement(updateCopies)) {

            ps1.setInt(1, issueId);
            int rows1 = ps1.executeUpdate();

            if (rows1 > 0) {
                ps2.setInt(1, issueId);
                ps2.executeUpdate();
                conn.commit();
                return true;
            } else {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    } catch (SQLException e) {
        System.out.println("Return error: " + e.getMessage());
        return false;
    }
}

// ---------- GET ALL ISSUED BOOKS ----------
public List<Issue> getAllIssuedBooks() {
    List<Issue> list = new ArrayList<>();
    String sql = "SELECT * FROM Issues WHERE status = 'Issued' ORDER BY issue_date DESC";

    try (Connection conn = DatabaseConnection.getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {

        while (rs.next()) {
            Issue i = new Issue();
            i.setIssueId(rs.getInt("issue_id"));
            i.setBookId(rs.getInt("book_id"));
            i.setMemberId(rs.getInt("member_id"));
            i.setIssueDate(rs.getDate("issue_date"));
            i.setDueDate(rs.getDate("due_date"));
            i.setReturnDate(rs.getDate("return_date"));
            i.setFineAmount(rs.getDouble("fine_amount"));
            i.setStatus(rs.getString("status"));
            list.add(i);
        }
    } catch (SQLException e) {
        System.out.println("Fetch issued books error: " + e.getMessage());
    }
    return list;
}
}