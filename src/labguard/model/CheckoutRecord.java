package labguard.model;

import java.time.LocalDate;


public class CheckoutRecord {

    private int recordId;
    private String equipmentId;
    private String studentId;
    private LocalDate checkoutDate;
    private LocalDate dueDate;
    private LocalDate returnDate;     
    private String returnCondition;   

    public CheckoutRecord(int recordId, String equipmentId, String studentId,
                          LocalDate checkoutDate, LocalDate dueDate) {
        this.recordId = recordId;
        this.equipmentId = equipmentId;
        this.studentId = studentId;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
        this.returnDate = null;
        this.returnCondition = null;
    }

    public CheckoutRecord(int recordId, String equipmentId, String studentId,
                          LocalDate checkoutDate, LocalDate dueDate,
                          LocalDate returnDate, String returnCondition) {
        this.recordId = recordId;
        this.equipmentId = equipmentId;
        this.studentId = studentId;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.returnCondition = returnCondition;
    }

    public int getRecordId()           { return recordId; }
    public String getEquipmentId()     { return equipmentId; }
    public String getStudentId()       { return studentId; }
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public LocalDate getDueDate()      { return dueDate; }
    public LocalDate getReturnDate()   { return returnDate; }
    public String getReturnCondition() { return returnCondition; }

    public void setReturnDate(LocalDate returnDate)       { this.returnDate = returnDate; }
    public void setReturnCondition(String returnCondition) { this.returnCondition = returnCondition; }

    public boolean isOverdue() {
        return returnDate == null && LocalDate.now().isAfter(dueDate);
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    @Override
    public String toString() {
        String status;
        if (returnDate != null) {
            status = "Returned (" + returnCondition + ")";
        } else if (isOverdue()) {
            status = "** OVERDUE **";
        } else {
            status = "Checked Out";
        }
        return String.format("| #%-4d | %-8s | %-10s | %s to %s | %s |",
                recordId, equipmentId, studentId, checkoutDate, dueDate, status);
    }
}
