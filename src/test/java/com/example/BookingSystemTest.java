package com.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

    @Test
    void shouldThrowExceptionForInvalidBookingArguments() {
        LocalDateTime now = LocalDateTime.now();

        assertThatThrownBy(() ->
                systemUnderTest.bookRoom("room1", null, now.plusHours(1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Bokning kräver giltiga start- och sluttider samt rum-id");

        assertThatThrownBy(() ->
                systemUnderTest.bookRoom("room1", now, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Bokning kräver giltiga start- och sluttider samt rum-id");

        assertThatThrownBy(() ->
                systemUnderTest.bookRoom(null, now, now.plusHours(1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Bokning kräver giltiga start- och sluttider samt rum-id");
    }

    @Test
    void shouldNotAllowBookingInThePast() {
        String roomId = "room1";
        LocalDateTime pastStartTime = LocalDateTime.now().minusHours(1);
        LocalDateTime endTime = pastStartTime.plusHours(1);

        when(timeProvider.getCurrentTime()).thenReturn(LocalDateTime.now());

        assertThatThrownBy(() -> systemUnderTest.bookRoom(roomId, pastStartTime, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Starttid kan inte vara i det förflutna");
    }

    @Test
    void shouldThrowExceptionWhenEndTimeBeforeStartTime() {
        String roomId = "room1";
        LocalDateTime startTime = LocalDateTime.now().plusHours(2);
        LocalDateTime endTime = startTime.minusHours(1);

        when(timeProvider.getCurrentTime()).thenReturn(LocalDateTime.now());

        assertThatThrownBy(() -> systemUnderTest.bookRoom(roomId, startTime, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Sluttid måste vara efter starttid");
    }

    @Test
    void shouldSuccessfullyCancelFutureBooking() throws NotificationException {
        String bookingId = "booking1";
        LocalDateTime futureStart = LocalDateTime.now().plusHours(2);
        Booking booking = mock(Booking.class);
        Room room = mock(Room.class);

        when(room.hasBooking(bookingId)).thenReturn(true);
        when(room.getBooking(bookingId)).thenReturn(booking);
        when(booking.getStartTime()).thenReturn(futureStart);
        when(roomRepo.findAll()).thenReturn(List.of(room));
        when(timeProvider.getCurrentTime()).thenReturn(LocalDateTime.now());

        boolean cancelled = systemUnderTest.cancelBooking(bookingId);

        assertThat(cancelled).isTrue();
        verify(room).removeBooking(bookingId);
        verify(roomRepo).save(room);
        verify(notifier).sendCancellationConfirmation(booking);
    }

    @Test
    void shouldFailToCancelStartedBooking() {
        String bookingId = "booking1";
        LocalDateTime pastStart = LocalDateTime.now().minusHours(1);
        Booking booking = mock(Booking.class);
        Room room = mock(Room.class);

        when(room.hasBooking(bookingId)).thenReturn(true);
        when(room.getBooking(bookingId)).thenReturn(booking);
        when(booking.getStartTime()).thenReturn(pastStart);
        when(roomRepo.findAll()).thenReturn(List.of(room));
        when(timeProvider.getCurrentTime()).thenReturn(LocalDateTime.now());

        assertThatThrownBy(() -> systemUnderTest.cancelBooking(bookingId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Kan inte avboka påbörjad eller avslutad bokning");
    }

    @Test
    void shouldReturnFalseWhenCancelNonExistentBooking() throws NotificationException {
        String bookingId = "nonExistent";
        when(roomRepo.findAll()).thenReturn(List.of());

        boolean cancelled = systemUnderTest.cancelBooking(bookingId);
        assertThat(cancelled).isFalse();
    }

    @Test
    void shouldThrowExceptionWhenCancelNullBookingId() {
        when(roomRepo.findAll()).thenReturn(List.of());
        assertThatThrownBy(() -> systemUnderTest.cancelBooking(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
