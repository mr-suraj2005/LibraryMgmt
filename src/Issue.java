public class Issue {

    private int issueId;
    private int bookId;
    private int memberId;
    private java.sql.Date issueDate;      // java.sql.Date, not java.util.Date
    private java.sql.Date dueDate;
    private java.sql.Date returnDate;
    private double fineAmount;
    private String status;                // Issued / Returned / Overdue

    // -----------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------
    public Issue() {}

    public Issue(int bookId, int memberId) {
        this.bookId   = bookId;
        this.memberId = memberId;
        // issueDate and dueDate will be set by DB (DEFAULT + trigger)
    }

    // -----------------------------------------------------------------
    // Getters & Setters
    // -----------------------------------------------------------------
    public int getIssueId() {
        return issueId;
    }

    public void setIssueId(int issueId) {
        this.issueId = issueId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public java.sql.Date getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(java.sql.Date issueDate) {
        this.issueDate = issueDate;
    }

    public java.sql.Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(java.sql.Date dueDate) {
        this.dueDate = dueDate;
    }

    public java.sql.Date getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(java.sql.Date returnDate) {
        this.returnDate = returnDate;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public void setFineAmount(double fineAmount) {
        this.fineAmount = fineAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // -----------------------------------------------------------------
    // toString() – handy for debugging / console output
    // -----------------------------------------------------------------
    @Override
    public String toString() {
        return String.format(
            "Issue{id=%d, bookId=%d, memberId=%d, issue=%s, due=%s, returned=%s, fine=%.2f, status='%s'}",
            issueId, bookId, memberId,
            issueDate, dueDate, returnDate,
            fineAmount, status
        );
    }
}