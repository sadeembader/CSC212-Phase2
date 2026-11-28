// A time interval [start, end): from the pickup date/time up to the drop-off date/time
public class TimeSlot implements ITimeSlot {
    private final IDateTime start;
    private final IDateTime end;

    // start must be before end, otherwise the slot is invalid
    public TimeSlot(IDateTime start, IDateTime end) {
        if (start == null || end == null || start.compareTo(end) >= 0)
            throw new IllegalArgumentException("The start time must be before the end time.");
        this.start = start;
        this.end = end;
    }

    public IDateTime getStart() {
        return start;
    }

    public IDateTime getEnd() {
        return end;
    }

    // negative: this slot ends at or before the other starts (this is earlier)
    // positive: this slot starts at or after the other ends (this is later)
    // zero: the two slots overlap
    public int compareTo(ITimeSlot other) {
        if (end.compareTo(other.getStart()) <= 0)
            return -1;
        if (start.compareTo(other.getEnd()) >= 0)
            return 1;
        return 0;
    }
}
