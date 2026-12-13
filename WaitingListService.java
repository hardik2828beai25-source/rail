package booking;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;

import model.Train;
import model.TrainBooking;
import model.TravelClass;

public class WaitingListService {


    private final Map<String, Queue<TrainBooking>> waitingLists = new HashMap<>();


    public synchronized void add(TrainBooking booking) {
        Queue<TrainBooking> queue = getQueue(booking.getTrain(), booking.getJourneyDate(),
                booking.getTravelClass());
        queue.add(booking);
    }


    public synchronized TrainBooking peekFirst(Train train, LocalDate date, TravelClass travelClass) {
        return getQueue(train, date, travelClass).peek();
    }

   
    public synchronized TrainBooking removeFirst(Train train, LocalDate date, TravelClass travelClass) {
        return getQueue(train, date, travelClass).poll();
    }

  
    public synchronized void remove(TrainBooking booking) {
        getQueue(booking.getTrain(), booking.getJourneyDate(), booking.getTravelClass()).remove(booking);
    }

   
    public synchronized int getWaitingCount(Train train, LocalDate date, TravelClass travelClass) {
        return getQueue(train, date, travelClass).size();
    }

  
    private Queue<TrainBooking> getQueue(Train train, LocalDate date, TravelClass travelClass) {
        String key = train.getTrainNumber() + "|" + date + "|" + travelClass.name();
        Queue<TrainBooking> queue = waitingLists.get(key);
        if (queue == null) {
            queue = new LinkedList<>();
            waitingLists.put(key, queue);
        }
        return queue;
    }
}
