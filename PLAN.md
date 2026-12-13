# Plan projektu — WordsOnly (Android / Kotlin + Jetpack Compose)

## 1. Cel projektu

Stworzenie natywnej aplikacji **Wykreślanki słowne (Word Search) na Androida** (plik APK) w języku **Kotlin + Jetpack Compose** na bazie architektury `SudokuOnly` — oferującej wygodną rozgrywkę, kategorie tematyczne, inteligentne podpowiedzi i bogate ustawienia, ale **całkowicie bez reklam, bez mikropłatności, bez śledzenia i bez połączenia z internetem**.

---

## 2. Główne założenia technologiczne

| Obszar | Wybór | Uzasadnienie |
| --- | --- | --- |
| Platforma | Android (minSdk 26, targetSdk 34) | Pokrycie >95% urządzeń, nowoczesne API |
| Język | Kotlin 2.2.x | Standard Androida, zwięzłość, bezpieczeństwo typów |
| UI | Jetpack Compose + Material 3 | Deklaratywne UI, płynne gesty przeciągania po siatce, łatwe motywy |
| Architektura | Multi-module (`:core` JVM + `:app` Android), MVVM / MVI | Logika gry w 100% niezależna od Androida i błyskawicznie testowalna |
| Persystencja | Jetpack DataStore (Preferences + serializacja stanu gry) | Lekkie, asynchroniczne (Coroutines/Flow), bez ciężkiej bazy na start |
| Internacjonalizacja | `values/strings.xml` (EN) + `values-pl/strings.xml` (PL) + słowniki PL i EN w `:core` | Pełna obsługa języka polskiego (z diakrytykami `ĄĆĘŁŃÓŚŹŻ`) i angielskiego |
| Testy | JUnit 5 (`:core`), Compose UI Tests (`:app`) | Podejście TDD dla silnika gry |
| Uprawnienia | Brak `INTERNET` | Techniczna gwarancja braku reklam i telemetrii |

---

## 3. Funkcjonalności gry

### 3.1. Silnik Wykreślanek (`:core`)
- **Model siatki (`WordSearchBoard`)**:
  - prostokątna/kwadratowa siatka liter (`rows × cols`),
  - lista umieszczonych słów (`List<WordPlacement>`) z pozycją startową, kierunkiem (`Direction`: 8 kierunków — poziomo, pionowo, ukośnie, w przód i wspak) oraz listą komórek,
  - obsługa alfabetu polskiego (`AĄBCĆDEĘFGHIJKLŁMNŃOÓPRSŚTUWYZŹŻ`) i angielskiego (`A–Z`).
- **Bank słów (`WordBank`)**:
  - wbudowane, zweryfikowane słowniki offline dla języka **Polskiego (`PL`)** i **Angielskiego (`EN`)**,
  - 7 kategorii tematycznych + tryb mieszany (`RANDOM`):
    - `ANIMALS` (Zwierzęta / Animals)
    - `FOOD` (Jedzenie / Food)
    - `NATURE` (Przyroda / Nature)
    - `GEOGRAPHY` (Geografia / Geography)
    - `SCIENCE` (Nauka i technika / Science & Tech)
    - `SPORTS` (Sport / Sports)
    - `HOME` (Dom i codzienność / Home & Daily Life)
  - brak duplikatów, spójna normalizacja wielkimi literami, odpowiedni zakres długości słów.
- **Poziomy trudności (`Difficulty`)**:
  - `EASY` (Łatwy): siatka **8×8**, 6 słów, kierunki: prawo (`E`), dół (`S`).
  - `MEDIUM` (Średni): siatka **10×10**, 9 słów, kierunki: prawo (`E`), dół (`S`), skos prawo-dół (`SE`), skos prawo-góra (`NE`).
  - `HARD` (Trudny): siatka **12×12**, 12 słów, wszystkie **8 kierunków** (w tym wspak i wszystkie skosy).
  - `EXPERT` (Ekspert): siatka **14×14**, 16 słów, wszystkie **8 kierunków**, dłuższe słowa i gęstsze przecięcia.
- **Generator (`WordSearchGenerator`)**:
  - deterministyczny `Random` (seed) ułatwiający testowanie i powtarzalność,
  - preferowanie przecinania się słów na wspólnych literach (wyższa jakość i spójność planszy),
  - wypełnianie wolnych pól literami z alfabetu wybranego języka (z wagami zbliżonymi do naturalnej częstości liter lub równomiernie),
  - gwarancja, że każde docelowe słowo z listy znajduje się na planszy dokładnie pod zadeklarowanym `WordPlacement`,
  - czas generowania pojedynczej planszy `< 200 ms`.
- **Walidator (`WordSearchValidator`)**:
  - wyznaczanie ścieżki komórek między dwoma punktami (`start` → `end`) po linii prostej (poziomej, pionowej lub pod kątem 45°),
  - odrzucanie krzywych / niepoprawnych linii oraz pozycji poza siatką,
  - dopasowywanie zaznaczonego ciągu liter do listy szukanych słów (zarówno od początku do końca, jak i od końca do początku — przeciągnięcie „od tyłu” również zalicza słowo),
  - wykrywanie ukończenia całej planszy.
- **System podpowiedzi (`HintEngine`)**:
  - stopniowalne podpowiedzi dla losowego lub wybranego nieodnalezionego słowa:
    1. `FIRST_LETTER` — wskazuje pozycję pierwszej litery szukanego słowa,
    2. `FIRST_AND_DIRECTION` — wskazuje pierwszą literę i kierunek ułożenia słowa,
    3. `REVEAL_WORD` — podświetla całą ścieżkę słowa na planszy.
  - zwraca `null`, gdy wszystkie słowa zostały już odnalezione.
- **Kontroler gry (`GameController`)**:
  - zarządzanie stanem rozgrywki (`GameState`): plansza, zbiór znalezionych słów, aktywne zaznaczenie, aktywna podpowiedź, liczba użytych podpowiedzi, liczba niecelnych prób, czas gry, stan pauzy i wygranej,
  - obsługa zatwierdzenia zaznaczenia (`submitSelection(start, end)`),
  - ignorowanie ponownego zaznaczenia już odnalezionego słowa,
  - żądanie podpowiedzi (`requestHint(level)`),
  - wyliczanie postępu (`foundCount / totalCount`) i listy pozostałych słów.

### 3.2. Ustawienia gry (`GameSettings`)
- Język interfejsu (`PL`, `EN`).
- Język słówek w wykreślance (`PL`, `EN`) — niezależny lub zsynchronizowany z językiem UI.
- Motyw kolorystyczny (`LIGHT`, `DARK`, `SEPIA`, `AMOLED`, `SYSTEM`).
- Pokazywanie timera (`showTimer`).
- Kolorowe zakreślenia znalezionych słów (`colorfulHighlights`).
- Wibracje (haptyka) przy przesuwaniu palcem i znalezieniu słowa (`hapticFeedback`).
- Utrzymywanie włączonego ekranu podczas gry (`keepScreenOn`).

### 3.3. Ekrany aplikacji (`:app`)
1. **Ekran startowy (Home)**:
   - przycisk *Kontynuuj grę* (jeśli istnieje zapisana gra),
   - przycisk *Nowa gra* z wyborem poziomu trudności, kategorii i języka słówek,
   - skrót do *Statystyk* i *Ustawień*.
2. **Ekran gry (Game)**:
   - górny pasek: kategoria i poziom trudności, postęp (`znalezione / wszystkie`), timer, pauza, ustawienia,
   - responsywna siatka liter z płynnym gestem przeciągania (automatyczne przyciąganie do osi 0°/45°/90°) oraz kolorowymi kapsułkami zaznaczeń,
   - panel listy słów z przekreślaniem odnalezionych pozycji,
   - przycisk *Podpowiedź* (pulsujące podświetlenie litery / kierunku),
   - dialog zwycięstwa (czas, użyte podpowiedzi, nowa gra) i dialog pauzy (ukrywa planszę!).
3. **Ekran ustawień (Settings)**:
   - przejrzyste przełączniki dla wszystkich opcji z sekcji 3.2.
4. **Ekran statystyk (Statistics)**:
   - zakładki dla każdego poziomu trudności: rozpoczęte gry, ukończone gry, % ukończeń, najlepszy czas, średni czas, łącznie znalezionych słów, obecna i najlepsza seria.

---

## 4. Kamienie milowe (Etapy wdrożenia)

### Etap 0: Fundament i TDD *(ukończony)*
- [x] `PLAN.md`, `README.md`, `LICENSE` (MIT), `.gitignore`
- [x] Konfiguracja projektu Gradle (Version Catalog `libs.versions.toml`, Gradle Wrapper, moduł `:core`)
- [x] Modele domenowe i kontrakty silnika (`:core`)
- [x] Kompletny zestaw testów jednostkowych JUnit 5 (TDD) dla:
  - `WordBankTest`
  - `WordSearchValidatorTest`
  - `WordSearchGeneratorTest`
  - `HintEngineTest`
  - `GameControllerTest`

### Etap 1: Implementacja silnika `:core` *(ukończony)*
- [x] Implementacja banku słów (PL i EN) oraz wszystkich klas silnika aż do 100% zielonych testów (`./gradlew :core:test`).
- [x] Testy wydajnościowe generatora (czas generowania planszy `< 200 ms`).

### Etap 2: Szkielet aplikacji `:app` (Android + Compose) *(ukończony)*
- [x] Konfiguracja modułu `:app` (AGP, Compose, Material 3, DataStore).
- [x] System motywów (Jasny, Ciemny, Sepia, AMOLED) i zasoby językowe (PL + EN).
- [x] Ekran startowy z wyborem kategorii, poziomu trudności i języka słówek.

### Etap 3: Rozgrywka i UI siatki *(ukończony)*
- [x] Komponent siatki wykreślanki z gestem przeciągania w 8 kierunkach i kolorowymi kapsułkami zaznaczeń.
- [x] Lista szukanych słów z przekreślaniem i animacjami odnalezienia.
- [x] System podpowiedzi na planszy, timer z pauzą oraz ekran zwycięstwa.

### Etap 4: Ustawienia, zapis stanu, statystyki i APK *(ukończony)*
- [x] Ekran ustawień spięty z DataStore.
- [x] Auto-zapis aktualnej gry przy minimalizacji/zamknięciu aplikacji.
- [x] Ekran statystyk.
- [x] Budowanie gotowego pliku `app-debug.apk`.
