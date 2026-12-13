package booking;

import java.time.LocalDate;
import java.util.List;

import model.Booking;
import model.Passenger;
import model.Quota;
import model.Train;
import model.TrainBooking;
import model.TravelClass;
import model.User;

public class BookingTask implements Runnable {

    private final BookingService bookingService;
    private final User user;
    private final Train train;
    private final LocalDate date;
    private final TravelClass travelClass;
    private final Quota quota;
    private final List<Passenger> passengers;
    private final boolean printResult;
    private TrainBooking booking;          

    public BookingTask(BookingService bookingService, User user, Train train, LocalDate date,
                       TravelClass travelClass, Quota quota, List<Passenger> passengers,
                       boolean printResult) {
        this.bookingService = bookingService;
        this.user = user;
        this.train = train;
        this.date = date;
        this.travelClass = travelClass;
        this.quota = quota;
        this.passengers = passengers;
        this.printResult = printResult;
    }

    @Override
    public void run() {
        booking = bookingService.bookTicket(user, train, date, travelClass, quota, passengers);
        if (!printResult) {
            return;
        }
        if (booking == null) {
            System.out.println(user.getFullName() + ": Booking failed.");
        } else if (booking.getStatus().equals(Booking.CONFIRMED)) {
            System.out.println(user.getFullName() + ": Ticket booked successfully.");
        } else {
            System.out.println(user.getFullName() + ": No seats available. Added to the waiting list.");
        }
    }

    public TrainBooking getBooking() {
        return booking;
    }
}
