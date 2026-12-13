# WordsOnly

Nowoczesne, szybkie i całkowicie darmowe **Wykreślanki słowne (Word Search) na Androida** (Kotlin + Jetpack Compose) — **zero reklam, zero śledzenia, 100% offline**.

> *Modern, fast, and completely free **Word Search puzzles for Android** (Kotlin + Jetpack Compose) — **zero ads, zero tracking, 100% offline**.*

---

## Dlaczego WordsOnly?

Większość gier z wykreślankami na telefon zasypuje gracza reklamami po każdej planszy, ogranicza podpowiedzi i wymaga dostępu do internetu. **WordsOnly** (stworzone na bazie architektury `SudokuOnly`) daje czystą przyjemność z rozwiązywania wykreślanek bez żadnych przeszkadzajek:

- **Zero reklam i zero internetu** — aplikacja nie wymaga uprawnień sieciowych i działa w pełni offline.
- **Dwa języki słówek i interfejsu** — pełne wsparcie dla języka **Polskiego** (wraz z polskimi znakami `ĄĆĘŁŃÓŚŹŻ`) oraz **Angielskiego** (`A–Z`).
- **Kategorie tematyczne** — Zwierzęta, Jedzenie, Przyroda, Geografia, Nauka i technika, Sport, Dom oraz tryb mieszany.
- **4 poziomy trudności** — Łatwy (8×8), Średni (10×10), Trudny (12×12) i Ekspert (14×14) — od prostych kierunków w prawo/w dół aż po wszystkie 8 kierunków (łącznie ze skosami i słowami wspak).
- **Stopniowalne podpowiedzi** — podświetlenie pierwszej litery, kierunku ułożenia lub całego słowa bez żadnych limitów i reklam.
- **Wygodne ustawienia** — motywy kolorystyczne (Jasny, Ciemny, Sepia, AMOLED), kolorowe zakreślenia, wibracje (haptyka), timer z możliwością ukrycia oraz zmiana języka w aplikacji.
- **Auto-zapis i statystyki** — możesz zamknąć aplikację w dowolnym momencie i wrócić do przerwanej planszy; statystyki ukończonych gier, najlepszych czasów, znalezionych słów i serii (streak).

---

## Architektura projektu

Projekt podzielony jest na dwa moduły Gradle:

```text
WordsOnly/
├── core/          # Czysty moduł Kotlin/JVM (bez zależności Androida)
│                  # - model planszy, bank słów (PL/EN), walidator, generator
│                  # - silnik podpowiedzi (HintEngine)
│                  # - kontroler stanu gry (GameController)
│                  # - szybkie testy jednostkowe (JUnit 5)
├── app/           # Aplikacja Android (Kotlin + Jetpack Compose + Material 3)
│                  # - ekrany gry, ustawień i statystyk (w kolejnych etapach)
│                  # - lokalizacja PL / EN
│                  # - zapis stanu i ustawień (DataStore)
├── PLAN.md        # Szczegółowy plan wdrożenia i kamienie milowe
└── LICENSE        # Licencja MIT
```

---

## Wymagania i budowanie

- **JDK 21** (lub JDK 17+)
- **Android SDK 34** (`ANDROID_HOME` wskazujące na katalog SDK)
- **Gradle Wrapper** (`./gradlew`)

### Uruchamianie testów jednostkowych (`:core`)

```bash
./gradlew :core:test
```

### Budowanie aplikacji Android (po ukończeniu etapu UI)

```bash
./gradlew :app:assembleDebug
```

Plik APK zostanie wygenerowany w `app/build/outputs/apk/debug/app-debug.apk`.

---

## Plan rozwoju

Szczegółowy plan etapów znajduje się w pliku [PLAN.md](PLAN.md).

- [x] **Etap 0:** Plan, README, licencja MIT, konfiguracja Gradle i zestaw testów jednostkowych (TDD)
- [x] **Etap 1:** Implementacja silnika wykreślanek (`:core`) — bank słów PL/EN, walidator, generator, podpowiedzi, kontroler gry
- [x] **Etap 2:** Szkielet aplikacji Android (`:app`) — Compose, Material 3, motywy, lokalizacja PL/EN
- [x] **Etap 3:** Siatka wykreślanki z gestem przeciągania, lista słów, podpowiedzi i animacje
- [x] **Etap 4:** Ekran ustawień, zapis stanu gry (DataStore), statystyki i budowanie APK

---

## Licencja

Projekt udostępniany na licencji [MIT](LICENSE).
