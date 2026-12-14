package counter;

public abstract class CircularCounter implements CounterType {
    public enum Direction {
        INCREASING,
        DECREASING
    }

    protected int currentCount;
    protected Direction direction;
    private boolean isPaused;
    private final int maxNrOfCounts;
    private final CounterType nextCounter;

    public CircularCounter(int maxNrOfCounts, Direction direction, CounterType nextCounter) {
        this.direction = direction;
        this.nextCounter = nextCounter;
        // The original counter disables counting for unsupported sizes.
        this.maxNrOfCounts = maxNrOfCounts < 2 ? 0 : maxNrOfCounts;
        if (this.direction == Direction.DECREASING && this.maxNrOfCounts > 0) {
            currentCount = this.maxNrOfCounts - 1;
        }
    }

    @Override
    public int getCount() {
        return currentCount;
    }

    @Override
    public void reset() {
        currentCount = 0;
    }

    @Override
    public void pause() {
        isPaused = true;
    }

    @Override
    public void resume() {
        isPaused = false;
    }

    @Override
    public void count() {
        if (isPaused || maxNrOfCounts <= 0) {
            return;
        }
        if (direction == Direction.INCREASING) {
            currentCount++;
            if (currentCount >= maxNrOfCounts) {
                currentCount = 0;
                countNext();
            }
        } else if (direction == Direction.DECREASING) {
            currentCount--;
            if (currentCount < 0) {
                currentCount = maxNrOfCounts - 1;
                countNext();
            }
        }
    }

    private void countNext() {
        if (nextCounter != null) {
            nextCounter.count();
        }
    }

    @Override
    public String toString() {
        return nextCounter.toString();
    }
}
