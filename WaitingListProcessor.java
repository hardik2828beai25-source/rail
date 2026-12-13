package booking;

import java.util.LinkedList;
import java.util.Queue;

import data.BookingRepository;
import model.TrainBooking;


 
public class WaitingListProcessor implements Runnable {

    private final WaitingListService waitingListService;
    private final SeatLockManager seatLockManager;
    private final BookingRepository bookingRepository;


    private final Queue<TrainBooking> releasedQueue = new LinkedList<>();
    private boolean busy = false;             

    public WaitingListProcessor(WaitingListService waitingListService, SeatLockManager seatLockManager,
                                BookingRepository bookingRepository) {
        this.waitingListService = waitingListService;
        this.seatLockManager = seatLockManager;
        this.bookingRepository = bookingRepository;
    }

    
    public synchronized void seatReleased(TrainBooking cancelled) {
        releasedQueue.add(cancelled);
        notifyAll();                 
    }


    @Override
    public void run() {
        while (true) {
            TrainBooking cancelled = waitForRelease();
            if (cancelled == null) {
                return;                      
            }
            processWaitingList(cancelled);
            finishedOne();
        }
    }

    private synchronized TrainBooking waitForRelease() {
        while (releasedQueue.isEmpty()) {
            try {
                wait();                       
            } catch (InterruptedException e) {
                return null;
            }
        }
        busy = true;
        return releasedQueue.remove();
    }

    private synchronized void finishedOne() {
        busy = false;
        notifyAll();                         
    }

    private void processWaitingList(TrainBooking cancelled) {
        synchronized (seatLockManager) {
            while (true) {
                TrainBooking first = waitingListService.peekFirst(cancelled.getTrain(),
                        cancelled.getJourneyDate(), cancelled.getTravelClass());
                if (first == null) {
                    return;                   
                }
                boolean given = seatLockManager.allocateIfAvailable(first.getTrain(),
                        first.getJourneyDate(), first.getTravelClass(), first.getQuota(),
                        first.getPassengers());
                if (!given) {
                    return;                   
                }
                waitingListService.removeFirst(first.getTrain(), first.getJourneyDate(),
                        first.getTravelClass());
                first.markConfirmed();      
                bookingRepository.update(first);   
            }
        }
    }


    public synchronized void waitUntilIdle() {
        while (!releasedQueue.isEmpty() || busy) {
            try {
                wait();
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}
