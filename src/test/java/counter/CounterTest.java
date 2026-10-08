package counter;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import counter.CircularCounter.Direction;

class CounterTest {
    @Test void twentyFourHourCounterCarriesToDay() {
        Counter7 day = new Counter7(Direction.INCREASING, null);
        CircularCounter24 hour = new CircularCounter24(Direction.INCREASING, day);
        hour.setCount(23); hour.count();
        assertEquals(0, hour.getCount()); assertEquals(1, day.getCount());
    }
    @Test void sixtyCounterStaysInBoundsAndCarries() {
        CircularCounter24 hour = new CircularCounter24(Direction.INCREASING, null);
        Circularcounter60 minute = new Circularcounter60(Direction.INCREASING, hour);
        for (int i = 1; i <= 180; i++) {
            minute.count(); assertEquals(i % 60, minute.getCount()); assertEquals(i / 60, hour.getCount());
        }
    }
    @Test void sevenDayCounterWraps() {
        Counter7 day = new Counter7(Direction.INCREASING, null);
        for (int i = 1; i <= 21; i++) { day.count(); assertEquals(i % 7, day.getCount()); }
    }
    @Test void decreasingHourStartsAtTwentyThreeAndBorrows() {
        Counter7 day = new Counter7(Direction.DECREASING, null);
        CircularCounter24 hour = new CircularCounter24(Direction.DECREASING, day);
        assertEquals(23, hour.getCount()); assertEquals(6, day.getCount());
        hour.setCount(0); hour.count();
        assertEquals(23, hour.getCount()); assertEquals(5, day.getCount());
    }
    @Test void decreasingMinuteWrapsAtFiftyNine() {
        Circularcounter60 minute = new Circularcounter60(Direction.DECREASING, null);
        assertEquals(59, minute.getCount()); minute.setCount(0); minute.count(); assertEquals(59, minute.getCount());
    }
    @Test void pausePreventsCountingAndCarryAndResumeRestoresIt() {
        Counter7 next = new Counter7(Direction.INCREASING, null);
        Circularcounter60 c = new Circularcounter60(Direction.INCREASING, next);
        c.setCount(59); c.pause(); c.count(); assertEquals(59, c.getCount()); assertEquals(0, next.getCount());
        c.resume(); c.count(); assertEquals(0, c.getCount()); assertEquals(1, next.getCount());
    }
    @Test void setAndResetKeepOriginalSemantics() {
        SettableCounter c = new SettableCounter(60, Direction.INCREASING, null);
        c.setCount(42); assertEquals(42, c.getCount()); c.count(); assertEquals(43, c.getCount());
        c.reset(); assertEquals(0, c.getCount());
    }
    @Test void unsupportedCounterSizeDisablesCountingAsOriginallyImplemented() {
        SettableCounter c = new SettableCounter(1, Direction.INCREASING, null);
        c.count(); assertEquals(0, c.getCount());
    }
}
