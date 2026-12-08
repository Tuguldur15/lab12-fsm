package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ExplorerTest {

    private enum Event { INSERT_COIN, EJECT_COIN, TURN_CRANK, REFILL }

    @Test
    void testBoundedModelChecking() {
        Event[] events = Event.values();
        int[] initialGumballOptions = {0, 1, 3};

        int totalExecutions = 0;
        int violationsCount = 0;
        String shortestCounterexample = null;

        for (int depth = 0; depth <= 5; depth++) {
            List<List<Event>> sequences = generateSequences(events, depth);
            for (int initGumballs : initialGumballOptions) {
                for (List<Event> seq : sequences) {
                    GumballMachine m = new GumballMachine(initGumballs);
                    for (Event e : seq) {
                        applyEvent(m, e);
                    }
                    totalExecutions++;

                    String violation = checkInvariants(m);
                    if (violation != null) {
                        violationsCount++;
                        String ce = "initGumballs=" + initGumballs
                                + ", sequence=" + seq
                                + ", violation=" + violation
                                + " (state=" + m.getState()
                                + ", gumballs=" + m.getGumballs()
                                + ", hasCoin=" + m.hasCoin() + ")";
                        System.out.println("VIOLATION: " + ce);
                        if (shortestCounterexample == null) {
                            shortestCounterexample = ce;
                        }
                    }
                }
            }
        }

        System.out.println("Total executions: " + totalExecutions);
        System.out.println("Violations count: " + violationsCount);
        System.out.println("Shortest counterexample: " + shortestCounterexample);

        assertEquals(0, violationsCount,
                "Invariant violations found! Shortest counterexample: " + shortestCounterexample);
    }

    private List<List<Event>> generateSequences(Event[] events, int depth) {
        List<List<Event>> result = new ArrayList<>();
        List<Event> current = new ArrayList<>();
        buildSequences(events, depth, current, result);
        return result;
    }

    private void buildSequences(Event[] events, int remaining, List<Event> current, List<List<Event>> result) {
        if (remaining == 0) {
            result.add(new ArrayList<>(current));
            return;
        }
        for (Event e : events) {
            current.add(e);
            buildSequences(events, remaining - 1, current, result);
            current.remove(current.size() - 1);
        }
    }

    private void applyEvent(GumballMachine m, Event e) {
        switch (e) {
            case INSERT_COIN -> m.insertCoin();
            case EJECT_COIN -> m.ejectCoin();
            case TURN_CRANK -> m.turnCrank();
            case REFILL -> m.refill(2);
        }
    }

    private String checkInvariants(GumballMachine m) {
        List<String> broken = new ArrayList<>();
        if (!(m.getGumballs() >= 0)) {
            broken.add("I1 (gumballs >= 0)");
        }
        if (!((m.getState() == GumballMachine.State.SOLD_OUT) == (m.getGumballs() == 0))) {
            broken.add("I2 (state == SOLD_OUT <=> gumballs == 0)");
        }
        if (!(m.hasCoin() == (m.getState() == GumballMachine.State.READY))) {
            broken.add("I3 (hasCoin == true <=> state == READY)");
        }
        return broken.isEmpty() ? null : String.join(", ", broken);
    }
}
