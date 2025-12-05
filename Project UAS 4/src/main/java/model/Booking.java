// ==================== model/Booking.java ====================
package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Booking {
    private int id;
    private String roomId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String purpose;
    private String borrower;
    private BookingStatus status;

    public Booking(int id, String roomId, LocalDate date, LocalTime startTime, 
                   LocalTime endTime, String purpose, String borrower, BookingStatus status) {
        this.id = id;
        this.roomId = roomId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.purpose = purpose;
        this.borrower = borrower;
        this.status = status;
    }

    // Getters
    public int getId() { return id; }
    public String getRoomId() { return roomId; }
    public LocalDate getDate() { return date; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public String getPurpose() { return purpose; }
    public String getBorrower() { return borrower; }
    public BookingStatus getStatus() { return status; }

    // Setters
    public void setStatus(BookingStatus status) { this.status = status; }

    public boolean overlaps(LocalDate otherDate, LocalTime otherStart, LocalTime otherEnd) {
        if (!this.date.equals(otherDate)) return false;
        return !(otherEnd.isBefore(this.startTime) || otherEnd.equals(this.startTime) || 
                 otherStart.isAfter(this.endTime) || otherStart.equals(this.endTime));
    }
}