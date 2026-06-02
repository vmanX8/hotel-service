package com.vmanx.hotelreservation.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.vmanx.hotelreservation.model.Customer;
import com.vmanx.hotelreservation.model.Reservation;
import com.vmanx.hotelreservation.model.ReservationStatus;
import com.vmanx.hotelreservation.model.Room;
import com.vmanx.hotelreservation.model.RoomStatus;
import com.vmanx.hotelreservation.model.RoomType;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservationServiceTest {
        private ReservationService reservationService;
        private Customer customer;
        private Room readyRoom;
        private Room outOfServiceRoom;

        @BeforeEach
        void setUp() {
                reservationService = new ReservationService();
                customer = new Customer(UUID.randomUUID(), "Test User", "test@example.com", "6900000000");
                readyRoom = new Room(UUID.randomUUID(), 101, RoomType.DOUBLE, 90.0, RoomStatus.READY);
                outOfServiceRoom = new Room(UUID.randomUUID(), 102, RoomType.SUITE, 150.0, RoomStatus.OUT_OF_SERVICE);

                reservationService.addCustomer(customer);
                reservationService.addRoom(readyRoom);
                reservationService.addRoom(outOfServiceRoom);
        }

        @Test
        void createReservation_whenRoomIsReadyAndDatesAreValid_createsConfirmedReservation() {
                Reservation reservation = reservationService.createReservation(
                                customer,
                                readyRoom,
                                LocalDate.of(2026, 5, 1),
                                LocalDate.of(2026, 5, 4));

                assertEquals(customer, reservation.getCustomer());
                assertEquals(readyRoom, reservation.getRoom());
                assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
                assertEquals(270.0, reservation.getTotalPrice());
                assertEquals(1, reservationService.getAllReservations().size());
        }

        @Test
        void createReservation_whenDatesOverlap_throwsExceptionAndKeepsRoomUnavailable() {
                reservationService.createReservation(
                                customer,
                                readyRoom,
                                LocalDate.of(2026, 5, 1),
                                LocalDate.of(2026, 5, 5));

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> reservationService.createReservation(
                                                new Customer(UUID.randomUUID(), "Second User", "second@example.com",
                                                                "6900000001"),
                                                readyRoom,
                                                LocalDate.of(2026, 5, 3),
                                                LocalDate.of(2026, 5, 6)));

                assertEquals("Room is not available for the selected dates.", exception.getMessage());
                assertFalse(reservationService.isRoomAvailable(
                                readyRoom,
                                LocalDate.of(2026, 5, 3),
                                LocalDate.of(2026, 5, 6)));
                assertTrue(reservationService.getAllReservations().stream()
                                .allMatch(reservation -> reservation.getStatus() == ReservationStatus.CONFIRMED));
                assertEquals(1, reservationService.getAllReservations().size());
        }

        @Test
        void createReservation_whenRoomIsOutOfService_throwsException() {
                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> reservationService.createReservation(
                                                customer,
                                                outOfServiceRoom,
                                                LocalDate.of(2026, 5, 1),
                                                LocalDate.of(2026, 5, 3)));

                assertEquals("Room is not available for the selected dates.", exception.getMessage());
        }

        @Test
        void createReservation_whenDateRangeIsInvalid_throwsException() {
                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> reservationService.createReservation(
                                                customer,
                                                readyRoom,
                                                LocalDate.of(2026, 5, 5),
                                                LocalDate.of(2026, 5, 5)));

                assertEquals("Check-out date must be after check-in date.", exception.getMessage());
        }

        @Test
        void cancelReservation_marksReservationAsCancelledAndMakesRoomAvailableAgain() {
                Reservation reservation = reservationService.createReservation(
                                customer,
                                readyRoom,
                                LocalDate.of(2026, 5, 1),
                                LocalDate.of(2026, 5, 5));

                boolean cancelled = reservationService.cancelReservation(reservation.getId());

                assertTrue(cancelled);
                assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
                assertTrue(reservationService.isRoomAvailable(
                                readyRoom,
                                LocalDate.of(2026, 5, 2),
                                LocalDate.of(2026, 5, 4)));
        }

        @Test
        void findReservationsByCustomer_returnsOnlyMatchingReservations() {
                Customer secondCustomer = new Customer(UUID.randomUUID(), "Second User", "second@example.com",
                                "6900000001");
                Room secondRoom = new Room(UUID.randomUUID(), 201, RoomType.SINGLE, 60.0, RoomStatus.READY);

                reservationService.addCustomer(secondCustomer);
                reservationService.addRoom(secondRoom);

                Reservation firstReservation = reservationService.createReservation(
                                customer,
                                readyRoom,
                                LocalDate.of(2026, 5, 1),
                                LocalDate.of(2026, 5, 4));
                reservationService.createReservation(
                                secondCustomer,
                                secondRoom,
                                LocalDate.of(2026, 5, 1),
                                LocalDate.of(2026, 5, 2));

                var reservations = reservationService.findReservationsByCustomer(customer);

                assertEquals(1, reservations.size());
                assertEquals(firstReservation.getId(), reservations.get(0).getId());
        }
}
