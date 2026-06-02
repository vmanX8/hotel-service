package com.vmanx.hotelreservation.model;

import java.util.Objects;
import java.util.UUID;

public class Room {
    private UUID id;
    private int roomNumber;
    private RoomType type;
    private double pricePerNight;
    private RoomStatus status;

    public Room(UUID id, int roomNumber, RoomType type, double pricePerNight, RoomStatus status) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomType getType() {
        return type;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Room))
            return false;
        Room room = (Room) o;
        return id.equals(room.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Room{" +
                "id=" + id +
                ", roomNumber=" + roomNumber +
                ", type=" + type +
                ", pricePerNight=" + pricePerNight +
                ", status=" + status +
                '}';
    }
}
