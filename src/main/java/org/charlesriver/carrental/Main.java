package org.charlesriver.carrental;


import org.charlesriver.carrental.model.*;
import org.charlesriver.carrental.service.CarRentalService;

import java.time.LocalDateTime;

public class Main {

    public static void main(String[] args) {

        CarRentalService service = new CarRentalService();

        service.addCar(new Sedan("SED-001"));
        service.addCar(new Sedan("SED-002"));
        service.addCar(new Sedan("SED-003"));
        service.addCar(new Suv("SUV-001"));
        service.addCar(new Suv("SUV-002"));
        service.addCar(new Van("VAN-001"));

        LocalDateTime baseDate = LocalDateTime.of(2026, 4, 5, 12, 0);


        Reservation reservation1 = service.reserveCar("Alice Johnson", CarType.SEDAN, baseDate, 2);
        Reservation reservation2 = service.reserveCar("Alice Johnson", CarType.SEDAN, baseDate.plusDays(3), 2);
        Reservation reservation3 = service.reserveCar("Alice Johnson", CarType.VAN, baseDate, 2);

    }
}