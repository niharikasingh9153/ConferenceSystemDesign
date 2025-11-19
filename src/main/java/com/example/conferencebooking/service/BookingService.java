package com.example.conferencebooking.service;


import com.example.conferencebooking.model.Booking;
import com.example.conferencebooking.model.Room;
import lombok.Getter;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class BookingService {
    @Getter
    private final List<Room> rooms = new ArrayList<>();
    @Getter
    private final List<Booking> bookings = new ArrayList<>();
    private int bookingCounter = 1;

    public BookingService() {
        // sample rooms
        rooms.add(new Room(1, "Room Algorithm", 100));
        rooms.add(new Room(2, "Room Binary", 200));
        rooms.add(new Room(3, "Room Compiler", 150));
        rooms.add(new Room(4, "Room Database", 120));
        rooms.add(new Room(5, "Room Encryption", 180));
        rooms.add(new Room(6, "Room Firewall", 130));
        rooms.add(new Room(7, "Room Gateway", 160));
        rooms.add(new Room(8, "Room Hash", 140));
    }

    // Book a room
    public boolean bookRoom(int userId, String userName, int roomId, LocalDateTime start, LocalDateTime end) {
        Room room = rooms.stream().filter(r -> r.getId() == roomId).findFirst().orElse(null);
        if (room == null) return false;

        // Check if room is already booked for the selected time
        for (Booking b : bookings) {
            if (b.getRoomId() == roomId &&
                    start.isBefore(b.getEndTime()) && end.isAfter(b.getStartTime())) {
                return false; // room already booked
            }
        }

        // Add booking
        bookings.add(new Booking(bookingCounter++, roomId, userId, userName, start, end, room.getName()));
        return true;
    }



    // Cancel booking
    public boolean cancelBooking(int bookingId, int userId) {
        for (Booking b : bookings) {
            if (b.getId() == bookingId && b.getUserId() == userId) {
                // increment room capacity
                Room room = rooms.stream().filter(r -> r.getId() == b.getRoomId()).findFirst().orElse(null);
                if (room != null) room.setCapacity(room.getCapacity() + 1);

                bookings.remove(b);
                return true;
            }
        }
        return false;
}
}
