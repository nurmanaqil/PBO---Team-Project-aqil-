// ==================== controller/BookingController.java ====================
package controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Booking;
import model.BookingStatus;
import model.RoomStatus;

public class BookingController {
    
    public static boolean isRoomAvailable(String roomId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        List<Booking> bookings = DatabaseManager.getBookingsByDateAndTime(date, startTime, endTime);
        
        for (Booking booking : bookings) {
            if (booking.getRoomId().equals(roomId) && 
                (booking.getStatus() == BookingStatus.APPROVED || booking.getStatus() == BookingStatus.PENDING)) {
                return false;
            }
        }
        return true;
    }

    public static RoomStatus getRoomStatus(String roomId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        List<Booking> bookings = DatabaseManager.getBookingsByDateAndTime(date, startTime, endTime);
        
        boolean hasPending = false;
        boolean hasApproved = false;
        
        for (Booking booking : bookings) {
            if (booking.getRoomId().equals(roomId)) {
                if (booking.getStatus() == BookingStatus.APPROVED) {
                    hasApproved = true;
                } else if (booking.getStatus() == BookingStatus.PENDING) {
                    hasPending = true;
                }
            }
        }
        
        if (hasApproved) return RoomStatus.APPROVED;
        if (hasPending) return RoomStatus.PENDING;
        return RoomStatus.AVAILABLE;
    }

    public static Map<String, RoomStatus> getAllRoomStatuses(LocalDate date, LocalTime startTime, LocalTime endTime) {
        Map<String, RoomStatus> statuses = new HashMap<>();
        String[] roomIds = {"R_B4_11", "R_B4_10", "R_B4_08", "R_B4_04", "R_B4_06", 
                           "R_B4_12", "R_B4_05", "LAB_TIK_1", "LAB_TIK_2", "LAB_TIK_3", "LAB_TIK_4"};
        
        for (String roomId : roomIds) {
            statuses.put(roomId, getRoomStatus(roomId, date, startTime, endTime));
        }
        
        return statuses;
    }

    public static boolean validateBooking(LocalDate date, LocalTime startTime, LocalTime endTime, 
                                          String purpose, String borrower) {
        if (date == null || startTime == null || endTime == null) {
            return false;
        }
        
        if (date.isBefore(LocalDate.now())) {
            return false;
        }
        
        if (!endTime.isAfter(startTime)) {
            return false;
        }
        
        if (purpose == null || purpose.trim().isEmpty()) {
            return false;
        }
        
        if (borrower == null || borrower.trim().isEmpty()) {
            return false;
        }
        
        return true;
    }

    public static int submitBooking(String roomId, LocalDate date, LocalTime startTime, 
                                   LocalTime endTime, String purpose, String borrower) {
        if (!validateBooking(date, startTime, endTime, purpose, borrower)) {
            return -1;
        }
        
        // Check availability before creating booking
        if (!isRoomAvailable(roomId, date, startTime, endTime)) {
            return -2; // Return -2 for "not available" vs -1 for validation error
        }
        
        return DatabaseManager.createBooking(roomId, date, startTime, endTime, purpose, borrower);
    }
    
    public static int submitBookingAsAdmin(String roomId, LocalDate date, LocalTime startTime, 
                                          LocalTime endTime, String purpose, String borrower) {
        if (!validateBooking(date, startTime, endTime, purpose, borrower)) {
            return -1;
        }
        
        // Admin can override availability - directly create as APPROVED
        return DatabaseManager.createBookingAsApproved(roomId, date, startTime, endTime, purpose, borrower);
    }
}