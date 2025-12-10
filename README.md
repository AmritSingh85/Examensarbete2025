# Examensarbete: Prestandajämförelse av Testautomatiseringsramverk

## Projektbeskrivning

Detta examensarbete undersöker och jämför prestandan hos tre populära testautomatiseringsramverk för webbtestning:
- **Selenium WebDriver**
- **Playwright**
- **Cypress**

Projektet består av tre separata Spring Boot-moduler där varje modul implementerar identiska testscenarier med sitt respektive ramverk. Alla tester är konfigurerade att köra headless (utan grafiskt gränssnitt) och mäter exektionstiden för olika användarflöden på webbplatsen [Stugnet.se](https://www.stugnet.se/).

## Projektstruktur

```
Amrit/
├── pom.xml                          # Parent POM som koordinerar alla moduler
├── tests-selenium/                  # Selenium WebDriver testmodul
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   └── resources/
│       │       └── application.yaml # Konfiguration med target-url
│       └── test/java/.../
│           └── TestsSeleniumApplicationTests.java
├── tests-playwright/                # Playwright testmodul
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   └── resources/
│       │       └── application.yaml
│       └── test/java/.../
│           └── TestsPlaywrightApplicationTests.java
└── tests-cypress/                   # Cypress testmodul
    ├── pom.xml
    ├── package.json
    ├── cypress.config.js            # Cypress konfiguration med YAML-integration
    └── cypress/e2e/
        └── stugnet.cy.js
```

## Testscenarier

Varje testmodul implementerar följande fem scenarion:

1. **Annonsera** - Laddar annonserings-sidan
2. **Efterlysningar** - Navigerar till efterlysningslistan
3. **Efterlysningar ?landskapsid=16** - Efterlysningar med direktlänk till Småland
4. **Efterlysningar anchor Småland** - Klickar på Småland-länken från efterlysningslistan
5. **Enkel sökning resultat** - Fyller i sökformuläret (landskap: Småland, bäddar: 1, vecka: 18, maxpris: 20000) och navigerar till resultatsidan

## Körning av Tester

### Förutsättningar
- Java 21+
- Maven 3.9+
- Node.js 16+ (för Cypress-modulen)

### Köra alla tester
```bash
mvn test
```

### Köra enskilda moduler
```bash
mvn test -pl tests-selenium
mvn test -pl tests-playwright
mvn test -pl tests-cypress
```

## Testresultat och Prestandajämförelse

### Prestandajämförelse per Scenario

| Scenario | Selenium (ms) | Playwright (ms) | Cypress (ms) | **Snabbast** | **Vinnare** |
|----------|---------------|-----------------|--------------|--------------|-------------|
| **Annonsera** | 1778 | 1095 | **822** | 822 ms | **Cypress** |
| **Efterlysningar** | 7989 | 6971 | **6051** | 6051 ms | **Cypress** |
| **Efterlysningar ?landskapsid=16** | 4227 | 2933 | **1478** | 1478 ms | **Cypress** |
| **Efterlysningar anchor Småland** | 11243 | 20151 | **8771** | 8771 ms | **Cypress** |
| **Enkel sökning resultat** | 7498 | **5272** | 5838 | 5272 ms | **Playwright** |

### Sammanfattning

- **Cypress vann 4 av 5 scenarion** (Annonsera, Efterlysningar, Efterlysningar query, Efterlysningar anchor)
- **Playwright vann 1 av 5 scenarion** (Enkel sökning resultat)
- **Selenium** var konsekvent långsammast i alla scenarion

### Genomsnittliga Exekveringstider

- **Cypress**: 4 592 ms i genomsnitt ⚡
- **Selenium**: 6 547 ms i genomsnitt
- **Playwright**: 7 284 ms i genomsnitt

### Analys

**Cypress** demonstrerade den bästa övergripande prestandan för testning av Stugnet-webbplatsen. De främsta anledningarna till detta är sannolikt:

1. **Nativ JavaScript-exekvering** - Cypress körs direkt i webbläsaren tillsammans med applikationen
2. **Automatisk väntemekanism** - Cypress väntar automatiskt på element utan explicit konfiguration
3. **Optimerad nätverkshantering** - Effektiv hantering av HTTP-förfrågningar och svar
4. **Minimal overhead** - Mindre abstraktion jämfört med WebDriver-protokollet

**Playwright** visade bra prestanda för komplex formulärinteraktion och var snabbast i det mest avancerade scenariot (formulärinmatning och submission).

**Selenium**, trots att det är det mest etablerade ramverket, visade långsammare exekveringstider på grund av WebDriver-protokollets overhead och webbläsarkommunikation via HTTP.

## Teknisk Implementation

### Gemensamma Funktioner

Alla tre moduler:
- Är implementerade som Spring Boot-applikationer
- Använder JUnit 5 för testexekvering
- Konfigurerar target-URL via `application.yaml`
- Kör i headless-läge för CI/CD-kompatibilitet
- Samlar in och presenterar prestandadata i tabellformat efter testkörning
- Använder `@AfterAll` hooks för att skriva ut sammanfattande resultat

### Selenium-specifika Detaljer
- ChromeDriver med headless-läge
- WebDriverWait för explicit väntan
- Select-klassen för dropdown-hantering

### Playwright-specifika Detaljer
- Chromium-browser med headless-läge
- WaitUntilState.DOMCONTENTLOADED för sidladdning
- waitForNavigation för klickbaserad navigering

### Cypress-specifika Detaljer
- Electron-browser för headless-exekvering
- Frontend-maven-plugin för Node.js/npm-integration
- js-yaml för att läsa Spring Boot configuration
- Custom Cypress task för tabellformaterad output

## Konfiguration

Target-URL är konfigurerad i `application.yaml` för varje modul:

```yaml
app:
  target-url: https://www.stugnet.se/
```

Cypress läser denna konfiguration dynamiskt via `cypress.config.js`:

```javascript
const yaml = require("js-yaml");
const parsed = yaml.load(fs.readFileSync(appConfigPath, "utf8"));
const targetUrl = parsed?.app?.["target-url"] ?? "https://www.stugnet.se/";
```

## Slutsatser

Detta examensarbete visar att valet av testautomatiseringsramverk kan ha signifikant påverkan på testexekveringstiden. För moderna webbapplikationer rekommenderas:

- **Cypress** för snabba feedback-loopar och optimal prestanda
- **Playwright** för cross-browser-testning med bra prestanda
- **Selenium** för legacy-system eller när WebDriver-standarden krävs

Alla tre ramverk är fullt funktionella och kan användas för produktionstestning, men prestandaskillnaderna bör beaktas vid val av testverktyg för stora testsuiter.

## Författare

Examensarbete genomfört som del av mjukvarutestning och kvalitetssäkring.

## Licens

Detta projekt är skapat i utbildningssyfte.

