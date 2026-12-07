# Лаб 12 — Загварт суурилсан тест ба мини model checker

- **Овог нэр:** Д. Баттөмөр
- **Оюутны код:** B242270025
- **Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

## Орчин

```
$ java -version
openjdk version "21.0.13" 2026-10-20
OpenJDK Runtime Environment (build 21.0.13+9-1-deb13u2-Debian)
OpenJDK 64-Bit Server VM (build 21.0.13+9-1-deb13u2-Debian, mixed mode, sharing)
```

```
$ mvn -version
Apache Maven 3.9.9
Maven home: /usr/share/maven
Java version: 21.0.13, vendor: Debian, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.12.107+deb13-amd64", arch: "amd64", family: "unix"
```

---

## Хэсэг A: FSM (Mermaid)

`GumballMachine.java`-гийн толгойн спецификациас зурсан. 3 төлөв × 4 event = 12, үүн дээр `READY + turnCrank` guard-аараа хоёр шилжилт болж нийт **13 шилжилт** (IDLE 4, READY 5, SOLD_OUT 4) + **эхлэлийн 2**. Өөр рүүгээ буцах (үл тоомсорлогдох) шилжилтүүдийг ч оруулсан. Шошго: `event [guard] / activity (буцаах утга)`.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]
    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n (true)
    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false (true)
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)
    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
```

`refill(n)` [n <= 0] нь аль ч төлөвт өөрчлөлтгүй, `false` буцаана (хүснэгтэд тусдаа мөрөөр тэмдэглэсэн).

---

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

`src/test/java/mn/edu/must/sqat/GumballMachineTest.java` — шилжилт бүрд нэг тест.

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| S1 | [*] | `new GumballMachine(n)` | n > 0 | IDLE | `init_positiveGumballs_startsIdle` |
| S2 | [*] | `new GumballMachine(n)` | n == 0 | SOLD_OUT | `init_zeroGumballs_startsSoldOut` |
| 1 | IDLE | `insertCoin` | — | READY | `idle_insertCoin_goesReady` |
| 2 | IDLE | `ejectCoin` | — | IDLE (false) | `idle_ejectCoin_ignored` |
| 3 | IDLE | `turnCrank` | — | IDLE (false) | `idle_turnCrank_ignored` |
| 4 | IDLE | `refill(n)` | n > 0 | IDLE | `idle_refill_staysIdle` |
| 5 | READY | `insertCoin` | — | READY (false) | `ready_insertCoin_ignored` |
| 6 | READY | `ejectCoin` | — | IDLE | `ready_ejectCoin_goesIdle` |
| 7 | READY | `turnCrank` | gumballs > 1 | IDLE | `ready_turnCrank_moreThanOne_goesIdle` |
| 8 | READY | `turnCrank` | gumballs == 1 | SOLD_OUT | `ready_turnCrank_lastGumball_goesSoldOut` |
| 9 | READY | `refill(n)` | n > 0 | READY | `ready_refill_staysReady` |
| 10 | SOLD_OUT | `insertCoin` | — | SOLD_OUT (false) | `soldOut_insertCoin_rejected` |
| 11 | SOLD_OUT | `ejectCoin` | — | SOLD_OUT (false) | `soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | `turnCrank` | — | SOLD_OUT (false) | `soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | `refill(n)` | n > 0 | IDLE | `soldOut_refill_goesIdle` |
| — | дурын | `refill(n)` | n <= 0 | өөрчлөлтгүй (false) | `anyState_refillNonPositive_ignored` |

Тест бүр: тухайн төлөвт хүргэх богино бэлтгэл (`idle()`, `ready()`, `soldOut()`) → event → очих төлөв, буцаах утга, үлдэгдэл/dispensed-ийг assert хийнэ.

```bash
mvn clean test 2>&1 | tee results/mvn-test-B.txt
```

`results/mvn-test-B.txt`:

```
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**Тэмдэглэл — юу батлав, юу батлаж чадсангүй:** 16 тест бүгд ногоон гарсан нь загварын 13 шилжилт + эхлэлийн 2 бүгд дор хаяж нэг удаа ажиллаж, тестэд шалгасан талбарууд (төлөв, буцаах утга, үлдэгдэл, dispensed) спецификацитай таарч байгааг батална. Гэхдээ шилжилт бүрийг *нэг* бэлтгэлээс, *нэг* удаа шалгадаг тул шилжилтүүдийн дараалал (жишээ нь сүүлийн бохь зарсны дараа юу болох) болон тестэд assert хийгээгүй талбарууд (`turnCrank`-ийн тестүүдэд `hasCoin`) зөв эсэхийг батлахгүй. Өөрөөр хэлбэл "бүх шилжилт хамрагдсан" нь "инвариант ямар ч дараалалд хадгалагдана" гэсэн үг биш.

---

## Хэсэг C: Мини bounded model checker

`src/test/java/mn/edu/must/sqat/ExplorerTest.java` — JUnit тест. Event-үүд `[insertCoin, ejectCoin, turnCrank, refill(2)]`, эхний бохь `{0, 1, 3}`, гүнийг 0-ээс 5 хүртэл **өсгөж** (iterative deepening) бүх дарааллыг гүйцэтгээд төгсгөлд нь I1–I3-ыг шалгана. Зөрчил олдсон ч хайлтыг зогсоохгүй, харин эхний (= хамгийн богино) зөрчлийг хадгална. Төгсгөлд `assertEquals(0, violations)`.

```bash
mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-bug.txt
```

`results/checker-bug.txt`:

```
гүн 0: 3 гүйцэтгэл, 0 зөрчилтэй
гүн 1: 12 гүйцэтгэл, 0 зөрчилтэй
гүн 2: 48 гүйцэтгэл, 1 зөрчилтэй
гүн 3: 192 гүйцэтгэл, 7 зөрчилтэй
гүн 4: 768 гүйцэтгэл, 35 зөрчилтэй
гүн 5: 3072 гүйцэтгэл, 153 зөрчилтэй
НИЙТ шалгасан гүйцэтгэл: 4095 (хоосон дарааллыг тооцохгүй бол 4092)
Зөрчилтэй гүйцэтгэл: 196
ХАМГИЙН БОГИНО СӨРӨГ ЖИШЭЭ: эхний бохь=1, дараалал=[insertCoin, turnCrank] (урт 2), зөрчил: I3 (hasCoin <=> READY) -> state=SOLD_OUT, hasCoin=true, gumballs=0
...
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

- Нийт: **4095** гүйцэтгэл (1365 дараалал × 3 эхлэл; хоосныг хасвал 4092).
- Зөрчилтэй: **196** гүйцэтгэл.
- **Хамгийн богино сөрөг жишээ:** эхний бохь = 1, `insertCoin → turnCrank` (2 алхам). Машин `SOLD_OUT` төлөвт орсон ч `hasCoin == true` хэвээр → **I3** (`hasCoin <=> READY`) зөрчигдөнө.

**Хэсэг B яагаад алдсан бэ:** Яг энэ шилжилтийг (№8, `ready_turnCrank_lastGumball_goesSoldOut`) B-д тестэлсэн — бэлтгэл нь мөн `new GumballMachine(1)` + `insertCoin`, дараа нь `turnCrank`. Гэвч тест зөвхөн очих төлөв (`SOLD_OUT`), буцаах утга, үлдэгдэл (0), dispensed (1)-ийг шалгасан бөгөөд `hasCoin`-ийг assert хийгээгүй. Шилжилтийн хамралт нь "шилжилт ажилласан уу" гэдгийг л шаарддаг тул тестэд бичээгүй талбарын алдааг барихгүй; харин checker нь шилжилт бүрийн дараа *бүх* инвариантыг шалгадаг тул шууд олсон.

---

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

### D1 — Регресс тест (засахаас өмнө улаан)

Сөрөг жишээнээс харахад `turnCrank()` нь сүүлийн бохийг зарж `SOLD_OUT` руу шилжихдээ `hasCoin`-ийг цэвэрлэхээ **мартсан** (`hasCoin = false` зөвхөн `gumballs > 0` салаанд байна). Засахаасаа өмнө сөрөг жишээг энгийн JUnit тест болгон нэмсэн:

```java
@Test
void regression_lastGumballSold_coinIsCleared() {
    GumballMachine m = new GumballMachine(1);
    assertTrue(m.insertCoin());
    assertTrue(m.turnCrank());
    assertEquals(State.SOLD_OUT, m.getState());
    assertEquals(0, m.getGumballs());
    assertFalse(m.hasCoin(), "SOLD_OUT төлөвт зоос үлдэх ёсгүй (I3)");
}
```

```bash
mvn test -Dtest=GumballMachineTest 2>&1 | tee results/mvn-test-regression-red.txt
```

`results/mvn-test-regression-red.txt`:

```
[ERROR]   GumballMachineTest.regression_lastGumballSold_coinIsCleared:194 SOLD_OUT төлөвт зоос үлдэх ёсгүй (I3) ==> expected: <false> but was: <true>
[ERROR] Tests run: 17, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

### D2 — Засвар

`src/main` зөвхөн энэ commit-д өөрчлөгдсөн:

```diff
@@ -60,8 +60,8 @@
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;          // зоос бохь болж хувирсан — аль ч салаанд арилна
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

```bash
mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-clean.txt
mvn clean test 2>&1 | tee results/mvn-test-final.txt
```

`results/checker-clean.txt`:

```
НИЙТ шалгасан гүйцэтгэл: 4095 (хоосон дарааллыг тооцохгүй бол 4092)
Зөрчилтэй гүйцэтгэл: 0
Гүн 5 хүртэл зөрчилгүй.
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

`results/mvn-test-final.txt` (регресс тест орсон бүх тест):

```
[INFO] Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Регресс тест: улаан (`mvn-test-regression-red.txt`) → ногоон (`mvn-test-final.txt`).

**"Гүн 5-д зөрчилгүй" нь баталгаа мөн үү?** Үгүй — энэ нь зөвхөн *шалгасан* орон зайн баталгаа: 3 эхний утга (0, 1, 3), 4 event (`refill` зөвхөн 2-оор), 5 хүртэлх урттай дараалал дотор I1–I3 зөрчигдөхгүй гэдгийг л баталж байна. 6+ алхамтай дараалал, өөр эхний бохь, `refill(n)`-ийн өөр утга эсвэл бидний бичээгүй инвариант (жишээ нь `dispensed` + `gumballs` хадгалагдах) дээр алдаа байж болно. Энэ машины төлөвийн орон зай жижиг тул бодит алдаа ихэвчлэн богино дараалалд гарна гэсэн "жижиг хамрах хүрээний таамаглал" (small scope hypothesis) дээр л итгэл тулгуурлана.

---

## Дүгнэлт

Загвараас тест гаргах арга (Хэсэг B) нь FSM-ийн 13 шилжилт + эхлэлийн 2-ыг тус бүр нэг тестээр хамруулж, загвар ба кодын шилжилт бүр нийцэж байгааг системтэйгээр харуулсан. Гэвч тестүүд бүгд ногоон байхад кодонд алдаа байсан — учир нь шилжилт бүрийг нэг л нөхцөлд шалгадаг бөгөөд тестэд бичээгүй талбарыг (`hasCoin`) огт харахгүй. Инвариант шалгах арга (Хэсэг C) нь харин гүн 5 хүртэлх бүх 4095 гүйцэтгэлийн дараа I1–I3-ыг шалгаж, 196 зөрчлийг олж, хамгийн богино 2 алхамтай сөрөг жишээг автоматаар гаргасан. Тест нь "сонгосон жишээнүүд зөв" гэдгийг, bounded model checking нь "хязгаарын доторх *бүх* зан төлөв инвариантыг хадгална" гэдгийг харуулдаг тул хоёулаа хэрэгтэй: загвар тест нь шилжилтийн зөв утгыг, инвариант нь бүх дарааллын аюулгүй байдлыг хянана. Олдсон сөрөг жишээг регресс тест болгож үлдээснээр ирээдүйд ижил алдаа дахин гарахаас хамгаална. TLA+ (TLC model checker) шиг багаж нь энэ лабын Хэсэг C-г "том" болгодог: бидний гараар бичсэн 30 мөрийн давталтын оронд систем, инвариантыг албан ёсны хэлээр тодорхойлоод, төлөвүүдийг давхардалгүй (state hashing) хайж, хамаагүй их төлөвийн орон зай, параллель процесс, liveness шинж чанар (жишээ нь "зоос хийсэн бол эцэст нь бохь эсвэл зоосоо авна") зэргийг шалгаж, сөрөг жишээг алхам алхмаар гаргаж өгдөг. Мөн Хэсэг A-гийн диаграмыг зөвхөн зураг биш, шалгагдах загвар болгодог.

---

## Нэмэлт даалгавар (AI өнцөг)

Кодын толгойн спецификацийг AI туслахад өгч (1) "Mermaid stateDiagram гарга", (2) "энэ машинд байж болох инвариантуудыг санал болго" гэж хүссэн. AI-ийн хариу: `ai-experiment/ai-diagram.md`. AI-ийн шинэ инвариантуудыг өөрийн checker-тэй ижил аргаар (гүн 0–5, эхний бохь 0/1/3, 4095 гүйцэтгэл) шалгасан: `ai-experiment/AiInvariantTest.java`, гаралт `ai-experiment/ai-invariants-output.txt`.

| Шалгуур | AI-ийн диаграм | Миний диаграм (Хэсэг A) |
|---|---|---|
| Шилжилт | 13-ыг бүгд агуулсан ч `IDLE`, `SOLD_OUT`-ийн `ejectCoin, turnCrank`-ийг нэг сум болгон нэгтгэсэн (11 сум) | 13 тусдаа сум + эхлэлийн 2 |
| Зохиосон шилжилт | `[*] --> [*] : n < 0 throws` — exception бол төлөвийн шилжилт биш | байхгүй |
| Guard | `turnCrank [gumballs > 0 after dispense]` — утга нь зөв ч guard-ыг event-ийн *дараах* утгаар бичсэн | `[gumballs > 1]` / `[gumballs == 1]` — event-ийн өмнөх нөхцөл |
| Үл тоомсорлогдох шилжилт | бүгдийг санасан (READY+insertCoin, SOLD_OUT-ийн 3) | бүгд |
| `refill(n <= 0)` | огт дурдаагүй | хүснэгтэд тэмдэглэсэн |

| AI-ийн инвариант | Starter (алдаатай) | D2 (зассан) | Шинэ утгатай юу? |
|---|---|---|---|
| I4 `READY ⇒ gumballs > 0` | 0 зөрчил | 0 | Үгүй — I2, I3-аас гарна |
| I5 `SOLD_OUT ⇒ !hasCoin` | 133 зөрчил | 0 | Үгүй — I3-ын нэг тал |
| I6 `IDLE ⇒ gumballs > 0 && !hasCoin` | 63 зөрчил | 0 | Үгүй — I2 + I3 |
| I7 `dispensed >= 0` | 0 | 0 | Тийм, гэхдээ энгийн |
| I8 `gumballs + dispensed == init + refills` | 0 | 0 | **Тийм** — бохь хадгалагдах хууль |
| I12 `!(hasCoin && gumballs == 0)` | 133 зөрчил | 0 | Үгүй — I5-тай ижил |

**Дүгнэлт:** AI-ийн диаграм 13 шилжилтийн утгыг бүгд агуулсан ч хоёр event-ийг нэг сум болгон нэгтгэснээр "шилжилт бүр тусдаа" гэсэн загвараас тест гаргах зарчимд шууд ашиглахад тохиромжгүй болсон. Мөн `n < 0` exception-ийг `[*] --> [*]` шилжилт болгон зохиосон бөгөөд `refill(n <= 0)`-ийг огт мартсан. Guard-ыг "dispense хийсний дараах үлдэгдэл"-ээр бичсэн нь утгаараа зөв ч лекцийн `event [guard]` хэлбэрт (event-ийн өмнөх нөхцөл) нийцэхгүй. Үл тоомсорлогдох шилжилтүүдийг бүгдийг нь санасан нь сайн. AI 13 инвариант санал болгосны ихэнх нь I1–I3-ын давталт эсвэл тэдгээрээс гарах үр дагавар байсан — checker-ээр шалгахад I5 (133) + I6 (63) = 196 нь яг I3-ын 196 зөрчилтэй давхацсан. Ганц бодит шинэ инвариант нь I8 `gumballs + dispensed == init + refills` (бохь алдагдахгүй/үүсэхгүй) бөгөөд энэ нь ghost хувьсагч шаарддаг, энэ кодонд зөрчигдөөгүй. Иймд AI нь инвариантын санаа гаргахад тустай ч санал бүрийг өөрийн checker-ээр шалгаж, давхардлыг ялгах ажлыг хүн хийх ёстой.
