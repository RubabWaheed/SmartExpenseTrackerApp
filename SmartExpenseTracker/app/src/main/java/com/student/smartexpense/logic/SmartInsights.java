package com.student.smartexpense.logic;

/** The "smart" calculations. Plain Java, so they can be unit tested. */
public final class SmartInsights {
    public enum Level { NO_BUDGET, ON_TRACK, AT_RISK, NEAR_LIMIT, OVER }

    private SmartInsights() { }

    /** Month-end estimate if spending continues at the same daily pace. */
    public static long forecast(long spent, int dayOfMonth, int daysInMonth) {
        if (dayOfMonth <= 0) return spent;
        return Math.round((double) spent * daysInMonth / dayOfMonth);
    }

    /** How much can be spent per remaining day (today included). */
    public static long safePerDay(long budget, long spent, int dayOfMonth, int daysInMonth) {
        int daysLeft = Math.max(1, daysInMonth - dayOfMonth + 1);
        return Math.max(0, budget - spent) / daysLeft;
    }

    public static int percentUsed(long budget, long spent) {
        if (budget <= 0) return 0;
        return (int) Math.min(999, spent * 100 / budget);
    }

    public static Level level(long budget, long spent, int dayOfMonth, int daysInMonth) {
        if (budget <= 0) return Level.NO_BUDGET;
        if (spent > budget) return Level.OVER;
        if (percentUsed(budget, spent) >= 80) return Level.NEAR_LIMIT;
        if (forecast(spent, dayOfMonth, daysInMonth) > budget) return Level.AT_RISK;
        return Level.ON_TRACK;
    }
}
