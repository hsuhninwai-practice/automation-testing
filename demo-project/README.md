# demo-project — Automation Testing Starter (Spring Boot)

Product CRUD REST API တစ်ခုအပေါ် အခြေခံပြီး automation test layer (၃) ထပ်ကို
နမူနာပြထားတဲ့ Spring Boot project ဖြစ်ပါတယ်။

## Project ဖွဲ့စည်းပုံ

```
src/main/java/com/example/demo/
  ├── model/        Product entity
  ├── repository/   Spring Data JPA repository
  ├── service/      Business logic
  ├── controller/   REST endpoints (/api/products)
  └── exception/    Global error handling

src/test/java/com/example/demo/
  ├── service/      Unit tests (Mockito) — no Spring context, fastest
  ├── controller/   Slice tests (@WebMvcTest + MockMvc) — HTTP layer only
  └── integration/  Full E2E tests (@SpringBootTest + RestAssured)
```

## Test Layer (၃) ထပ်

| Layer | Tool | Speed | ဘာကိုစစ်သလဲ |
|---|---|---|---|
| Unit | JUnit 5 + Mockito | မြန်ဆုံး | Service logic တစ်ခုတည်း, DB/network မပါ |
| Controller (slice) | MockMvc | မြန် | Request/response mapping, validation, status codes |
| Integration (E2E) | RestAssured + real H2 DB | နှေးပါတယ် (အစစ်) | App တစ်ခုလုံး HTTP အနေနဲ့ end-to-end |

## Run နည်း

```bash
# Unit + controller tests (fast feedback loop)
mvn test

# Unit + controller + full integration tests
mvn verify
```

`mvn test` က `*IntegrationTest.java` တွေကို skip လုပ်ပြီး (surefire config),
`mvn verify` မှာမှ failsafe plugin က integration test တွေကို run ပါတယ် —
ဒါက local dev loop မှာမြန်အောင် (unit tests) နဲ့ CI pipeline မှာ အပြည့်စစ်ဖို့ (integration tests)
ခွဲထားတာပါ။

## Run the app

```bash
mvn spring-boot:run
```

- API base: `http://localhost:8080/api/products`
- H2 console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:productdb`)

## ထပ်ဖြည့်လို့ရတဲ့အရာများ

- **Selenium / Playwright** — Browser UI automation လိုချင်ရင် `selenium-java` dependency ထည့်ပြီး
  `src/test/java/.../ui/` package အသစ်တစ်ခု ဆောက်ပြီးထည့်နိုင်ပါတယ်။
- **Testcontainers** — H2 အစား Postgres/MySQL အစစ်ကို Docker container နဲ့ integration test
  မှာသုံးချင်ရင် `testcontainers` dependency ထည့်နိုင်ပါတယ်။
- **GitHub Actions / Jenkins** — `mvn verify` ကို CI pipeline ထဲမှာ trigger လုပ်ဖို့ ready ဖြစ်ပါတယ်။
