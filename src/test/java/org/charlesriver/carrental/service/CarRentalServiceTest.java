package org.charlesriver.carrental.service;

import org.charlesriver.carrental.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CarRentalServiceTest {
    private CarRentalService service;
    private LocalDateTime baseDate;

    @BeforeEach
    void setUp() {
        service = new CarRentalService();
        baseDate = LocalDateTime.of(2024, 6, 1, 10, 0);

        // Add cars to the service
        service.addCar(new Sedan("SED-111"));
        service.addCar(new Sedan("SED-222"));
        service.addCar(new Suv("SUV-111"));
        service.addCar(new Van("VAN-111"));
    }

    @Test
    void testReserveCarSuccessfully() {
        Reservation reservation = service.reserveCar("John Smith", CarType.SEDAN, baseDate, 3);

        assertNotNull(reservation);
        assertEquals(CarType.SEDAN, reservation.getCar().getType());
        assertEquals(baseDate, reservation.getStartDateTime());
        assertEquals(baseDate.plusDays(3), reservation.getEndDateTime());
        assertEquals(3, reservation.getNumberOfDays());
    }

    @Test
    void testReserveMultipleCarsOfSameType() {
        Reservation reservation1 = service.reserveCar("John Smith", CarType.SEDAN, baseDate, 2);
        Reservation reservation2 = service.reserveCar("John Smith", CarType.SEDAN, baseDate, 5);

        assertNotNull(reservation1);
        assertNotNull(reservation2);
        assertNotEquals(reservation1.getCar().getLicensePlate(), reservation2.getCar().getLicensePlate());
    }

    @Test
    void testReserveCarWhenAllCarsBooked() {
        // Book both sedans for the same period
        service.reserveCar("John Smith", CarType.SEDAN, baseDate, 5);
        service.reserveCar("John Smith", CarType.SEDAN, baseDate, 5);

        // Try to book a third sedan - should fail
        assertThrows(IllegalStateException.class,
                () -> service.reserveCar("John Smith", CarType.SEDAN, baseDate, 5));
    }

    @Test
    void testReserveCarWithNoOverlap() {
        Reservation reservation1 = service.reserveCar("John Smith", CarType.SUV, baseDate, 3);
        Reservation reservation2 = service.reserveCar("John Smith", CarType.SUV, baseDate.plusDays(4), 2);

        assertNotNull(reservation1);
        assertNotNull(reservation2);
        assertEquals(reservation1.getCar().getLicensePlate(), reservation2.getCar().getLicensePlate());
    }

    @Test
    void testReserveCarWithOverlappingDates() {
        service.reserveCar("John Smith", CarType.VAN, baseDate, 3);

        // Try to book overlapping period after, before and in the middle
        assertThrows(IllegalStateException.class,
                () -> service.reserveCar("John Smith", CarType.VAN, baseDate.plusDays(2), 3));
        assertThrows(IllegalStateException.class,
                () -> service.reserveCar("John Smith", CarType.VAN, baseDate.minusDays(2), 3));
        assertThrows(IllegalStateException.class,
                () -> service.reserveCar("John Smith", CarType.VAN, baseDate.plusDays(1), 1));
    }

    @Test
    void testReserveCarWithExactOverlappingDates() {
        service.reserveCar("John Smith", CarType.VAN, baseDate, 2);

        // Try to book overlapping period
        assertThrows(IllegalStateException.class,
                () -> service.reserveCar("John Smith", CarType.VAN, baseDate.plusDays(2), 2));
        assertThrows(IllegalStateException.class,
                () -> service.reserveCar("John Smith", CarType.VAN, baseDate.minusDays(2), 2));
    }

    @Test
    void testCancelReservation() {
        Reservation reservation = service.reserveCar("John Smith", CarType.SEDAN, baseDate, 3);
        String reservationId = reservation.getId();

        assertNotNull(service.getReservation(reservationId));

        service.cancelReservation(reservationId);

        assertNull(service.getReservation(reservationId));
    }

    @Test
    void testCancelReservationAndRebookSameCar() {
        Reservation reservation1 = service.reserveCar("John Smith", CarType.SUV, baseDate, 5);
        service.cancelReservation(reservation1.getId());

        Reservation reservation2 = service.reserveCar("John Smith", CarType.SUV, baseDate, 5);

        assertNotNull(reservation2);
        assertEquals(reservation1.getCar().getLicensePlate(), reservation2.getCar().getLicensePlate());
    }

    @Test
    void testCancelNonExistentReservation() {
        assertThrows(IllegalArgumentException.class, () -> service.cancelReservation("non-existent-id"));
    }

    @Test
    void testReserveCarWithInvalidNumberOfDays() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserveCar("John Smith", CarType.SEDAN, baseDate, 0));

        assertThrows(IllegalArgumentException.class,
                () -> service.reserveCar("John Smith", CarType.SEDAN, baseDate, -1));
    }

    @Test
    void testReserveNonExistentCarType() {
        CarRentalService emptyService = new CarRentalService();

        assertThrows(IllegalStateException.class,
                () -> emptyService.reserveCar("John Smith", CarType.SEDAN, baseDate, 3));
    }

    @Test
    void testOverlappingReservations() {
        // Book sedan-1 from day 1 to day 5
        Reservation res1 = service.reserveCar("John Smith", CarType.SEDAN, baseDate, 5);

        // Book sedan-2 from day 1 to day 5
        Reservation res2 = service.reserveCar("John Smith", CarType.SEDAN, baseDate, 5);

        // Both sedans are now booked, try to book from day 3 to day 7 (overlaps)
        assertThrows(IllegalStateException.class,
                () -> service.reserveCar("John Smith", CarType.SEDAN, baseDate.plusDays(3), 4));
    }

    @Test
    void testDifferentCarTypes() {
        Reservation sedanRes = service.reserveCar("John Smith", CarType.SEDAN, baseDate, 3);
        Reservation suvRes = service.reserveCar("John Smith", CarType.SUV, baseDate, 3);
        Reservation vanRes = service.reserveCar("John Smith", CarType.VAN, baseDate, 3);

        assertEquals(CarType.SEDAN, sedanRes.getCar().getType());
        assertEquals(CarType.SUV, suvRes.getCar().getType());
        assertEquals(CarType.VAN, vanRes.getCar().getType());
    }
}
