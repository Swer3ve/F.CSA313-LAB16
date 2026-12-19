# Лаб 16 — Тест дизайны хүснэгт (Хэсэг 1)

Тест БИЧИХЭЭС ӨМНӨ энэ хүснэгтийг бөглөв. Спецификаци — TicketPricing.java-гийн Javadoc.
Хүлээгдэх үр дүн бүгд спецификациас тооцогдсон (кодоос биш).

## 1. Equivalence partitioning — ангиуд

basePrice(age)-ийн оролтын огторгуй:

| № | Анги | Муж | Хүлээгдэх үр дүн |
|---|------|-----|------------------|
| E1 | Хүчингүй доод | age < 0 | IllegalArgumentException |
| E2 | Багачууд | 0 <= age <= 5 | 0 |
| E3 | Хүүхэд | 6 <= age <= 17 | 5000 |
| E4 | Том хүн | 18 <= age <= 64 | 10000 |
| E5 | Ахмад | 65 <= age <= 120 | 4000 |
| E6 | Хүчингүй дээд | age > 120 | IllegalArgumentException |

finalPrice(age, weekend, groupSize)-ийн нэмэлт хэмжигдэхүүнүүд:

| № | Анги | Муж/утга | Хүлээгдэх нөлөө |
|---|------|----------|-----------------|
| F1 | Хүчингүй бүлэг | groupSize < 1 | IllegalArgumentException |
| F2 | Жижиг бүлэг | 1 <= groupSize <= 9 | Хөнгөлөлтгүй |
| F3 | Том бүлэг | groupSize >= 10 | Нэмэгдлийн дараах үнээс 15% хөнгөлөлт: price * 85 / 100 |
| F4 | Энгийн өдөр | weekend = false | Нэмэгдэлгүй |
| F5 | Амралтын өдөр | weekend = true | Суурь үнэ дээр 20% нэмэгдэл: price + price * 20 / 100 |
| F6 | Хүчингүй нас (finalPrice-аар) | age < 0 эсвэл age > 120 | IllegalArgumentException (basePrice-аас) |

## 2. Boundary value analysis — зааг утгууд

| Зааг | Тестлэх утгууд | Яагаад |
|------|----------------|--------|
| -1 / 0 | -1, 0 | E1/E2: хүчингүй/багачуудын зааг |
| 5 / 6 | 5, 6 | E2/E3: үнэгүй → 5000 |
| 17 / 18 | 17, 18 | E3/E4: 5000 → 10000 |
| 64 / 65 | 64, 65 | E4/E5: 10000 → 4000 |
| 120 / 121 | 120, 121 | E5/E6: ахмад → хүчингүй |
| groupSize 0 / 1 | 0, 1 | F1/F2: хүчингүй/хүчинтэй бүлэг |
| groupSize 9 / 10 | 9, 10 | F2/F3: хөнгөлөлт эхлэх зааг |
| weekend false / true | false, true | F4/F5: нэмэгдлийн ХЭМЖЭЭ (20%) яг таарах эсэх |

## 3. Тестийн төлөвлөгөө

Мөр бүр нэг JUnit тест (эсвэл @ParameterizedTest-ийн нэг мөр):

| ID | Дуудлага | Хүлээгдэх үр дүн | EP/BVA эх |
|----|----------|------------------|-----------|
| T1 | basePrice(-1) | IllegalArgumentException | E1, зааг -1/0 |
| T2 | basePrice(0) | 0 | E2, зааг -1/0 |
| T3 | basePrice(5) | 0 | E2, зааг 5/6 |
| T4 | basePrice(6) | 5000 | E3, зааг 5/6 |
| T5 | basePrice(17) | 5000 | E3, зааг 17/18 |
| T6 | basePrice(18) | 10000 | E4, зааг 17/18 |
| T7 | basePrice(64) | 10000 | E4, зааг 64/65 |
| T8 | basePrice(65) | 4000 | E5, зааг 64/65 |
| T9 | basePrice(120) | 4000 | E5, зааг 120/121 |
| T10 | basePrice(121) | IllegalArgumentException | E6, зааг 120/121 |
| T11 | finalPrice(30, false, 0) | IllegalArgumentException | F1, зааг 0/1 |
| T12 | finalPrice(30, false, 1) | 10000 | F2 + F4, зааг 0/1 |
| T13 | finalPrice(30, false, 9) | 10000 | F2, зааг 9/10 |
| T14 | finalPrice(30, false, 10) | 8500 | F3, зааг 9/10 |
| T15 | finalPrice(30, true, 1) | 12000 | F5 (10000 + 20%) |
| T16 | finalPrice(12, true, 1) | 6000 | F5 + E3 (5000 + 20%) |
| T17 | finalPrice(70, true, 1) | 4800 | F5 + E5 (4000 + 20%) |
| T18 | finalPrice(3, true, 1) | 0 | F5 + E2 (0 + 20% = 0) |
| T19 | finalPrice(30, true, 10) | 10200 | F5 + F3: 12000 * 85 / 100 (нэмэгдэл ЭХЭЛЖ) |
| T20 | finalPrice(30, true, 9) | 12000 | F5 + F2, зааг 9/10 |
| T21 | finalPrice(-1, false, 1) | IllegalArgumentException | F6 + E1 |
| T22 | finalPrice(121, false, 1) | IllegalArgumentException | F6 + E6 |

АНХААР: хүлээгдэх үр дүнг СПЕЦИФИКАЦИАС тооцов — кодоос БИШ!
Код спецификациас зөрвөл тест улаан гарна — энэ бол алдаа олдлоо гэсэн үг (Лаб 14-ийн сургамж).
