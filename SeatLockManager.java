package booking;

import java.time.LocalDate;
import java.util.List;

import model.Passenger;
import model.Quota;
import model.Train;
import model.TravelClass;


public class SeatLockManager {

    private final SeatAvailabilityService seatAvailabilityService;
    private final SeatAllocator seatAllocator;

    public SeatLockManager(SeatAvailabilityService seatAvailabilityService, SeatAllocator seatAllocator) {
        this.seatAvailabilityService = seatAvailabilityService;
        this.seatAllocator = seatAllocator;
    }


    public synchronized boolean allocateIfAvailable(Train train, LocalDate date, TravelClass travelClass,
                                                    Quota quota, List<Passenger> passengers) {
        int free = seatAvailabilityService.getAvailableSeats(train, date, travelClass, quota);
        if (free < passengers.size()) {
            return false;
        }
        seatAllocator.allocateSeats(train, date, travelClass, passengers);
        return true;
    }
}
