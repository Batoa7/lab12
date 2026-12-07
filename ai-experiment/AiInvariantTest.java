package mn.edu.must.sqat;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

class AiInvariantTest {
    @Test
    void run() {
        String[] names = {"I4 READY=>gumballs>0", "I5 SOLD_OUT=>!hasCoin", "I6 IDLE=>gumballs>0&&!hasCoin",
                "I7 dispensed>=0", "I8 gumballs+dispensed==init+refills", "I12 !(hasCoin&&gumballs==0)"};
        long[] viol = new long[names.length];
        long total = 0;
        for (int d = 0; d <= 5; d++)
            for (int g0 : new int[]{0, 1, 3})
                for (int code = 0; code < Math.pow(4, d); code++) {
                    GumballMachine m = new GumballMachine(g0);
                    int refills = 0, c = code;
                    for (int i = 0; i < d; i++, c /= 4) {
                        switch (c % 4) {
                            case 0 -> m.insertCoin();
                            case 1 -> m.ejectCoin();
                            case 2 -> m.turnCrank();
                            default -> { if (m.refill(2)) refills += 2; }
                        }
                    }
                    total++;
                    boolean[] ok = {
                            m.getState() != State.READY || m.getGumballs() > 0,
                            m.getState() != State.SOLD_OUT || !m.hasCoin(),
                            m.getState() != State.IDLE || (m.getGumballs() > 0 && !m.hasCoin()),
                            m.getDispensed() >= 0,
                            m.getGumballs() + m.getDispensed() == g0 + refills,
                            !(m.hasCoin() && m.getGumballs() == 0)};
                    for (int k = 0; k < ok.length; k++) if (!ok[k]) viol[k]++;
                }
        System.out.println("total=" + total);
        for (int k = 0; k < names.length; k++) System.out.println(names[k] + ": " + viol[k] + " зөрчил");
    }
}
