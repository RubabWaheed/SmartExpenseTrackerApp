package com.student.smartexpense.data;

/** One expense row. Money is stored as whole paisa to avoid rounding errors. */
public class Expense {
    public long id;
    public String title = "";
    public long amountMinor;
    public String category = "Other";
    public long date;
    public String note = "";
    public String receiptPath;
}
