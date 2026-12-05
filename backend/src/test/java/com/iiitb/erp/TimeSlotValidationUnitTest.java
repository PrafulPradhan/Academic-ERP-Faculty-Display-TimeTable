package com.iiitb.erp;

import com.iiitb.erp.exception.BadRequestException;
import com.iiitb.erp.service.TimeSlotUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeSlotValidationUnitTest {

    @Test
    void parseValidTimeSlotNormalizesFormat() {
        var range = TimeSlotUtils.parseAndValidate("9:30-11:00");
        assertEquals("09:30 - 11:00", range.normalizedLabel());
        assertEquals(9, range.start().getHour());
        assertEquals(11, range.end().getHour());
    }

    @Test
    void overlappingIntervalsAreDetectedCorrectly() {
        var slotA = TimeSlotUtils.parseAndValidate("09:30 - 11:00");
        var slotOverlap = TimeSlotUtils.parseAndValidate("10:30 - 12:00");
        var slotTouching = TimeSlotUtils.parseAndValidate("11:00 - 12:30");

        assertTrue(slotA.overlaps(slotOverlap));
        assertFalse(slotA.overlaps(slotTouching));
    }

    @Test
    void invalidRangeOrFormatThrowsBadRequestException() {
        assertThrows(BadRequestException.class, () -> TimeSlotUtils.parseAndValidate("11:00 - 09:30"));
        assertThrows(BadRequestException.class, () -> TimeSlotUtils.parseAndValidate("10:00 - 10:00"));
        assertThrows(BadRequestException.class, () -> TimeSlotUtils.parseAndValidate("invalid-slot"));
        assertThrows(BadRequestException.class, () -> TimeSlotUtils.normalizeDay("SUNDAY"));
    }
}
