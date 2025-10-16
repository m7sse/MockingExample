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
        if (roomId == null || startTime == null || endTime == null) {
            throw new IllegalArgumentException("Bokning kräver giltiga start- och sluttider samt rum-id");
        }

        if (endTime.isBefore(startTime)) {
            throw new IllegalArgumentException("Sluttid måste vara efter starttid");
        }

        LocalDateTime now = timeProvider.getCurrentTime();
        if (startTime.isBefore(now)) {
            throw new IllegalArgumentException("Kan inte boka i det förflutna");
        }

        Optional<Room> roomOpt = roomRepo.findById(roomId);
        if (roomOpt.isEmpty()) {
            return false;
        }

        Room room = roomOpt.get();

        if (!room.isAvailable(startTime, endTime)) {
            return false;
        }


        Booking booking = new Booking("test-user", roomId, startTime, endTime);

        room.addBooking(booking);
        roomRepo.save(room);
        notifier.sendBookingConfirmation(booking);
        return true;
    }

    public List<Room> getAvailableRooms(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null || endTime.isBefore(startTime)) {
            throw new IllegalArgumentException("Ogiltiga tider");
        }

        return roomRepo.findAll().stream()
                .filter(room -> room.isAvailable(startTime, endTime))
                .toList();
    }

    public boolean cancelBooking(String bookingId) throws NotificationException {
        if (bookingId == null) {
            throw new IllegalArgumentException("BookingId får inte vara null");
        }

        LocalDateTime now = timeProvider.getCurrentTime();

        for (Room room : roomRepo.findAll()) {
            if (room.hasBooking(bookingId)) {
                Booking booking = room.getBooking(bookingId);

                if (booking.getStartTime().isBefore(now)) {
                    throw new IllegalStateException("Kan inte avboka påbörjad eller avslutad bokning");
                }

                room.removeBooking(bookingId);
                roomRepo.save(room);
                notifier.sendCancellationConfirmation(booking);
                return true;
            }
        }
        return false;
    }
}
