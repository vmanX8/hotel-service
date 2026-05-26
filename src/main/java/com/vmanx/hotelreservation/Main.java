package com.vmanx.hotelreservation;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.vmanx.hotelreservation.model.*;
import com.vmanx.hotelreservation.service.ReservationService;

public class Main {
        public static void main(String[] args) {
                ReservationService hotelService = new ReservationService();

                Room room101 = new Room(UUID.randomUUID(), 101, RoomType.SINGLE, 60.0, RoomStatus.READY);
                Room room102 = new Room(UUID.randomUUID(), 102, RoomType.DOUBLE, 90.0, RoomStatus.READY);
                Room room201 = new Room(UUID.randomUUID(), 201, RoomType.SUITE, 150.0, RoomStatus.READY);
                Room room202 = new Room(UUID.randomUUID(), 202, RoomType.DOUBLE, 85.0, RoomStatus.OUT_OF_SERVICE);

                // test feature "addRoom"
                hotelService.addRoom(room101);
                hotelService.addRoom(room102);
                hotelService.addRoom(room201);
                hotelService.addRoom(room202);

                Customer customer1 = new Customer(UUID.randomUUID(), "Vangelis Manouhos", "vag@example.com",
                                "6900000001");
                Customer customer2 = new Customer(UUID.randomUUID(), "Kostas Papadopoulos", "kostas@example.com",
                                "6900000002");
                Customer customer3 = new Customer(UUID.randomUUID(), "Maria Kourou", "maria@example.com", "6900000003");
                Customer customer4 = new Customer(UUID.randomUUID(), "Eleni Papadopoulou", "eleni@example.com",
                                "6900000004");

                // test feature "addCustomer"
                System.out.println("--- Add Customers ---");
                hotelService.addCustomer(customer1);
                System.out.println("Added: " + customer1.getFullName());
                hotelService.addCustomer(customer2);
                System.out.println("Added: " + customer2.getFullName());
                hotelService.addCustomer(customer3);
                System.out.println("Added: " + customer3.getFullName());
                hotelService.addCustomer(customer4);
                System.out.println("Added: " + customer4.getFullName());

                // test feature "getAllRooms"
                System.out.println("\n--- All rooms ---");
                hotelService.getAllRooms().forEach(System.out::println);

                // test feature "getAllCustomers"
                System.out.println("\n--- All customers ---");
                hotelService.getAllCustomers().forEach(System.out::println);

                // test feature "getAvailableRooms"
                System.out.println("\n--- Available rooms from 2026-05-01 to 2026-05-05 ---");
                List<Room> availableRooms = hotelService.getAvailableRooms(
                                LocalDate.of(2026, 5, 1),
                                LocalDate.of(2026, 5, 5));
                availableRooms.forEach(System.out::println);

                // test feature "createReservation"
                System.out.println("\n--- Create reservation ---");
                Reservation reservation1 = hotelService.createReservation(
                                customer1,
                                room101,
                                LocalDate.of(2026, 5, 1),
                                LocalDate.of(2026, 5, 5));
                System.out.println(reservation1);

                // test feature "isRoomAvailable"
                System.out.println("\n--- Check room 101 availability for overlapping dates ---");
                boolean available = hotelService.isRoomAvailable(
                                room101,
                                LocalDate.of(2026, 5, 3),
                                LocalDate.of(2026, 5, 6));
                System.out.println("Room 101 available: " + available);

                System.out.println("\n--- Try to create overlapping reservation ---");
                try {
                        hotelService.createReservation(
                                        customer2,
                                        room101,
                                        LocalDate.of(2026, 5, 3),
                                        LocalDate.of(2026, 5, 6));
                } catch (IllegalArgumentException e) {
                        System.out.println("Reservation failed: " + e.getMessage());
                }

                System.out.println("\n--- Create reservation for another available room ---");
                Reservation reservation2 = hotelService.createReservation(
                                customer2,
                                room102,
                                LocalDate.of(2026, 5, 3),
                                LocalDate.of(2026, 5, 6));
                System.out.println(reservation2);

                // test feature "findReservationsByCustomer"
                System.out.println("\n--- Reservations by customer Vangelis ---");
                hotelService.findReservationsByCustomer(customer1).forEach(System.out::println);

                // test feature "findReservationsByDateRange"
                System.out.println("\n--- Reservations in date range 2026-05-02 to 2026-05-04 ---");
                hotelService.findReservationsByDateRange(
                                LocalDate.of(2026, 5, 2),
                                LocalDate.of(2026, 5, 4)).forEach(System.out::println);

                // test feature "findReservationById"
                System.out.println("\n--- Find reservation by ID ---");
                var foundReservation = hotelService.findReservationById(reservation1.getId());
                if (foundReservation.isPresent()) {
                        System.out.println("Found: " + foundReservation.get());
                } else {
                        System.out.println("Reservation not found");
                }

                // test feature "cancelReservation"
                System.out.println("\n--- Cancel reservation 1 ---");
                boolean cancelled = hotelService.cancelReservation(reservation1.getId());
                System.out.println("Cancelled: " + cancelled);

                System.out.println("\n--- Room 101 availability after cancellation ---");
                boolean availableAfterCancellation = hotelService.isRoomAvailable(
                                room101,
                                LocalDate.of(2026, 5, 3),
                                LocalDate.of(2026, 5, 6));
                System.out.println("Room 101 available: " + availableAfterCancellation);

                // test feature "getAllReservations"
                System.out.println("\n--- All reservations ---");
                hotelService.getAllReservations().forEach(System.out::println);
        }
}
