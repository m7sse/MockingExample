package com.example;

import java.time.LocalDateTime;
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

        LocalDateTime now = timeProvider.getCurrentTime();
        if (startTime.isBefore(now)) {
            throw new IllegalArgumentException("Starttid kan inte vara i det förflutna");
        }

        if (endTime.isBefore(startTime)) {
            throw new IllegalArgumentException("Sluttid måste vara efter starttid");
        }

        Optional<Room> roomOpt = roomRepo.findById(roomId);
        if (roomOpt.isEmpty()) return false;

        Room room = roomOpt.get();
        if (!room.isAvailable(startTime, endTime)) return false;

        Booking booking = new Booking(roomId, roomId, startTime, endTime);
        room.addBooking(booking);
        roomRepo.save(room);
        notifier.sendBookingConfirmation(booking);

        return true;
    }

}
