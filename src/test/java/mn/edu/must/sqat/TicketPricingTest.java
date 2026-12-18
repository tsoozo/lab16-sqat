package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * TicketPricing-ийн тестүүд.
 *
 * <p>Эхний 8 тест — starter-ын регресс тестүүд (өөрчлөөгүй).
 * Дараагийнх нь test-design.md-ийн T1-T24 төлөвлөгөөг хэрэгжүүлнэ (PR #1).
 * Сүүлийн хэсэг — PR #2: санамсаргүй хайлтаар шалгах шинж чанарууд (property).
 * Хүлээгдэх утга бүрийг Javadoc-ийн спецификациас тооцсон (кодоос биш).</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    // ---------- Starter-ын 8 регресс тест ----------

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Лаб 11-ийн 'сул assert'-ын жишээ: чиглэлийг л шалгаж байна, ХЭМЖЭЭГ биш.
        // Яг утгыг доорх weekendSurchargeIsTwentyPercent шалгана.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    // ---------- Спецификациас: basePrice-ийн BVA (T1-T10) ----------

    @ParameterizedTest(name = "basePrice({0}) = {1}")
    @DisplayName("basePrice: ангиудын зааг утгууд (BVA)")
    @CsvSource({
        "0, 0",
        "5, 0",
        "6, 5000",
        "17, 5000",
        "18, 10000",
        "64, 10000",
        "65, 4000",
        "120, 4000"
    })
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age));
    }

    @ParameterizedTest(name = "basePrice({0}) -> IllegalArgumentException")
    @DisplayName("basePrice: 0-120-аас гадуурх нас exception")
    @ValueSource(ints = {-1, 121})
    void basePriceRejectsAgeOutsideRange(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    // ---------- Спецификациас: finalPrice (T11-T24) ----------

    @ParameterizedTest(name = "finalPrice({0}, weekend, 1) = {1}")
    @DisplayName("finalPrice: амралтын өдөр суурь үнэ дээр яг 20% нэмэгдэнэ")
    @CsvSource({
        "3, 0",
        "12, 6000",
        "30, 12000",
        "70, 4800"
    })
    void weekendSurchargeIsTwentyPercent(int age, int expected) {
        assertEquals(expected, tp.finalPrice(age, true, 1));
    }

    @ParameterizedTest(name = "finalPrice(30, {0}, {1}) = {2}")
    @DisplayName("finalPrice: groupSize-ийн зааг 9/10 ба weekend-тэй хослол")
    @CsvSource({
        "false, 1, 10000",
        "false, 9, 10000",
        "false, 10, 8500",
        "true, 9, 12000",
        "true, 10, 10200"
    })
    void groupDiscountAtBoundary(boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(30, weekend, groupSize));
    }

    @Test
    @DisplayName("finalPrice: 15% хөнгөлөлтийг нэмэгдлийн ДАРААХ үнээс тооцно (хүүхэд, weekend, 10 хүн)")
    void discountAppliedAfterSurcharge() {
        // 5000 * 1.2 = 6000 -> 6000 * 0.85 = 5100
        assertEquals(5100, tp.finalPrice(12, true, 10));
    }

    @ParameterizedTest(name = "finalPrice(30, false, {0}) -> IllegalArgumentException")
    @DisplayName("finalPrice: groupSize < 1 exception")
    @ValueSource(ints = {0, -1})
    void finalPriceRejectsGroupBelowOne(int groupSize) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, groupSize));
    }

    @ParameterizedTest(name = "finalPrice({0}, false, 1) -> IllegalArgumentException")
    @DisplayName("finalPrice: хүчингүй насыг basePrice-аар дамжуулж exception өгнө")
    @ValueSource(ints = {-1, 121})
    void finalPriceRejectsInvalidAge(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(age, false, 1));
    }

    // ---------- PR #2: шинж чанарын (property) тестүүд — санамсаргүй хайлт ----------

    private static final int SAMPLES = 2000;

    @Test
    @DisplayName("property: хүчинтэй оролтод эцсийн үнэ хэзээ ч сөрөг биш, 12000-аас хэтрэхгүй")
    void finalPriceIsNeverNegativeNorAboveMax() {
        Random rnd = new Random(16);
        for (int i = 0; i < SAMPLES; i++) {
            int age = rnd.nextInt(121);
            boolean weekend = rnd.nextBoolean();
            int group = 1 + rnd.nextInt(30);
            int price = tp.finalPrice(age, weekend, group);
            assertTrue(price >= 0 && price <= 12000,
                    "finalPrice(" + age + ", " + weekend + ", " + group + ") = " + price);
        }
    }

    @Test
    @DisplayName("property: бүлгийн хөнгөлөлттэй үнэ хөнгөлөлтгүйгээс их биш")
    void groupPriceNeverExceedsSinglePrice() {
        Random rnd = new Random(17);
        for (int i = 0; i < SAMPLES; i++) {
            int age = rnd.nextInt(121);
            boolean weekend = rnd.nextBoolean();
            int group = 1 + rnd.nextInt(30);
            assertTrue(tp.finalPrice(age, weekend, group) <= tp.finalPrice(age, weekend, 1),
                    "age=" + age + ", weekend=" + weekend + ", group=" + group);
        }
    }

    @Test
    @DisplayName("property: амралтын өдрийн үнэ = энгийн өдрийн үнэ + суурь үнийн 20% (бүх нас)")
    void weekendAddsExactlyTwentyPercentOfBase() {
        for (int age = 0; age <= 120; age++) {
            int base = tp.basePrice(age);
            assertEquals(base + base * 20 / 100, tp.finalPrice(age, true, 1), "age=" + age);
            assertEquals(base, tp.finalPrice(age, false, 1), "age=" + age);
        }
    }
}
