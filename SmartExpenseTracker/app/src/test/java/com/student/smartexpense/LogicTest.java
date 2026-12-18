package com.student.smartexpense;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.student.smartexpense.logic.CategorySuggester;
import com.student.smartexpense.logic.Money;
import com.student.smartexpense.logic.SmartInsights;

import org.junit.Test;

public class LogicTest {
    @Test
    public void parsesValidAmounts() {
        assertEquals(125050, Money.parse("1,250.50"));
        assertEquals(1, Money.parse("0.005"));
    }

    @Test
    public void rejectsInvalidAmounts() {
        assertEquals(-1, Money.parse(""));
        assertEquals(-1, Money.parse("abc"));
        assertEquals(-1, Money.parse("-5"));
        assertEquals(-1, Money.parse("0"));
        assertEquals(-1, Money.parse("0.001"));
        assertEquals(-1, Money.parse("1e999999999"));
    }

    @Test
    public void formatsAmounts() {
        assertEquals("Rs 1,250.50", Money.format(125050));
        assertEquals("1250.50", Money.plain(125050));
    }

    @Test
    public void forecastsAndDailyLimit() {
        assertEquals(3000, SmartInsights.forecast(1000, 10, 30));
        assertEquals(100, SmartInsights.safePerDay(3000, 900, 10, 30));
        assertEquals(0, SmartInsights.safePerDay(3000, 4000, 10, 30));
    }

    @Test
    public void budgetLevels() {
        assertEquals(SmartInsights.Level.NO_BUDGET, SmartInsights.level(0, 10, 1, 30));
        assertEquals(SmartInsights.Level.ON_TRACK, SmartInsights.level(3000, 500, 10, 30));
        assertEquals(SmartInsights.Level.AT_RISK, SmartInsights.level(3000, 1500, 10, 30));
        assertEquals(SmartInsights.Level.NEAR_LIMIT, SmartInsights.level(3000, 2400, 29, 30));
        assertEquals(SmartInsights.Level.OVER, SmartInsights.level(3000, 3001, 29, 30));
    }

    @Test
    public void suggestsCategories() {
        assertEquals("Food", CategorySuggester.suggest("Chicken Biryani"));
        assertEquals("Transport", CategorySuggester.suggest("Careem to campus"));
        assertNull(CategorySuggester.suggest("Teacher gift"));
    }
}
