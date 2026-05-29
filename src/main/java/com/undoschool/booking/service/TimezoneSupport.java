package com.undoschool.booking.service;

import org.springframework.stereotype.Component;

import java.time.DateTimeException;
import java.time.ZoneId;

@Component
public class TimezoneSupport {

    public ZoneId parse(String timezone) {
        try {
            return ZoneId.of(timezone);
        } catch (DateTimeException ex) {
            throw new InvalidScheduleException("Invalid IANA timezone: " + timezone);
        }
    }
}
