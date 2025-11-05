package com.epam.edp.demo.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
@Getter
@Setter
public class Slot
{
    private final List<TimeSlot> timeSlotList;
    public Slot()
    {
        timeSlotList = new ArrayList<>();
        timeSlotList.add(new TimeSlot("1", "10:30 a.m.", "12:00 p.m."));
        timeSlotList.add(new TimeSlot("2", "12:15 p.m.", "1:45 p.m."));
        timeSlotList.add(new TimeSlot("3", "2:00 p.m.", "3:30 p.m."));
        timeSlotList.add(new TimeSlot("4", "3:45 p.m.", "5:15 p.m."));
        timeSlotList.add(new TimeSlot("5", "5:30 p.m.", "7:00 p.m."));
        timeSlotList.add(new TimeSlot("6", "7:15 p.m.", "8:45 p.m."));
        timeSlotList.add(new TimeSlot("7", "9:00 p.m.", "10:30 p.m."));
    }

    public TimeSlot getSlotById(String slotId)
    {
        return timeSlotList.stream()
                .filter(slot -> slot.getSlotId().equals(slotId))
                .findFirst()
                .orElse(null);
    }

    public Slot(List<TimeSlot> timeSlotList) {
        this.timeSlotList = timeSlotList;
    }

    public List<TimeSlot> getTimeSlotList() {
        return timeSlotList;
    }

//    public void setTimeSlotList(List<TimeSlot> timeSlotList) {
//        this.timeSlotList = timeSlotList;
//    }
}
