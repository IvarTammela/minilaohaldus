# Mini laohaldusrakendus

Java konsoolirakendus väikese poe laoseisu haldamiseks. Grupp: TAK25.

## Eesmärk

Poe töötaja näeb ühest kohast, mis tooted on laos, kui palju neid on ja mis on lao väärtus.
Rakendus aitab leida otsa saanud ja aegunud kaupu ning hoiab andmed failis, nii et need
säilivad ka pärast rakenduse sulgemist.

Esimene versioon (programmeerimise aine ülesanne) oskas tooteid lisada, otsida ja koguseid muuta,
aga kõik andmed kadusid sulgemisel. Edasiarenduses lisandus:

| Funktsioon | Kus koodis |
|---|---|
| **Andmete püsivus**: ladu salvestatakse pärast iga muudatust faili `data/products.csv` ja laetakse käivitamisel | `ProductRepository`, `CsvProductRepository` |
| **Sortimine ja filtreerimine**: nimekiri kategooria järgi, sorteeritud nime, hinna, koguse või laoväärtuse järgi | `ProductSort`, `Inventory.list()` |
| **Aegunud toidukaubad**: parim enne on päris kuupäev (`LocalDate`), menüü näitab aegunud tooteid | `FoodProduct.isExpired()`, `Inventory.findExpired()` |
| **Toote eemaldamine** kinnitusküsimusega | `Inventory.removeByName()` |
| **Veahaldus**: vigane kuupäev, hind või kogus küsitakse uuesti; vigane andmefail annab reanumbriga teate ja rakendus ei kirjuta seda üle | `InputReader`, `StorageException` |

## Nõuded

- Java 17 või uuem (`java -version`)
- Muud pole vaja: JUnit 4 jar-failid on kaustas `lib/`, Maveni ega Gradle'it ei kasutata.

## Käivitamine

Windowsis topeltklõps `run.bat` peale või terminalis:

```
run.bat
```

Käsitsi (ka Linux/macOS, seal klassiraja eraldaja on `:`):

```
javac -encoding UTF-8 -d out src/*.java
java -Dsun.stdout.encoding=UTF-8 -cp out Main
```

Esimesel käivitamisel luuakse `data/products.csv` nelja näidistootega. Teise andmefaili saab anda argumendiga:
`java -cp out Main minuladu.csv`. Kui värvid kuvatakse imelike märkidena, käivita enne `set NO_COLOR=1`.

## Testid

Kõik testid ühe käsuga:

```
run_tests.bat
```

Skript kompileerib rakenduse ja testid kausta `out-test/` ning käivitab kõik `test/*Test.java` klassid JUnit 4-ga.
Oodatav tulemus: `OK (20 tests)`.

| Testiklass | Mida kontrollib |
|---|---|
| `ProductTest` | koguse muutmine, liiga suure koguse eemaldamine (veajuht), negatiivne hind |
| `InventoryTest` | topelt lisamine, otsing, koguväärtus, eemaldamine |
| `FoodProductTest` | aegumine (ka piirjuht „täna"), vigane kuupäev, aegunud toodete leidmine |
| `SortAndFilterTest` | sortimine hinna järgi, filtreerimine kategooria järgi, lao järjekord ei muutu |
| `CsvProductRepositoryTest` | salvestamine + uuesti laadimine (taaskäivitus), puuduv fail, vigane rida |

Testid ei sõltu tänasest kuupäevast: `isExpired()` ja `findExpired()` saavad päeva parameetrina.

## Arhitektuur

```
Main  ──>  InventoryApp  ──>  Inventory  ──>  Product (abstract)
            │    │                              ├── FoodProduct
            │    └──> InputReader               └── ElectronicProduct
            │
            └──> ProductRepository (interface)
                       └── CsvProductRepository
ConsoleUi: kõik väljund (värvid, tabelid, teated)
```

| Klass | Vastutus |
|---|---|
| `Main` | paneb osad kokku: valib andmefaili, laeb lao, käivitab menüü |
| `InventoryApp` | menüü ja kasutaja tegevused; salvestab pärast iga muudatust |
| `InputReader` | sisendi lugemine ja kontroll, küsib uuesti kuni sisend sobib |
| `Inventory` | toodete hoidmine, otsing, sortimine, filtreerimine, koguväärtus |
| `Product`, `FoodProduct`, `ElectronicProduct` | toote andmed ja reeglid (kogus ei lähe negatiivseks, aegumine) |
| `ProductSort` | sortimisviisid, igaühel oma `Comparator` |
| `ProductRepository`, `CsvProductRepository` | andmete salvestamine ja laadimine |
| `ConsoleUi` | konsooli välimus |

### OOP põhimõtted

**Kapseldamine** – `Product` väljad on `private`. Kogust saab muuta ainult `increaseQuantity()` ja
`decreaseQuantity()` kaudu, mis ei lase kogusel negatiivseks minna. `Inventory` annab välja ainult muutmatu vaate.

**Abstraktsioon** – `Product` on abstraktne klass, `ProductRepository` on liides. `InventoryApp` ei tea,
kas andmed on CSV-failis või mujal: ta kutsub ainult `repository.save(...)`.

**Pärilus** – `FoodProduct` ja `ElectronicProduct` laiendavad `Product` klassi.

**Polümorfism** – `Product.isExpired()` tagastab vaikimisi `false`, `FoodProduct` kirjutab selle üle.
`Inventory.findExpired()` kutsub seda kõigil toodetel, teadmata nende liiki. Samamoodi `getExtraInfo()` tabelis
ja `ProductSort` väärtused, millest igaüks annab oma `Comparator`-i.

## Miks CSV-fail?

- Andmeid on vähe (kümned kuni sajad tooted) ja neid kasutab üks inimene korraga, andmebaasi server oleks liiga suur.
- Faili saab avada Notepadi või Exceliga ja vajadusel käsitsi parandada.
- Ei vaja lisateeke: Java standardteek (`java.nio.file.Files`) piisab.
- Salvestamine käib ajutise faili kaudu (`products.csv.tmp` → `products.csv`), nii et katkestus ei jäta poolikut faili.
- Kuna rakendus sõltub liidesest `ProductRepository`, saab hiljem lisada näiteks `SqliteProductRepository`
  ilma menüü ega lao koodi muutmata.

Faili kuju (semikoolon eraldajaks, sest eestikeelses Excelis on koma kümnendmärk; nimi jutumärkides,
sest selles võib olla koma või semikoolon):

```
liik;nimi;hind;kogus;lisa
TOIT;"Piim 2,5%";1.19;24;2026-11-25
ELEKTROONIKA;"USB-C laadija";14.99;0;12
```

## Teadaolevad piirangud

- Toote nimi on unikaalne võti; sama nimega kahte erinevat toodet (nt eri tarnijalt) olla ei saa.
- Hind on `double`; suurte summade korral oleks täpsem `BigDecimal`.
- Kaks samaaegselt avatud rakendust samal failil kirjutavad teineteise muudatused üle.
- Toote hinda ja nime pärast lisamist muuta ei saa (ainult kogust); vajadusel tuleb toode eemaldada ja uuesti lisada.
- Tooteliike on kaks; uue liigi lisamiseks tuleb täiendada ka `CsvProductRepository` ja lisamise menüüd.
