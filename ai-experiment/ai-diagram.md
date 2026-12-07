# AI-ийн гаргасан Mermaid диаграм (спецификацаас)

```mermaid
stateDiagram-v2
    [*] --> IDLE: new GumballMachine(n), n > 0
    [*] --> SOLD_OUT: new GumballMachine(0)
    [*] --> [*]: n < 0 throws IllegalArgumentException

    IDLE --> READY: insertCoin / accept coin (true)
    IDLE --> IDLE: ejectCoin, turnCrank / ignored (false)

    READY --> READY: insertCoin / ignored, extra coin returned (false)
    READY --> IDLE: ejectCoin / coin returned (true)
    READY --> IDLE: turnCrank [gumballs > 0 after dispense] / dispense gumball (true)
    READY --> SOLD_OUT: turnCrank [gumballs == 0 after dispense] / dispense gumball (true)

    SOLD_OUT --> SOLD_OUT: insertCoin / coin returned immediately (false)
    SOLD_OUT --> SOLD_OUT: ejectCoin, turnCrank / ignored (false)

    SOLD_OUT --> IDLE: refill(n > 0) / gumballs += n (true)
    IDLE --> IDLE: refill(n > 0) / gumballs += n (true)
    READY --> READY: refill(n > 0) / gumballs += n (true)
```

## AI-ийн санал болгосон инвариантууд

1. `gumballs >= 0` (= I1)
2. `(state == SOLD_OUT) == (gumballs == 0)` (= I2)
3. `hasCoin == (state == READY)` (= I3)
4. `state == READY ==> gumballs > 0`
5. `state == SOLD_OUT ==> !hasCoin`
6. `state == IDLE ==> (gumballs > 0 && !hasCoin)`
7. `dispensed >= 0`
8. `gumballs + dispensed == init + refills` (init, refills — ghost хувьсагч)
9. `dispensed <= init + refills`
10. `state ∈ {IDLE, READY, SOLD_OUT}`
11. `init >= 0`
12. `!(hasCoin && gumballs == 0)`
13. `init == 0 && refills == 0 ==> (state == SOLD_OUT && dispensed == 0)`
