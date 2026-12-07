package mn.edu.must.sqat;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Хэсэг C: мини bounded model checker.
 * Гүн 0..5 хүртэлх БҮХ event-ийн дарааллыг 3 өөр эхлэлээс гүйцэтгэж,
 * дараалал бүрийн төгсгөлд I1-I3 инвариантыг шалгана.
 * Гүнийг өсгөж хайдаг (iterative deepening) тул анхны зөрчил = хамгийн богино.
 */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIAL = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            default -> m.refill(2);
        }
    }

    /** Зөрчигдсөн инвариантын нэр, зөрчилгүй бол null. */
    static String violated(GumballMachine m) {
        if (!(m.getGumballs() >= 0)) return "I1 (gumballs >= 0)";
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) return "I2 (SOLD_OUT <=> gumballs == 0)";
        if (m.hasCoin() != (m.getState() == State.READY)) return "I3 (hasCoin <=> READY)";
        return null;
    }

    static String describe(int[] seq) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < seq.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(EVENTS[seq[i]]);
        }
        return sb.append("]").toString();
    }

    @Test
    void allSequencesUpToDepth5_keepInvariants() {
        long total = 0, nonEmpty = 0, violations = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            long depthRuns = 0, depthViol = 0;
            int combos = (int) Math.pow(EVENTS.length, depth);
            for (int g0 : INITIAL) {
                for (int code = 0; code < combos; code++) {
                    int[] seq = new int[depth];
                    for (int i = depth - 1, c = code; i >= 0; i--, c /= EVENTS.length) {
                        seq[i] = c % EVENTS.length;
                    }
                    GumballMachine m = new GumballMachine(g0);
                    for (int e : seq) apply(m, e);

                    total++;
                    depthRuns++;
                    if (depth > 0) nonEmpty++;

                    String bad = violated(m);
                    if (bad != null) {
                        violations++;
                        depthViol++;
                        if (shortest == null) {
                            shortest = "эхний бохь=" + g0 + ", дараалал=" + describe(seq)
                                    + " (урт " + depth + "), зөрчил: " + bad
                                    + " -> state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs();
                        }
                    }
                }
            }
            System.out.printf("гүн %d: %d гүйцэтгэл, %d зөрчилтэй%n", depth, depthRuns, depthViol);
        }

        System.out.println("НИЙТ шалгасан гүйцэтгэл: " + total + " (хоосон дарааллыг тооцохгүй бол " + nonEmpty + ")");
        System.out.println("Зөрчилтэй гүйцэтгэл: " + violations);
        System.out.println(shortest == null
                ? "Гүн " + MAX_DEPTH + " хүртэл зөрчилгүй."
                : "ХАМГИЙН БОГИНО СӨРӨГ ЖИШЭЭ: " + shortest);

        assertEquals(0, violations, "Инвариант зөрчигдсөн: " + shortest);
    }
}
