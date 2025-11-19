package com.example.conferencebooking.controller;

import com.example.conferencebooking.model.User;
import com.example.conferencebooking.service.BookingService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        if (session.getAttribute("user") == null) {
            return "redirect:/register";
        }

        model.addAttribute("rooms", bookingService.getRooms());
        model.addAttribute("bookings", bookingService.getBookings());

        // If no bookings, pass an empty list instead of null
        List<Integer> bookedRoomIds = bookingService.getBookings().stream()
                .map(b -> b.getRoomId())
                .toList(); // or Collectors.toList() for Java <=15
        model.addAttribute("bookedRoomIds", bookedRoomIds != null ? bookedRoomIds : List.of());

        return "index";
    }


    @GetMapping("/rooms")
    public String showRooms(Model model) {
        model.addAttribute("rooms", bookingService.getRooms());
        model.addAttribute("bookings", bookingService.getBookings());
        return "rooms";
    }
    // Book single or multiple rooms
    @PostMapping("/book")
    public String bookRooms(@RequestParam String start,
                            @RequestParam String end,
                            @RequestParam(required = false) List<Integer> roomIds, // multiple selection
                            HttpSession session,
                            Model model) {
        if (session.getAttribute("user") == null) return "redirect:/login";
        User user = (User) session.getAttribute("user");

        boolean allBooked = true;

        if (roomIds != null) {
            for (int roomId : roomIds) {
                boolean success = bookingService.bookRoom(
                        user.getId(),
                        user.getName(),
                        roomId,
                        LocalDateTime.parse(start),
                        LocalDateTime.parse(end)
                );
                if (!success) allBooked = false;
            }
        } else {
            allBooked = false; // no room selected
        }

        model.addAttribute("rooms", bookingService.getRooms());
        model.addAttribute("bookings", bookingService.getBookings());
        model.addAttribute("message", allBooked ? "Booking successful!" : "Some bookings failed (conflict or full).");
        return "index";
    }

    @PostMapping("/cancel")
    public String cancelBooking(@RequestParam int bookingId,
                                HttpSession session,
                                Model model) {
        if (session.getAttribute("user") == null) return "redirect:/login";
        User user = (User) session.getAttribute("user");

        boolean success = bookingService.cancelBooking(bookingId, user.getId());

        model.addAttribute("rooms", bookingService.getRooms());
        model.addAttribute("bookings", bookingService.getBookings());
        model.addAttribute("message", success ? "Booking cancelled!" : "Cancellation failed.");
        return "index";
    }
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // remove user from session
        return "redirect:/login"; // redirect to login page
    }

}
