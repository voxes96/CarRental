package org.charlesriver.carrental.service;

import org.charlesriver.carrental.model.*;

import java.time.LocalDateTime;
import java.util.*;

public class CarRentalService {

    private final Map<CarType, List<Car>> fleet = new EnumMap<>(CarType.class);
    private final Map<String, Reservation> reservations = new HashMap<>();

    public CarRentalService() {
        for (CarType type : CarType.values()) {
            fleet.put(type, new ArrayList<>());
        }
    }

    public void addCar(Car car) {
        fleet.get(car.getType()).add(car);
    }

    public Reservation reserveCar(String customerName, CarType carType, LocalDateTime startDateTime, int numberOfDays) {
        if (numberOfDays <= 0) {
            throw new IllegalArgumentException("Number of days must be positive");
        }

        LocalDateTime endDateTime = startDateTime.plusDays(numberOfDays);

        Car car = fleet.get(carType).stream()
                .filter(c -> isCarAvailable(c, startDateTime, endDateTime))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No " + carType + " is available for the requested period."));

        Reservation reservation = new Reservation(customerName, car, startDateTime, numberOfDays);
        reservations.put(reservation.getId(), reservation);
        return reservation;
    }

    public void cancelReservation(String reservationId) {
        if (!reservations.containsKey(reservationId)) {
            throw new IllegalArgumentException("Reservation not found: " + reservationId);
        }
        reservations.remove(reservationId);
    }

    public Reservation getReservation(String reservationId) {
        return reservations.get(reservationId);
    }

    private boolean isCarAvailable(Car car, LocalDateTime start, LocalDateTime end) {
        return reservations.values().stream()
                .filter(reservation -> reservation.getCar().getLicensePlate().equals(car.getLicensePlate()))
                .noneMatch(reservation -> reservation.overlapsWith(start, end));
    }
}
