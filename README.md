# A05:2025 Injection — ISPRAVLJENA verzija

Isti ekrani kao `a05-injection-vulnerable`, ali svaki injection je otklonjen na izvoru.
Pokušaj iste napade — više ne rade.

## Pokretanje

```bash
mvn spring-boot:run
```
Aplikacija: <http://localhost:8080>. (Oba projekta koriste port 8080 — pokreći jedan po jedan.)

## Zajednički princip svih ispravaka

**Drži podatke odvojene od koda/upita.** Gdje god je moguće, ne koristi interpreter nad
korisničkim unosom; gdje moraš, koristi parametrizaciju i kontekstualni escaping.

## Pregled ispravaka

| # | Tip | Ranjivo | Ispravak | Datoteka |
|---|-----|---------|----------|----------|
| 1 | Reflected XSS | `th:utext` | `th:text` (Thymeleaf escapa po defaultu) | `templates/xss-reflected.html` |
| 2 | Stored XSS | `th:utext` | `th:text` (escaping pri prikazu) | `templates/xss-stored.html` |
| 3 | SQL injection | konkatenacija | parametrizirani upit `WHERE cust_id = ?` | `repository/AccountRepository.java` |
| 4 | OS command | `sh -c "ping ... "+host` | bez shella (argumenti zasebno) + allow-list hosta | `web/InjectionController.java` |
| 5 | SpEL injection | evaluacija unosa | bez interpretera — siguran izračun (a + b) | `web/InjectionController.java` |

## Provjera da napadi više ne rade

```text
Reflected XSS:  <script>alert(1)</script>   → prikaže se kao tekst, ne izvrši
Stored XSS:     <script>alert(1)</script>   → sprema se i prikazuje kao tekst
SQL injection:  C001' OR '1'='1             → tretira se kao vrijednost → prazan rezultat
OS command:     localhost; echo INJECTED    → odbijeno (nedopušteni znakovi)
SpEL:           (polje sad prima samo brojeve; nema evaluacije izraza)
```

## Napomene o pojedinim ispravcima

- **XSS:** Thymeleaf `th:text` automatski HTML-escapa, što je glavna obrana. `th:utext`
  (neescapani izlaz) koristi se samo za sadržaj kojem se u potpunosti vjeruje. Za bogati
  HTML od korisnika koristi se sanitizacija (npr. OWASP Java HTML Sanitizer).
- **OS command:** najsigurnije je uopće ne pozivati shell. Pokretanje preko
  `ProcessBuilder` s odvojenim argumentima znači da `;`, `&&`, `|` nemaju posebno značenje.
  Dodatna allow-list validacija je „defense in depth".
- **SpEL:** najbolji ispravak je ne evaluirati korisnički unos uopće. Ako baš treba izraze,
  koristi `SimpleEvaluationContext` (ograničen) umjesto punog konteksta — ali izbjegavanje
  je sigurnije.
- **SQL:** strukture (imena tablica/stupaca) se ne mogu parametrizirati — za njih koristi
  allow-listu dopuštenih vrijednosti (vidi A01 demo `orderBy` primjer).
