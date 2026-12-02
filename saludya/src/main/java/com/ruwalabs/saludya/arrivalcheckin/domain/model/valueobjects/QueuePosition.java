package com.ruwalabs.saludya.arrivalcheckin.domain.model.valueobjects;

/**
 * Queue position value object.
 *
 * <p>Encapsulates the patient's current position among the active entries of
 * the attendance queue, the fixed arrival order and the entry status.</p>
 *
 * @param value            current rank among WAITING/CALLED/IN_ATTENTION entries (0 if closed)
 * @param totalInQueue     number of active entries in the queue
 * @param assignedPosition fixed arrival order assigned at check-in
 * @param status           current queue entry status
 */
public record QueuePosition(int value, int totalInQueue, int assignedPosition, QueueEntryStatus status) {

    public QueuePosition {
        if (value < 0) {
            throw new IllegalArgumentException("Queue position must not be negative");
        }
        if (totalInQueue < 0) {
            throw new IllegalArgumentException("Total in queue must not be negative");
        }
        if (assignedPosition < 1) {
            throw new IllegalArgumentException("Assigned position must be positive");
        }
    }
}
