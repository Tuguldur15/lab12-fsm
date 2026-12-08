package mn.edu.must.sqat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GumballMachineTest {

    @Test
    @DisplayName("1. [n > 0] -> IDLE")
    void init_gumballsPositive_startsInIdle() {
        GumballMachine m = new GumballMachine(5);
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    @DisplayName("2. [n == 0] -> SOLD_OUT")
    void init_gumballsZero_startsInSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    @DisplayName("3. IDLE + insertCoin -> READY")
    void idle_insertCoin_transitionsToReady() {
        GumballMachine m = new GumballMachine(5);
        assertTrue(m.insertCoin());
        assertEquals(GumballMachine.State.READY, m.getState());
        assertTrue(m.hasCoin());
    }

    @Test
    @DisplayName("4. IDLE + ejectCoin -> IDLE")
    void idle_ejectCoin_staysInIdle() {
        GumballMachine m = new GumballMachine(5);
        assertFalse(m.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, m.getState());
    }

    @Test
    @DisplayName("5. IDLE + turnCrank -> IDLE")
    void idle_turnCrank_staysInIdle() {
        GumballMachine m = new GumballMachine(5);
        assertFalse(m.turnCrank());
        assertEquals(GumballMachine.State.IDLE, m.getState());
    }

    @Test
    @DisplayName("6. IDLE + refill -> IDLE")
    void idle_refillPositive_staysInIdleAndIncreases() {
        GumballMachine m = new GumballMachine(5);
        assertTrue(m.refill(3));
        assertEquals(8, m.getGumballs());
        assertEquals(GumballMachine.State.IDLE, m.getState());
    }

    @Test
    @DisplayName("7. READY + ejectCoin -> IDLE")
    void ready_ejectCoin_transitionsToIdle() {
        GumballMachine m = new GumballMachine(5);
        m.insertCoin();
        assertTrue(m.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    @DisplayName("8. READY + insertCoin -> READY")
    void ready_insertCoin_staysInReady() {
        GumballMachine m = new GumballMachine(5);
        m.insertCoin();
        assertFalse(m.insertCoin());
        assertEquals(GumballMachine.State.READY, m.getState());
    }

    @Test
    @DisplayName("9. READY + turnCrank [gumballs > 1] -> IDLE")
    void ready_turnCrankMultiple_transitionsToIdle() {
        GumballMachine m = new GumballMachine(5);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(4, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    @Test
    @DisplayName("10. READY + turnCrank [gumballs == 1] -> SOLD_OUT")
    void ready_turnCrankLast_transitionsToSoldOut() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    @Test
    @DisplayName("11. READY + refill -> READY")
    void ready_refillPositive_staysInReady() {
        GumballMachine m = new GumballMachine(5);
        m.insertCoin();
        assertTrue(m.refill(2));
        assertEquals(7, m.getGumballs());
        assertEquals(GumballMachine.State.READY, m.getState());
    }

    @Test
    @DisplayName("12. SOLD_OUT + insertCoin -> SOLD_OUT")
    void soldOut_insertCoin_staysInSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
    }

    @Test
    @DisplayName("13. SOLD_OUT + ejectCoin -> SOLD_OUT")
    void soldOut_ejectCoin_staysInSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
    }

    @Test
    @DisplayName("14. SOLD_OUT + turnCrank -> SOLD_OUT")
    void soldOut_turnCrank_staysInSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
    }

    @Test
    @DisplayName("15. SOLD_OUT + refill -> IDLE")
    void soldOut_refillPositive_transitionsToIdle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(5));
        assertEquals(5, m.getGumballs());
        assertEquals(GumballMachine.State.IDLE, m.getState());
    }

    @Test
    @DisplayName("Regression: init=1 + [INSERT_COIN, TURN_CRANK] must keep hasCoin=false (I3)")
    void regression_insertCoinThenTurnCrankLast_hasCoinFalse() {
        GumballMachine m = new GumballMachine(1);
        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());
    }
}
