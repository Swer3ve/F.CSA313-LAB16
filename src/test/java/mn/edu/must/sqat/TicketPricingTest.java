package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * ЭХЛЭЛИЙН тестүүд — ангиудын ДУНДААС авсан "аюулгүй" утгууд.
 *
 * <p>Эдгээр бүгд ногоон. Гэхдээ Лаб 9, 11-ийн сургамжийг сана:
 * хамралт өндөр, тест ногоон байлаа гээд код зөв гэсэн үг БИШ.
 * Таны ажил: спецификациас ЗААГ утгын тестүүд нэмж зөрүүг илрүүлэх.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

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
        // Спецификаци яг хэд гэж хэлж байгааг тестээр шалгах нь ТАНЫ даалгавар.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    // ---- Хэсэг 3: test-design.md-ийн төлөвлөгөө (T1-T22) ----

    @ParameterizedTest(name = "T: basePrice({0}) = {1}")
    @DisplayName("T2-T9: basePrice ангиудын зааг утгууд (BVA)")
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
    @DisplayName("T1, T10: хүчингүй насны зааг")
    @ValueSource(ints = {-1, 121})
    void basePriceInvalidAgeThrows(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) = {3}")
    @DisplayName("T12-T20: finalPrice нэмэгдэл ба бүлгийн хөнгөлөлт")
    @CsvSource({
        "30, false, 1, 10000",
        "30, false, 9, 10000",
        "30, false, 10, 8500",
        "30, true, 1, 12000",
        "12, true, 1, 6000",
        "70, true, 1, 4800",
        "3, true, 1, 0",
        "30, true, 10, 10200",
        "30, true, 9, 12000"
    })
    void finalPriceMatchesSpec(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize));
    }

    @ParameterizedTest(name = "finalPrice({0}, false, {1}) -> IllegalArgumentException")
    @DisplayName("T11, T21, T22: finalPrice хүчингүй оролт")
    @CsvSource({
        "30, 0",
        "-1, 1",
        "121, 1"
    })
    void finalPriceInvalidInputThrows(int age, int groupSize) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(age, false, groupSize));
    }

    // ---- Хэсэг 4: PIT 100% байсан ч бүлгийн хөнгөлөлт бүх насны ангид шалгагдаагүй байв ----

    @ParameterizedTest(name = "finalPrice({0}, {1}, 10) = {2}")
    @DisplayName("Бүлгийн хөнгөлөлт бүх насны ангид, нэмэгдлийн дараа")
    @CsvSource({
        "0, false, 0",
        "12, false, 4250",
        "70, false, 3400",
        "3, true, 0",
        "12, true, 5100",
        "120, true, 4080"
    })
    void groupDiscountForEveryAgeClass(int age, boolean weekend, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, 10));
    }
}
