package com.example;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class BookingSystem {

    private final TimeProvider timeProvider;
    private final RoomRepository roomRepo;
    private final NotificationService notifier;

    public BookingSystem(TimeProvider timeProvider, RoomRepository roomRepo, NotificationService notifier) {
        this.timeProvider = timeProvider;
        this.roomRepo = roomRepo;
        this.notifier = notifier;
    }

    public boolean bookRoom(String roomId, LocalDateTime startTime, LocalDateTime endTime) throws NotificationException {
        validateBookingArguments(roomId, startTime, endTime);

        LocalDateTime now = timeProvider.getCurrentTime();
        if (startTime.isBefore(now)) {
            throw new IllegalArgumentException("Starttid kan inte vara i det förflutna");
        }
        if (endTime.isBefore(startTime)) {
            throw new IllegalArgumentException("Sluttid måste vara efter starttid");
        }

        Optional<Room> roomOpt = roomRepo.findById(roomId);
        Room room = roomOpt.orElse(null);
        if (room == null) return false;

        if (!room.isAvailable(startTime, endTime)) return false;

        Booking booking = new Booking(roomId, roomId, startTime, endTime);
        room.addBooking(booking);
        roomRepo.save(room);
        notifier.sendBookingConfirmation(booking);

        return true;
    }

    public boolean cancelBooking(String bookingId) throws NotificationException {
        if (bookingId == null) {
            throw new IllegalArgumentException("Boknings-ID får inte vara null");
        }

        List<Room> rooms = roomRepo.findAll();
        for (Room room : rooms) {
            if (!room.hasBooking(bookingId)) continue;

            Booking booking = room.getBooking(bookingId);
            LocalDateTime now = timeProvider.getCurrentTime();
            if (booking.getStartTime().isBefore(now)) {
                throw new IllegalStateException("Kan inte avboka påbörjad eller avslutad bokning");
            }

            room.removeBooking(bookingId);
            roomRepo.save(room);
            notifier.sendCancellationConfirmation(booking);
            return true;
        }

        return false;
    }

    private void validateBookingArguments(String roomId, LocalDateTime startTime, LocalDateTime endTime) {
        if (roomId == null || startTime == null || endTime == null) {
            throw new IllegalArgumentException("Bokning kräver giltiga start- och sluttider samt rum-id");
        }
    }
}
