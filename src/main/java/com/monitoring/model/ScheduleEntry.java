package com.monitoring.model;

import javafx.beans.property.*;

public class ScheduleEntry {
    private final IntegerProperty hour = new SimpleIntegerProperty();
    private final StringProperty monday = new SimpleStringProperty("");
    private final StringProperty tuesday = new SimpleStringProperty("");
    private final StringProperty wednesday = new SimpleStringProperty("");
    private final StringProperty thursday = new SimpleStringProperty("");
    private final StringProperty friday = new SimpleStringProperty("");
    private final StringProperty saturday = new SimpleStringProperty("");
    private final StringProperty sunday = new SimpleStringProperty("");

    public ScheduleEntry(int hour) {
        this.hour.set(hour);
    }

    public int getHour() { return hour.get(); }
    public String getHourFormatted() { return String.format("%02d:00", hour.get()); }

    public String getMonday() { return monday.get(); }
    public void setMonday(String val) { this.monday.set(val); }
    public StringProperty mondayProperty() { return monday; }

    public String getTuesday() { return tuesday.get(); }
    public void setTuesday(String val) { this.tuesday.set(val); }
    public StringProperty tuesdayProperty() { return tuesday; }

    public String getWednesday() { return wednesday.get(); }
    public void setWednesday(String val) { this.wednesday.set(val); }
    public StringProperty wednesdayProperty() { return wednesday; }

    public String getThursday() { return thursday.get(); }
    public void setThursday(String val) { this.thursday.set(val); }
    public StringProperty thursdayProperty() { return thursday; }

    public String getFriday() { return friday.get(); }
    public void setFriday(String val) { this.friday.set(val); }
    public StringProperty fridayProperty() { return friday; }

    public String getSaturday() { return saturday.get(); }
    public void setSaturday(String val) { this.saturday.set(val); }
    public StringProperty saturdayProperty() { return saturday; }

    public String getSunday() { return sunday.get(); }
    public void setSunday(String val) { this.sunday.set(val); }
    public StringProperty sundayProperty() { return sunday; }
}
