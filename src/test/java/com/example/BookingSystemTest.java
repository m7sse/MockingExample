package com.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class BookingSystemTest {

    private BookingSystem systemUnderTest;
    private RoomRepository roomRepo;
    private NotificationService notifier;
    private TimeProvider timeProvider;

    @BeforeEach
    void setUp() {
        roomRepo = mock(RoomRepository.class);
        notifier = mock(NotificationService.class);
        timeProvider = mock(TimeProvider.class);
        systemUnderTest = new BookingSystem(timeProvider, roomRepo, notifier);
    }

    @Test
    void shouldSuccessfullyBookRoom() throws NotificationException {
        String roomId = "room1";
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = startTime.plusHours(1);

        Room room = mock(Room.class);
        when(roomRepo.findById(roomId)).thenReturn(Optional.of(room));
        when(room.isAvailable(startTime, endTime)).thenReturn(true);
        when(timeProvider.getCurrentTime()).thenReturn(LocalDateTime.now());

        boolean isBooked = systemUnderTest.bookRoom(roomId, startTime, endTime);

        assertThat(isBooked).isTrue();
        verify(room).addBooking(any(Booking.class));
        verify(roomRepo).save(room);
        verify(notifier).sendBookingConfirmation(any(Booking.class));
    }

    @Test
    void shouldFailBookingWhenRoomIsNotAvailable() throws NotificationException {
        String roomId = "room1";
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = startTime.plusHours(1);

        Room room = mock(Room.class);
        when(roomRepo.findById(roomId)).thenReturn(Optional.of(room));
        when(room.isAvailable(startTime, endTime)).thenReturn(false);
        when(timeProvider.getCurrentTime()).thenReturn(LocalDateTime.now());

        boolean isBooked = systemUnderTest.bookRoom(roomId, startTime, endTime);

        assertThat(isBooked).isFalse();
        verify(room, never()).addBooking(any(Booking.class));
        verify(roomRepo, never()).save(any(Room.class));
        verify(notifier, never()).sendBookingConfirmation(any(Booking.class));
    }
}
