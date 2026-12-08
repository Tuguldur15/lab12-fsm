# Лаборатори №12: Загварт суурилсан тест ба мини model checker

- **Оюутны нэр:** Түвшинтөгс Төгөлдөр
- **Оюутны код:** b242270050
- **Java хувилбар:**
  ```text
  java version "25.0.2" 2026-01-20 LTS
  Java(TM) SE Runtime Environment (build 25.0.2+10-LTS-69)
  Java HotSpot(TM) 64-Bit Server VM (build 25.0.2+10-LTS-69, mixed mode, sharing)
  ```
- **Maven хувилбар:**
  ```text
  Apache Maven 3.10.0 (c43a36b8d67be7e0805a411bc0898af1a51f5472)
  Maven home: /opt/homebrew/Cellar/maven/3.10.0/libexec
  Java version: 27.0.1.0.3, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk/27.0.1.0.3/libexec/openjdk.jdk/Contents/Home
  Default locale: en_MN, platform encoding: UTF-8, time zone: Asia/Ulaanbaatar
  OS name: "mac os x", version: "26.0", arch: "aarch64", family: "mac"
  ```

---

## 1. FSM Mermaid Диаграм (Хэсэг A)

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / hasCoin=false (false)
    IDLE --> IDLE : turnCrank / gumballs unchanged (false)
    IDLE --> IDLE : refill(n > 0) / gumballs += n (true)
    IDLE --> IDLE : refill(n <= 0) / gumballs unchanged (false)

    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> READY : insertCoin / hasCoin=true (false)
    READY --> IDLE : turnCrank [gumballs > 1] / gumballs--, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / gumballs=0, hasCoin=false (true)
    READY --> READY : refill(n > 0) / gumballs += n (true)
    READY --> READY : refill(n <= 0) / gumballs unchanged (false)

    SOLD_OUT --> SOLD_OUT : insertCoin / state=SOLD_OUT (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / state=SOLD_OUT (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / state=SOLD_OUT (false)
    SOLD_OUT --> IDLE : refill(n > 0) / gumballs += n, state=IDLE (true)
    SOLD_OUT --> SOLD_OUT : refill(n <= 0) / gumballs unchanged (false)
```

---

## 2. Шилжилтийн Хүснэгт ба Тестийн Үр дүн (Хэсэг B)

| № | Эх төлөв | Event | Guard / Нөхцөл | Очих төлөв | Тестийн нэр (`GumballMachineTest.java`) |
| -- | -------------- | ------------ | --------------- | ---------- | --------------------------------------------- |
| 1 | `[*]` (`n > 0`) | constructor | `n > 0` | `IDLE` | `init_gumballsPositive_startsInIdle` |
| 2 | `[*]` (`n == 0`) | constructor | `n == 0` | `SOLD_OUT` | `init_gumballsZero_startsInSoldOut` |
| 3 | `IDLE` | `insertCoin` | - | `READY` | `idle_insertCoin_transitionsToReady` |
| 4 | `IDLE` | `ejectCoin` | - | `IDLE` | `idle_ejectCoin_staysInIdle` |
| 5 | `IDLE` | `turnCrank` | - | `IDLE` | `idle_turnCrank_staysInIdle` |
| 6 | `IDLE` | `refill` | `n > 0` | `IDLE` | `idle_refillPositive_staysInIdleAndIncreases` |
| 7 | `READY` | `ejectCoin` | - | `IDLE` | `ready_ejectCoin_transitionsToIdle` |
| 8 | `READY` | `insertCoin` | - | `READY` | `ready_insertCoin_staysInReady` |
| 9 | `READY` | `turnCrank` | `gumballs > 1` | `IDLE` | `ready_turnCrankMultiple_transitionsToIdle` |
| 10 | `READY` | `turnCrank` | `gumballs == 1` | `SOLD_OUT` | `ready_turnCrankLast_transitionsToSoldOut` |
| 11 | `READY` | `refill` | `n > 0` | `READY` | `ready_refillPositive_staysInReady` |
| 12 | `SOLD_OUT` | `insertCoin` | - | `SOLD_OUT` | `soldOut_insertCoin_staysInSoldOut` |
| 13 | `SOLD_OUT` | `ejectCoin` | - | `SOLD_OUT` | `soldOut_ejectCoin_staysInSoldOut` |
| 14 | `SOLD_OUT` | `turnCrank` | - | `SOLD_OUT` | `soldOut_turnCrank_staysInSoldOut` |
| 15 | `SOLD_OUT` | `refill` | `n > 0` | `IDLE` | `soldOut_refillPositive_transitionsToIdle` |

- **`results/mvn-test-B.txt` дэх `Tests run` тоо:** 15 (бүгд амжилттай / ногоон гарсан).
- **Юу баталж чадах вэ / чадахгүй вэ:** Загварт заасан төлөв шилжилтүүд болон буцаах утга, бохьны тоо, төлөвийн өөрчлөлтийг баталж чадна. Харин `hasCoin` талбарын далд өөрчлөлт (`I3` инвариант) болон урт дарааллуудыг бүрэн шалгаж чадахгүй.

---

## 3. Мини Bounded Model Checker-ийн Үр дүн (Хэсэг C)

- **`results/checker-bug.txt` үзүүлэлт:** нийт гүйцэтгэл `4095`, зөрчилтэй дарааллын тоо `196`.
- **Хамгийн богино сөрөг жишээ:** `initGumballs=1`, дараалал `[INSERT_COIN, TURN_CRANK]` (урт 2), зөрчигдсөн инвариант `I3 (hasCoin == true <=> state == READY)` (`state=SOLD_OUT, gumballs=0, hasCoin=true`).
- **Яагаад Хэсэг B-гийн тестүүд алдсан бэ:** Шилжилтийн тестүүд тусдаа алхам бүрийн төлөв болон буцаах утгыг шалгасан ч `SOLD_OUT` төлөвт орох үед `hasCoin` зөв цэвэрлэгдсэн эсэхийг `I3` инвариант шиг бүх дараалал дээр шалгаагүй.

---

## 4. Алдаа Засах ба Дахин Баталгаажуулах (Хэсэг D)

- **Регресс тест (`results/mvn-test-regression-red.txt` -> `results/mvn-test-final.txt`):** Регресс тест засварын өмнө унасан (`results/mvn-test-regression-red.txt`), харин засварын дараа `mvn clean test` (`results/mvn-test-final.txt`) бүх тестээр ногоон гарсан.
- **Засварын өөрчлөлт (`src/main/java/mn/edu/must/sqat/GumballMachine.java`):** `SOLD_OUT` нөхцөлд `hasCoin` талбарыг `true` болгодог алдаатай үйлдлийг арилгаж, `I3` инвариантыг хадгалдаг болгосон.
- **Цэвэр checker (`results/checker-clean.txt`):** Нийт шалгасан гүйцэтгэл `4095`, зөрчилтэй дарааллын тоо `0`.
- **«Гүн 5-д зөрчилгүй» нь баталгаа мөн үү:** Энэ нь зөвхөн `0..5` гүн, `{0, 1, 3}` анхны утга ба `refill(2)` үйлдлийн хүрээнд `I1–I3` инвариант зөрчигдөөгүйг харуулах хязгаарлагдмал баталгаажуулалт бөгөөд илүү урт дараалал эсвэл өөр нөхцөлд алдаа гарахгүй гэсэн бүрэн баталгаа биш юм.

---

## 5. Дүгнэлт

Загвараас тест гаргах нь төлөв шилжилт, guard нөхцөл болон үйлдлүүдийг системтэй бүрхэж, хүлээгдэж буй зан төлөвийг шалгахад чухал ач холбогдолтой байсан. Харин bounded model checking болон инвариант шалгалт нь олон боломжит дарааллыг автоматаар шалгаж, нэгж тестийн assertion-д орхигдсон `I3` инвариантын зөрчлийг богино сөрөг жишээтэй нь хамт илрүүлсэн. Хоёуланг нь хослуулснаар төлөв шилжилтийн зөв эсэх болон инвариантын тогтвортой байдлыг зэрэг баталгаажуулж чадлаа. Хэрэв илүү олон хувьсагч, зэрэгцээ/хуваарилагдсан систем эсвэл temporal шинж чанар шалгах шаардлага гарвал TLA+ зэрэг формал загварчлалын багаж нь төлөвийн орон зайг илүү өргөн хүрээнд шинжилж энэ ажлыг «том» болгодог.
