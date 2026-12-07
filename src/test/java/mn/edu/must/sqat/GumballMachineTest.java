package mn.edu.must.sqat;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Хэсэг B: FSM-ийн шилжилт бүрд НЭГ тест (шилжилтийн 100% хамралт).
 * Тест бүр: төлөвт хүргэх бэлтгэл -> event -> assert.
 */
class GumballMachineTest {

    // ---------- Бэлтгэл: машиныг хүссэн төлөвт хүргэх ----------

    private GumballMachine idle(int gumballs) {
        GumballMachine m = new GumballMachine(gumballs);
        assertEquals(State.IDLE, m.getState());
        return m;
    }

    private GumballMachine ready(int gumballs) {
        GumballMachine m = idle(gumballs);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        return m;
    }

    private GumballMachine soldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        return m;
    }

    // ---------- Эхлэлийн шилжилтүүд ----------

    @Test
    void init_positiveGumballs_startsIdle() {            // S1
        GumballMachine m = new GumballMachine(3);
        assertEquals(State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void init_zeroGumballs_startsSoldOut() {             // S2
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(0, m.getGumballs());
    }

    // ---------- IDLE ----------

    @Test
    void idle_insertCoin_goesReady() {                    // T1
        GumballMachine m = idle(3);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void idle_ejectCoin_ignored() {                       // T2
        GumballMachine m = idle(3);
        assertFalse(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void idle_turnCrank_ignored() {                       // T3
        GumballMachine m = idle(3);
        assertFalse(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_refill_staysIdle() {                        // T4
        GumballMachine m = idle(3);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // ---------- READY ----------

    @Test
    void ready_insertCoin_ignored() {                     // T5
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void ready_ejectCoin_goesIdle() {                     // T6
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void ready_turnCrank_moreThanOne_goesIdle() {         // T7
        GumballMachine m = ready(3);
        assertTrue(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_turnCrank_lastGumball_goesSoldOut() {      // T8
        GumballMachine m = ready(1);
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_refill_staysReady() {                      // T9
        GumballMachine m = ready(3);
        assertTrue(m.refill(2));
        assertEquals(State.READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(5, m.getGumballs());
    }

    // ---------- SOLD_OUT ----------

    @Test
    void soldOut_insertCoin_rejected() {                  // T10
        GumballMachine m = soldOut();
        assertFalse(m.insertCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void soldOut_ejectCoin_ignored() {                    // T11
        GumballMachine m = soldOut();
        assertFalse(m.ejectCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    @Test
    void soldOut_turnCrank_ignored() {                    // T12
        GumballMachine m = soldOut();
        assertFalse(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_refill_goesIdle() {                      // T13
        GumballMachine m = soldOut();
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
    }

    // ---------- refill(n <= 0): ямар ч төлөвт өөрчлөлтгүй ----------

    @Test
    void anyState_refillNonPositive_ignored() {           // T14 (refill n<=0)
        GumballMachine m = idle(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    // ---------- Хэсэг D: регресс тест (checker-ийн сөрөг жишээнээс) ----------

    // Сөрөг жишээ: эхний бохь=1, [insertCoin, turnCrank] -> SOLD_OUT боловч hasCoin=true (I3 зөрчил)
    @Test
    void regression_lastGumballSold_coinIsCleared() {
        GumballMachine m = new GumballMachine(1);
        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin(), "SOLD_OUT төлөвт зоос үлдэх ёсгүй (I3)");
    }
}
