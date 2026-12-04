# Лабораторна робота №5: Двосторонній бінарний та синтаксичний інтероп Java 25 та Kotlin

## Відомості про студента та розрахунок варіанта
* **Група:** ІМ-42
* **Номер залікової книжки / списку ($N$):** 6
* **Формула варіанта:** $V = N \bmod 3 = 6 \bmod 3 = 0$
* **Варіант 0:** Мультивалютний банківський агрегатор та оцінка ризиків

## Архітектура проєкту
* `ua.kpi.comsys.polyglot.java` — Java 25 `record` моделі (`ConversionRequest`, `RateFeePolicy`), репозиторій `JavaRateRepository` та пакетна розмітка Nullability через JSpecify (`@NullMarked`, `@Nullable`).
* `ua.kpi.comsys.polyglot.kotlin` — сервіс `CurrencyRiskProcessor` із паралельною обробкою корутин (`coroutineScope` + `async`) поверх диспетчера віртуальних потоків (`Executors.newVirtualThreadPerTaskExecutor().asCoroutineDispatcher()`), ABI-фасад (`@JvmOverloads`, `@Throws`) та extension-функція `JavaRateRepository.formattedHeader()`.
* `ua.kpi.comsys.java.HybridApp` — клієнтський застосунок на Java 25, що демонструє виклик Kotlin-сервісу та extension-методу через `ExtensionsKt`.

## Збірка, тестування та верифікація байткоду

### Запуск модульних тестів
```bash
./gradlew test