package com.vmanx.hotelreservation.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.vmanx.hotelreservation.model.*;

// IN MEMORY STORAGE FOR SIMPLICITY, CAN BE REPLACED WITH DATABASE IN THE FUTURE
public class ReservationService {
    // Simulate database tables for rooms, customers and reservations
    private final List<Room> rooms = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();

    public void addRoom(Room room) {
        rooms.add(room);
    }

    public void addCustomer(Customer customer) {
        customers.add(customer);
    }

    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms);
    }

    // Return a copy of the list to protect internal service data from external
    // changes.
    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers);
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservations);
    }

    public List<Room> getAvailableRooms(LocalDate checkIn, LocalDate checkOut) {
        validateDateRange(checkIn, checkOut);

        return rooms.stream()
                .filter(room -> isRoomAvailable(room, checkIn, checkOut))
                .toList();
    }

    public boolean isRoomAvailable(Room room, LocalDate checkIn, LocalDate checkOut) {
        validateDateRange(checkIn, checkOut);

        if (room.getStatus() != RoomStatus.READY) {
            return false;
        }
        // Only confirmed reservations block availability.
        return reservations.stream()
                .filter(reservation -> reservation.getRoom().equals(room))
                .filter(reservation -> reservation.getStatus() == ReservationStatus.CONFIRMED)
                .noneMatch(reservation -> datesOverlap(
                        checkIn,
                        checkOut,
                        reservation.getCheckIn(),
                        reservation.getCheckOut()));
    }

    public Reservation createReservation(Customer customer, Room room, LocalDate checkIn, LocalDate checkOut) {
        validateDateRange(checkIn, checkOut);

        if (!customers.contains(customer)) {
            addCustomer(customer);
        }

        if (!rooms.contains(room)) {
            throw new IllegalArgumentException("Room does not exist in the hotel.");
        }

        if (!isRoomAvailable(room, checkIn, checkOut)) {
            throw new IllegalArgumentException("Room is not available for the selected dates.");
        }

        Reservation reservation = new Reservation(
                UUID.randomUUID(),
                customer,
                room,
                checkIn,
                checkOut,
                ReservationStatus.CONFIRMED);

        reservations.add(reservation);
        return reservation;
    }

    public Optional<Reservation> findReservationById(UUID reservationId) {
        return reservations.stream()
                .filter(reservation -> reservation.getId().equals(reservationId))
                .findFirst();
    }

    public boolean cancelReservation(UUID reservationId) {
        Optional<Reservation> reservation = findReservationById(reservationId);

        if (reservation.isPresent()) {
            // Cancellation updates only the reservation status. Remains stored as
            // historical business data.
            reservation.get().setStatus(ReservationStatus.CANCELLED);
            return true;
        }

        return false;
    }

    public List<Reservation> findReservationsByCustomer(Customer customer) {
        return reservations.stream()
                .filter(reservation -> reservation.getCustomer().equals(customer))
                .toList();
    }

    public List<Reservation> findReservationsByDateRange(LocalDate from, LocalDate to) {
        validateDateRange(from, to);

        return reservations.stream()
                .filter(reservation -> datesOverlap(
                        from,
                        to,
                        reservation.getCheckIn(),
                        reservation.getCheckOut()))
                .toList();
    }

    private boolean datesOverlap(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    private void validateDateRange(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Dates cannot be null.");
        }

        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }
    }
}
