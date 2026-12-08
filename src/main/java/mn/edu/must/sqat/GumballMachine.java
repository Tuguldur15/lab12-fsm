package mn.edu.must.sqat;

public class GumballMachine {

    public enum State { IDLE, READY, SOLD_OUT }

    private State state;
    private int gumballs;
    private boolean hasCoin;

    public GumballMachine(int initialGumballs) {
        if (initialGumballs < 0) {
            throw new IllegalArgumentException("Gumballs cannot be negative");
        }
        this.gumballs = initialGumballs;
        this.hasCoin = false;
        if (initialGumballs > 0) {
            this.state = State.IDLE;
        } else {
            this.state = State.SOLD_OUT;
        }
    }

    public State getState() { return state; }
    public int getGumballs() { return gumballs; }
    public boolean hasCoin() { return hasCoin; }

    public boolean insertCoin() {
        if (state == State.IDLE) {
            hasCoin = true;
            state = State.READY;
            return true;
        } else if (state == State.READY) {
            return false;
        } else { // SOLD_OUT
            return false;
        }
    }

    public boolean ejectCoin() {
        if (state == State.READY) {
            hasCoin = false;
            state = State.IDLE;
            return true;
        } else {
            return false;
        }
    }

    public boolean turnCrank() {
        if (state == State.READY) {
            hasCoin = false;
            gumballs--;
            if (gumballs == 0) {
                state = State.SOLD_OUT;
            } else {
                state = State.IDLE;
            }
            return true;
        } else {
            return false;
        }
    }

    public boolean refill(int count) {
        if (count <= 0) return false;
        gumballs += count;
        if (state == State.SOLD_OUT) {
            state = State.IDLE;
        }
        return true;
    }
}
