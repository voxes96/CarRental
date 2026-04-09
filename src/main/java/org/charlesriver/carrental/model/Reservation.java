package org.charlesriver.carrental.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Reservation {
    private final String id;
    private final String customerName;
    private final Car car;
    private final LocalDateTime startDateTime;
    private final LocalDateTime endDateTime;
    private final int numberOfDays;

    public Reservation(String customerName, Car car, LocalDateTime startDateTime, int numberOfDays) {
        this.id = UUID.randomUUID().toString();
        this.customerName = customerName;
        this.car = car;
        this.startDateTime = startDateTime;
        this.numberOfDays = numberOfDays;
        this.endDateTime = startDateTime.plusDays(numberOfDays);
    }

    public String getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Car getCar() {
        return car;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public int getNumberOfDays() {
        return numberOfDays;
    }

    public boolean overlapsWith(LocalDateTime start, LocalDateTime end) {
        return !(this.endDateTime.isBefore(start) || this.startDateTime.isAfter(end));
    }
}
