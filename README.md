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
3. **PR #1** — спецификациас тест → улаан → алдаа баримтжуулж засах → ногоон.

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
