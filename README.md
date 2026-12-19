# Лаборатори №16: Эцсийн нэгтгэсэн даалгавар

F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

- **Овог нэр:** Г.Эрхэмбаяр
- **Оюутны код:** B232270055
- **Орчин:** Ubuntu Linux
- **Хувилбар:** ганцаараа (хамтрагчгүй) — review-ийг self-review хэлбэрээр хийсэн

```
$ java -version; mvn -version   # results/versions.txt
openjdk version "21.0.13.1" 2026-11-17
OpenJDK Runtime Environment (build 21.0.13.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 21.0.13.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 21.0.13.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-48-generic", arch: "amd64", family: "unix"
```

Кино театрын тасалбарын үнийн логик (`TicketPricing`) — Javadoc нь спецификаци, хэрэгжүүлэлтэд нуугдсан
алдаанууд байсан. Урсгал: тест дизайн (EP + BVA) → JUnit тестүүд → алдааг илрүүлж засах → хамралтын хаалга →
PIT mutation score → бүгд хамгаалагдсан main, PR, ногоон CI дотор.

## Ашигласан AI туслах

| AI | Загвар | Хаана |
|---|---|---|
| Claude (Anthropic) | Claude Opus 5.5 | test-design.md-ийн ноорог, JUnit тестийн ноорог, PR тайлбар ба README-ийн ноорог |

Хүлээгдэх үр дүн бүрийг спецификациас өөрөө дахин тооцож шалгасан; алдааг олох, засварын commit, review-ийн
шийдвэрийг өөрөө гаргасан.

## CI-ийн хаалганууд (`mvn -B verify`)

1. **Checkstyle** (`validate`) — кодын хэв маяг, тестийн кодыг ч шалгана
2. **Surefire** (`test`) — нэгжийн тестүүд
3. **JaCoCo** (`verify`) — шугамын хамралт ≥ 80%

Нэмэлтээр **PIT** (`mvn -B test-compile org.pitest:pitest-maven:mutationCoverage`, mutators `STRONGER`).

**Эхлэлийн байдал** (`results/mvn-verify-start.txt`, `results/jacoco-start.csv`, `results/pit-start.txt`):
starter-ын 8 тест бүгд ногоон, мөрийн хамралт 100% (`LINE_MISSED = 0`), `BUILD SUCCESS` — гэхдээ код
алдаатай. PIT: `Generated 31 mutations Killed 23 (74%)`.

---

## Хэсэг 1: Тест дизайн — кодоос өмнө

Бөглөсөн хүснэгт: [test-design.md](test-design.md) — basePrice-д 6 EP анги (E1–E6), finalPrice-д 6 нэмэлт
анги (F1–F6), 8 BVA зааг (-1/0, 5/6, 17/18, 64/65, 120/121, groupSize 0/1 ба 9/10, weekend false/true),
T1–T22 тестийн төлөвлөгөө. Хүлээгдэх үр дүн бүгд Javadoc-оос тооцогдсон.

Дизайн тестээс өмнө байсны нотолгоо — `git log`:

```
3693849 test: spec-based EP/BVA tests T1-T22 (7 failing = bugs found)
5b093ac chore(results): direct push to main rejected
519e83e docs: test design (EP/BVA) before tests
f876228 chore: starter with hidden bugs
```

## Хэсэг 2: Репо + хамгаалагдсан main

**Ruleset `protect-main`** (Settings → Rules → Rulesets), Target: default branch (`main`), Enforcement: **Active**:

- Require a pull request before merging — Required approvals: **0** (ганцаараа; GitHub авторыг өөрийн PR-аа approve хийлгэдэггүй)
- Require status checks to pass — **`build`**
- Block force pushes
- Bypass list — хоосон

**Шууд push-ийн шалгалт** (`results/direct-push-rejected.txt`):

```
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
```

Дараа нь `git reset --hard origin/main`-ээр локал commit-ыг буцаасан.

## Хэсэг 3: PR #1 — тестүүд алдааг илчилнэ

- **PR #1:** [feature/spec-tests](../../pull/1) — `Spec tests reveal hidden bugs`

T1–T22-ийг `@ParameterizedTest` + `@CsvSource` / `@ValueSource`-оор 4 тест метод болгосон
(`basePriceAtBoundaries`, `basePriceInvalidAgeThrows`, `finalPriceMatchesSpec`,
`finalPriceInvalidInputThrows`). Starter-ын 8 тестийг регресс болгож хадгалсан.

**Улаан** (`results/mvn-test-red.txt`): `Tests run: 30, Failures: 7`. 7 унасан тест = 3 өөр алдаа.

### Олдсон алдаанууд

| Алдаа № | Мөр/код | Спецификаци юу гэдэг | Тест яаж барив | Төрөл |
|---|---|---|---|---|
| 1 | `TicketPricing.java:36` `if (age <= 6)` | 0-5 нас үнэгүй, 6-17 нас 5000 | `basePriceAtBoundaries` (age = 6): `expected: <5000> but was: <0>` | Зааг (off-by-one) |
| 2 | `TicketPricing.java:42` `if (age > 65)` | 65-120 нас 4000 | `basePriceAtBoundaries` (age = 65): `expected: <4000> but was: <10000>` | Зааг (`>` ба `>=`) |
| 3 | `TicketPricing.java:55` `price + price / 20` | Амралтын өдөр суурь үнэ дээр 20% нэмэгдэл | `finalPriceMatchesSpec` (30, true, 1): `expected: <12000> but was: <10500>`; мөн 6000/5250, 4800/4200, 10200/8925, 12000/10500 | Тогтмол/томьёо (5% ба 20%) |

Алдаа #3 ганцаараа 5 тестийг унагасан — унасан тестийн тоо ≠ алдааны тоо. `finalPrice(3, true, 1)` ногоон
үлдсэн, учир нь 0-ийн 5% ч, 20% ч 0.

**Засвар** — алдаа бүрд тусдаа commit, зөвхөн `src/main` өөрчлөгдсөн:

```
6e5ef36 fix(#1): toddler range is 0-5, age 6 is child (5000)
4c9a2e7 fix(#2): senior price starts at 65 (>= not >)
d139195 fix(#3): weekend surcharge is 20%, not 5% (price/20)
```

**Ногоон** (`results/mvn-verify-fixed.txt`): `Tests run: 30, Failures: 0`, `BUILD SUCCESS`. PR #1-ийн
Checks-д улаан → ногоон түүх үлдсэн; `Create a merge commit`-ээр merge хийсэн.

### Self-review (PR #1, `review-checklist.md`)

| # | Мөр | Checklist-ийн чиглэл | Сэтгэгдэл |
|---|---|---|---|
| 1 | `TicketPricingTest`: `"30, true, 10, 10200"` | 2. Тестүүд | Нэмэгдэл ба хөнгөлөлтийн дарааллыг шалгадаг: 12000 * 85 / 100 = 10200; хувь эсвэл дараалал буруу бол өөр утга гарна |
| 2 | `TicketPricing`: `price = price + price * 20 / 100;` | 3. Уншигдах байдал | `/ 20` гэдэг magic number "20%" мэт харагдаж 5%-ийн алдааг нууж байсан; тогтмол болгох санал |
| 3 | `TicketPricingTest`: `weekendCostsMore()` | 2. Тестүүд | Сул assert (Лаб 11) — зөвхөн чиглэл шалгадаг тул алдаатай код дээр ногоон байсан; хэмжээг `finalPriceMatchesSpec` шалгана |

## Хэсэг 4: PR #2 — mutation score

- **PR #2:** [feature/mutation](../../pull/2) — `Mutation testing (PIT)`

| Үе шат | Файл | Generated | Killed | Score |
|---|---|---|---|---|
| Starter (алдаатай код, 8 тест) | `results/pit-start.txt` | 31 | 23 | 74% |
| PR #1-ийн дараа | `results/pit-before.txt` | 32 | 32 | 100% |
| PR #2-ын дараа | `results/pit-after.txt` | 32 | 32 | 100% |

`pit-before.txt`: `Line Coverage 18/18 (100%)`, `Mutations with no coverage 0. Test strength 100%` —
**амьд мутант байгаагүй**.

**Яагаад бүгд үхсэн бэ?** Starter-ын тестүүд ангийн дундаас (3, 12, 30, 70 нас) утга авдаг тул `<=` ↔ `<`,
`>` ↔ `>=` мэтийн CONDITIONALS_BOUNDARY мутантууд заагаас хол утга дээр ижил үр дүн өгч амьд үлдэж байв;
`weekendCostsMore` зөвхөн "их" эсэхийг шалгадаг тул weekend-ийн томьёоны MATH мутантын нэг хэсгийг
ялгахгүй. PR #1-ийн тестүүд нөхцөл бүрийн хоёр талыг (5/6, 17/18, 64/65, 120/121, groupSize 0/1, 9/10)
шалгаж, үнийн яг утгыг `assertEquals`-ээр шалгадаг болсон тул зааг шилжүүлсэн, үйлдэл сольсон, нөхцөл
устгасан мутант бүр ядаж нэг тестийн хүлээгдэх утгыг өөрчилж алагдсан.

**PR #2-д нэмсэн тест:** `groupDiscountForEveryAgeClass` — бүлгийн хөнгөлөлт өмнө нь зөвхөн 30 насанд
шалгагдаж байсан тул багачууд/хүүхэд/ахмад × weekday/weekend хослолуудыг (0, 4250, 3400, 0, 5100, 4080)
нэмсэн. Score аль хэдийн 100% тул шинэ мутант алаагүй — энэ нь спецификацийн хамралтыг өргөтгөсөн тест.

---

## Дүгнэлт

BVA нь гурван алдааг бүгдийг нь барив: 5/6 ба 64/65-ын зааг утгууд `<=` ба `>`-ийн off-by-one хоёр алдааг,
weekend-ийн яг хэмжээг шалгасан EP тестүүд 5%-ийн томьёоны алдааг илрүүлсэн. Starter-ын 8 "ногоон" тест юу ч
олоогүй, учир нь тэд ангийн дундаас (3, 12, 30, 70 нас) утга сонгосон тул заагийн алдаа тэдэнд нөлөөлдөггүй,
харин `weekendCostsMore` зөвхөн чиглэлийг шалгаж хэмжээг огт шалгаагүй. Эхлэлд мөрийн хамралт 100% байсан ч
код алдаатай байсан нь хамралт "мөр ажилласан уу"-г хэмжиж, "зөв утга шалгагдсан уу"-г хэмждэггүйг харуулсан.
Mutation score яг энэ ялгааг тоогоор гаргасан: ижил 100% хамралттай байхад 74%-иас 100% болсон нь тестүүд
одоо кодын өөрчлөлтийг бодитоор барьдаг болсныг илтгэнэ. Хүлээгдэх үр дүнг кодоос биш спецификациас тооцох нь
хамгийн чухал байв — кодыг "үнэн" гэж авсан бол тест алдаатай утгыг батлах байсан. Алдаа бүрд тусдаа commit
хийснээр PR-ын түүхээс аль засвар аль тестийг ногоон болгосон нь шууд харагддаг. Бодит ажилд энэ урсгалыг
шаардлага ирэхэд эхлээд EP/BVA хүснэгт гаргаж, тестийг кодоос өмнө бичиж, CI-д хамралтын хаалгатай хамт PIT-ийг
үе үе ажиллуулж хэрэглэнэ. Ганцаараа ажиллахад ruleset review-ийг албадаж чадахгүй тул багт Required approvals
≥ 1 байлгах нь энэ процессыг бүрэн ажиллуулна.
