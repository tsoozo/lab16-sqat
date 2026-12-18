# Лаб 16 — Эцсийн нэгтгэсэн даалгавар

**F.CSA313 Программ хангамжийн чанарын баталгаа ба туршилт (2026 намар)**

- Овог нэр: Б.Хишигцогзол
- Оюутны код: B222270834

## Орчин (`results/versions.txt`)

```
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)
[1mApache Maven 3.9.12[m
Maven home: /usr/share/maven
Java version: 17.0.21.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.18.58.1-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

Кино театрын тасалбарын үнийн логик (`TicketPricing`) — спецификацитай, гэхдээ хэрэгжүүлэлтэд хэд хэдэн алдаа нуугдсан байсан.

## Урсгал

1. **Тест дизайн** — [test-design.md](test-design.md): EP ангиуд (E1–E6, F1–F6), BVA зааг утгууд, 24 тестийн төлөвлөгөө. Тестээс ӨМНӨ тусдаа commit-оор орсон (`git log --oneline` дээр `docs: fill test design` нь `test: ...` commit-оос өмнө).
2. **Репо + CI** — branch protection (ruleset), `mvn -B verify` (Checkstyle + тест + JaCoCo 80%). Шууд push татгалзсан нотолгоо: [results/direct-push-rejected.txt](results/direct-push-rejected.txt).
3. **[PR #1](https://github.com/tsoozo/lab16-sqat/pull/1)** — спецификациас тест → улаан CI → алдаа баримтжуулж засах → ногоон CI → merge.
4. **[PR #2](https://github.com/tsoozo/lab16-sqat/pull/2)** — PIT mutation score хэмжиж, property тест нэмсэн.
5. **Review** — PR #1-д `review-checklist.md`-ээр self-review (inline сэтгэгдэл).

## Эхлэлийн байдал (starter)

[results/mvn-verify-start.txt](results/mvn-verify-start.txt): 8 тест ногоон, мөрийн хамралт 100% ([results/jacoco-start.csv](results/jacoco-start.csv), LINE_MISSED = 0).
[results/pit-start.txt](results/pit-start.txt): `Generated 31 mutations Killed 23 (74%)`. Гэвч код 3 алдаатай байсан — 100% хамралт ≠ зөв код.

## Олдсон алдаанууд (PR #1)

Улаан ажиллуулалт: [results/mvn-test-red.txt](results/mvn-test-red.txt) — `Tests run: 32, Failures: 8`.
8 унасан тест нь кодын **3 өөр байрлал**аас үүссэн (унасан тестийн тоо ≠ алдааны тоо).

| Алдаа № | Мөр/код | Спецификаци юу гэдэг | Тест яаж барив | Төрөл |
|---|---|---|---|---|
| 1 | `TicketPricing.java:36` `if (age <= 6)` | 0–5 нас үнэгүй, 6–17 нас 5000 | `basePriceAtBoundaries` [3] basePrice(6): `expected: <5000> but was: <0>` | Зааг (off-by-one, 5/6) |
| 2 | `TicketPricing.java:42` `if (age > 65)` | 65–120 нас 4000 | `basePriceAtBoundaries` [7] basePrice(65): `expected: <4000> but was: <10000>` | Зааг (`>` ба `>=`, 64/65) |
| 3 | `TicketPricing.java:55` `price = price + price / 20;` | weekend бол суурь үнэ дээр **20%** нэмэгдэл (`/ 20` нь 5%) | `weekendSurchargeIsTwentyPercent` [2][3][4]: `expected: <12000> but was: <10500>`; `groupDiscountAtBoundary` [4][5]: `expected: <10200> but was: <8925>`; `discountAppliedAfterSurcharge`: `expected: <5100> but was: <4462>` | Буруу тогтмол (5% ↔ 20%) |

Алдаа 1 → 1 тест, алдаа 2 → 1 тест, алдаа 3 → 6 тест = 8 унасан тест.

Засвар бүр тусдаа commit, зөвхөн `src/main` өөрчлөгдсөн:

| Commit | Засвар | Үлдсэн унасан тест |
|---|---|---|
| `fix: bug #1 ...` | `age <= 6` → `age <= 5` | 7 |
| `fix: bug #2 ...` | `age > 65` → `age >= 65` | 6 |
| `fix: bug #3 ...` | `price / 20` → `price / 5` | 0 |

Засварын дараа: [results/mvn-verify-fixed.txt](results/mvn-verify-fixed.txt) — `Tests run: 32, Failures: 0`, `0 Checkstyle violations`, `All coverage checks have been met`, `BUILD SUCCESS`.

## Mutation testing — PIT (PR #2)

| Үе | Файл | Тест | Generated | Killed | Score |
|---|---|---|---|---|---|
| Starter (алдаатай код, 8 тест) | [results/pit-start.txt](results/pit-start.txt) | 8 | 31 | 23 | 74% |
| PR #2-ын өмнө (PR #1 merge-ийн дараа) | [results/pit-before.txt](results/pit-before.txt) | 32 | 31 | 31 | 100% |
| PR #2-ын дараа | [results/pit-after.txt](results/pit-after.txt) | 35 | 31 | 31 | 100% |

### Starter-ын 8 амьд мутантыг PR #1-ийн аль тест алсан бэ

| Мөр | Мутант | Яагаад starter-т амьд үлдсэн | Алсан тест (PR #1) |
|---|---|---|---|
| 33 | `age < 0` → `age <= 0` (boundary) | 0 насыг хэн ч шалгаагүй | `basePriceAtBoundaries` basePrice(0) = 0 |
| 33 | `age > 120` → `age >= 120` (boundary) | 120 насыг шалгаагүй | `basePriceAtBoundaries` basePrice(120) = 4000 |
| 33 | `age > 120` → `false` (remove conditional) | 121 насыг шалгаагүй | `basePriceRejectsAgeOutsideRange` basePrice(121) |
| 36 | `<=` зааг өөрчлөгдөх | 5/6 заагийг шалгаагүй (3 нас — ангийн дунд) | `basePriceAtBoundaries` basePrice(5), basePrice(6) |
| 39 | `age <= 17` → `age < 17` | 17 насыг шалгаагүй | `basePriceAtBoundaries` basePrice(17) = 5000 |
| 42 | `>`/`>=` зааг өөрчлөгдөх | 65 насыг шалгаагүй (70 — ангийн дунд) | `basePriceAtBoundaries` basePrice(65) = 4000 |
| 55 | `price / k` → `price * k` (math) | `weekendCostsMore` зөвхөн «их байна» гэж шалгадаг сул assert | `weekendSurchargeIsTwentyPercent` (яг 12000, 6000, 4800) |
| 57 | `groupSize >= 10` → `true` (remove conditional) | Зөвхөн 10 хүний бүлгийг шалгасан, 9 буюу 1-ийг биш | `groupDiscountAtBoundary` (30, false, 9) = 10000, (30, false, 1) = 10000 |

### PR #2-т юу нэмсэн, яагаад score өөрчлөгдөөгүй

PR #1-ийн зааг тестүүд аль хэдийн бүх 31 мутантыг алсан тул PR #2-ын өмнө амьд мутант үлдээгүй (`pit-before.txt`: 31/31, 100%).
Тиймээс «амьд мутант алах» тест бичих боломжгүй байсан; оронд нь оролтын бүх мужийг хамарсан 3 шинж чанарын (property) тест нэмсэн:

- `finalPriceIsNeverNegativeNorAboveMax` — 2000 санамсаргүй оролтод (seed 16) үнэ 0–12000 хооронд;
- `groupPriceNeverExceedsSinglePrice` — бүлгийн хөнгөлөлттэй үнэ хөнгөлөлтгүйгээс их биш (seed 17);
- `weekendAddsExactlyTwentyPercentOfBase` — 0–120 бүх насанд weekend = суурь + 20%.

Эдгээр нь score-ийг өөрчлөөгүй (`pit-after.txt`: 31/31, 100%), гэвч ирээдүйн регрессийг (жишээ нь алдаа 3 эргэж орох) нэг зааг утгаас хамааралгүйгээр барина — `weekendAddsExactlyTwentyPercentOfBase` нь starter-ын код дээр шууд унадаг (`age=7 ==> expected: <6000> but was: <5250>`).
100% score нь «PIT-ийн STRONGER багцын мутантуудыг бүгдийг илрүүлдэг» гэсэн утгатай, «алдаагүй» гэсэн үг биш.

## Review

PR #1 дээр `review-checklist.md`-ийн чиглэлээр self-review хийж 3 inline сэтгэгдэл бичсэн (Зөв байдал/Тестүүд, Уншигдах байдал, Дизайн) ба тус бүрд хариулсан — [PR #1 → Files changed](https://github.com/tsoozo/lab16-sqat/pull/1/files).

## Дүгнэлт

Спецификацийн EP ангиудыг тест бичихээс өмнө хүснэгтэлж, BVA-аар анги бүрийн ирмэгийг шалгахад 3 алдаа бүгд илэрсэн.
Алдаа 1 ба 2 нь яг зааг дээр (5/6, 64/65) амьдардаг off-by-one алдаа байсан тул зөвхөн BVA-ийн зааг утгууд л барьсан.
Алдаа 3 нь буруу тогтмол (5% ↔ 20%) байсан бөгөөд үүнийг утгыг яг тулгасан assert (`assertEquals(12000, ...)`) барьсан.
Starter-ын 8 «ногоон» тест юу ч олоогүйн шалтгаан нь бүгд ангийн ДУНДААС утга авсан (3, 12, 30, 70 нас), нэг нь чиглэл л шалгадаг сул assert байсан.
Тэдгээр нь мөрийн хамралт 100% өгсөн ч алдаатай кодын бүх мөрийг «дайраад өнгөрсөн» л бөгөөд мөрийн үр дүнг шалгаагүй.
Mutation score (74%) нь энэ сул талыг шууд харуулсан: 8 амьд мутант бүгд зааг эсвэл яг утга шалгаагүй газарт байсан.
Өөрөөр хэлбэл хамралт «код ажилласан уу» гэж хэмждэг бол mutation score «тест өөрчлөлтийг барьж чадах уу» гэж хэмждэг.
Bug бүрийг тусдаа commit-оор зассан нь git log-оос аль засвар аль тестийг ногоон болгосныг (8 → 7 → 6 → 0) харах боломж олгосон.
Бодит ажилд би шинэ функц бүрт эхлээд спецификациас EP/BVA хүснэгт гаргаж, тестийг түрүүлж бичин (улаан CI), дараа нь засаж, PIT-ийг CI-ийн нэмэлт хаалга болгон хэрэглэнэ.
Branch protection ба PR review нь энэ урсгалыг «хэн нэгэн шууд main руу түлхэх» эрсдэлээс хамгаалдаг.
