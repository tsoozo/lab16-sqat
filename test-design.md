# Лаб 16 — Тест дизайны хүснэгт (Хэсэг 1)

Тест БИЧИХЭЭС ӨМНӨ бөглөв. Үнэний эх сурвалж — `TicketPricing.java`-гийн Javadoc спецификаци.
Хүлээгдэх үр дүн бүрийг зөвхөн спецификациас тооцсон (кодын одоогийн зан төлөвөөс биш).

## 1. Equivalence partitioning — ангиуд

### basePrice(age)

| № | Анги | Муж | Хүлээгдэх үр дүн |
|---|------|-----|------------------|
| E1 | Хүчингүй доод | age < 0 | IllegalArgumentException |
| E2 | Багачууд | 0 <= age <= 5 | 0 |
| E3 | Хүүхэд | 6 <= age <= 17 | 5000 |
| E4 | Том хүн | 18 <= age <= 64 | 10000 |
| E5 | Ахмад | 65 <= age <= 120 | 4000 |
| E6 | Хүчингүй дээд | age > 120 | IllegalArgumentException |

### finalPrice(age, weekend, groupSize) — нэмэлт хэмжигдэхүүнүүд

| № | Анги | Муж/утга | Хүлээгдэх нөлөө |
|---|------|----------|-----------------|
| F1 | Энгийн өдөр | weekend = false | Нэмэгдэлгүй: үнэ = basePrice(age) |
| F2 | Амралтын өдөр | weekend = true | Суурь үнэ дээр 20% нэмэгдэл: base + base × 20 / 100 |
| F3 | Хүчингүй бүлэг | groupSize < 1 | IllegalArgumentException |
| F4 | Жижиг бүлэг / ганцаараа | 1 <= groupSize <= 9 | Хөнгөлөлтгүй |
| F5 | Том бүлэг | groupSize >= 10 | Нэмэгдлийн ДАРААХ үнээс 15% хөнгөлөлт: price × 85 / 100 |
| F6 | Хүчингүй нас (finalPrice-аар) | age < 0 эсвэл age > 120 | basePrice-аас IllegalArgumentException |

Тооцооны жишээ (спецификациас): том хүн 10000 → weekend 12000 → 10 хүн 10200;
хүүхэд 5000 → weekend 6000 → 10 хүн 5100; ахмад 4000 → weekend 4800; багачууд 0 → weekend 0.

## 2. Boundary value analysis — зааг утгууд

| Зааг | Тестлэх утгууд | Яагаад |
|------|----------------|--------|
| -1 / 0 | -1, 0 | Хүчингүй/багачуудын зааг (E1/E2) |
| 5 / 6 | 5, 6 | Багачууд/хүүхдийн зааг (E2/E3) — `<=` ба `<` андуурах эрсдэл |
| 17 / 18 | 17, 18 | Хүүхэд/том хүний зааг (E3/E4) |
| 64 / 65 | 64, 65 | Том хүн/ахмадын зааг (E4/E5) — `>` ба `>=` андуурах эрсдэл |
| 120 / 121 | 120, 121 | Ахмад/хүчингүй дээд зааг (E5/E6) |
| groupSize 0 / 1 | -1, 0, 1 | Хүчингүй/хүчинтэй бүлгийн зааг (F3/F4) |
| groupSize 9 / 10 | 9, 10 | Хөнгөлөлтгүй/хөнгөлөлттэй зааг (F4/F5), weekend-тэй ба weekend-гүй |
| weekend | false, true | Boolean — хоёр утгыг хоёуланг нь, нэмэгдлийн ЯГ хэмжээг шалгана |
| Дараалал | weekend = true ба groupSize = 10 | 20% нэмэгдэл ЭХЛЭЭД, 15% хөнгөлөлт ДАРАА нь |

## 3. Тестийн төлөвлөгөө

Starter-ын 8 тестийг регресс болгож хадгална (R1–R8). Шинэ тестүүд:

| ID | Дуудлага | Хүлээгдэх үр дүн | EP/BVA эх | JUnit тест |
|----|----------|------------------|-----------|------------|
| T1 | basePrice(-1) | IllegalArgumentException | E1, зааг -1/0 | basePriceRejectsAgeOutsideRange |
| T2 | basePrice(0) | 0 | E2 доод зааг | basePriceAtBoundaries |
| T3 | basePrice(5) | 0 | E2 дээд зааг | basePriceAtBoundaries |
| T4 | basePrice(6) | 5000 | E3 доод зааг | basePriceAtBoundaries |
| T5 | basePrice(17) | 5000 | E3 дээд зааг | basePriceAtBoundaries |
| T6 | basePrice(18) | 10000 | E4 доод зааг | basePriceAtBoundaries |
| T7 | basePrice(64) | 10000 | E4 дээд зааг | basePriceAtBoundaries |
| T8 | basePrice(65) | 4000 | E5 доод зааг | basePriceAtBoundaries |
| T9 | basePrice(120) | 4000 | E5 дээд зааг | basePriceAtBoundaries |
| T10 | basePrice(121) | IllegalArgumentException | E6, зааг 120/121 | basePriceRejectsAgeOutsideRange |
| T11 | finalPrice(3, true, 1) | 0 | F2 × E2 | weekendSurchargeIsTwentyPercent |
| T12 | finalPrice(12, true, 1) | 6000 | F2 × E3 | weekendSurchargeIsTwentyPercent |
| T13 | finalPrice(30, true, 1) | 12000 | F2 × E4 | weekendSurchargeIsTwentyPercent |
| T14 | finalPrice(70, true, 1) | 4800 | F2 × E5 | weekendSurchargeIsTwentyPercent |
| T15 | finalPrice(30, false, 1) | 10000 | F1, F4 доод зааг | groupDiscountAtBoundary |
| T16 | finalPrice(30, false, 9) | 10000 | F4 дээд зааг | groupDiscountAtBoundary |
| T17 | finalPrice(30, false, 10) | 8500 | F5 доод зааг | groupDiscountAtBoundary |
| T18 | finalPrice(30, true, 9) | 12000 | F2 + F4 дээд зааг | groupDiscountAtBoundary |
| T19 | finalPrice(30, true, 10) | 10200 | F2 + F5, дараалал | groupDiscountAtBoundary |
| T20 | finalPrice(12, true, 10) | 5100 | F2 + F5, дараалал (хүүхэд) | discountAppliedAfterSurcharge |
| T21 | finalPrice(30, false, 0) | IllegalArgumentException | F3, зааг 0/1 | finalPriceRejectsGroupBelowOne |
| T22 | finalPrice(30, false, -1) | IllegalArgumentException | F3 | finalPriceRejectsGroupBelowOne |
| T23 | finalPrice(-1, false, 1) | IllegalArgumentException | F6 (E1) | finalPriceRejectsInvalidAge |
| T24 | finalPrice(121, false, 1) | IllegalArgumentException | F6 (E6) | finalPriceRejectsInvalidAge |

Нийт: 8 регресс + 24 шинэ = 32 тест. Зааг утгын олон тестийг `@ParameterizedTest` + `@CsvSource`/`@ValueSource`-оор бичнэ.

АНХААР: хүлээгдэх үр дүнг СПЕЦИФИКАЦИАС тооцсон — кодоос БИШ.
Код спецификациас зөрвөл тест улаан гарна — энэ бол алдаа олдлоо гэсэн үг (Лаб 14-ийн сургамж).
