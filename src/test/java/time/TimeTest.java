package time;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TimeTest {
    @Test void parsesAndFormatsWeekdayTime() {
        Time t = new Time("Sun 23:59:58");
        assertEquals(6, t.getDay()); assertEquals(23, t.getHour());
        assertEquals(59, t.getMinute()); assertEquals(58, t.getSecond());
        assertTrue(t.hasDay()); assertEquals("Sun 23:59:58", t.toString());
    }
    @Test void parsesPlainTimeWithoutExplicitDay() {
        Time t = new Time("7:8:9");
        assertFalse(t.hasDay()); assertEquals(7, t.getHour()); assertEquals(8, t.getMinute()); assertEquals(9, t.getSecond());
        t.setDay(1); assertTrue(t.hasDay()); assertEquals("Tue 07:08:09", t.toString());
    }
    @Test void numericSettersPreserveExistingModuloSemantics() {
        Time t = new Time(8, 25, 61, 62);
        assertEquals("Tue 01:01:02", t.toString());
        t.setDay(6); t.setHour(23); t.setMinute(59); t.setSecond(59);
        assertEquals("Sun 23:59:59", t.toString());
    }
    @ParameterizedTest @ValueSource(strings = {"24:00:00", "12:60:00", "12:00:60", "Mon -1:00:00", "Funday 12:00:00", "invalid"})
    void malformedOrOutOfRangeStringsAreRejected(String input) {
        assertThrows(RuntimeException.class, () -> new Time(input));
    }
}
