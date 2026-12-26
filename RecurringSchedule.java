package domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RecurringSchedule {
    private final LocalDate startDate;
    private final LocalDate endDate;

    public RecurringSchedule(LocalDate startDate, LocalDate endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public List<LocalDate> generateDates(List<DayOfWeek> repeatDays) {
        List<LocalDate> dates = new ArrayList<>();
        for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            if (repeatDays.contains(d.getDayOfWeek())) dates.add(d);
        }
        return dates;
    }
}
