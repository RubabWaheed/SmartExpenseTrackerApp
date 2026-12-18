package com.student.smartexpense.util;

import java.util.Calendar;

/** Start and end of calendar months. */
public final class Months {
    private Months() { }

    /** offset 0 = this month, -1 = last month. */
    public static Calendar start(int offset) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.add(Calendar.MONTH, offset);
        return c;
    }

    public static long from(int offset) { return start(offset).getTimeInMillis(); }

    public static long to(int offset) { return start(offset + 1).getTimeInMillis(); }
}
