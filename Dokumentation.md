# Outpost Meridian – lagersystem
## Projektdokumentation

**Nova Forge Games – Java-prototype**  
**Teknologi:** Java 17, Maven, IntelliJ IDEA og filhåndtering  
**Gruppemedlemmer:** Lucas og Kevin  
**Dato:** 18. december 2026

---

## 1. Indledning

Formålet med projektet er at udvikle et inventory-system til science fiction-spillet *Outpost Meridian*. Spilleren skal kunne holde styr på de genstande, der bliver samlet under en ekspedition. Systemet skal blandt andet kunne tilføje, fjerne, søge efter og sortere genstande. Samtidig skal det kontrollere, at spilleren ikke bærer mere end 60 kg, og at antallet af anvendte slots ikke overstiger den aktuelle kapacitet.

Vi har valgt en konsolbaseret brugergrænseflade. Det gør det muligt at fokusere på Java, objektorienteret programmering og de centrale funktioner uden først at bruge meget tid på grafisk opsætning. Løsningen er en prototype og ikke et færdigt spilsystem.

## 2. Analyse og afgrænsning

### 2.1 Problem og aktør

Den primære aktør er spilleren. Spilleren skal kunne administrere sit udstyr gennem en menu. Systemet skal reagere på brugerens valg og give forståelige beskeder, hvis en handling ikke kan gennemføres.

### 2.2 Funktionelle krav

| ID | Krav | Prioritet |
|---|---|---|
| F1 | Spilleren kan se sine genstande | Skal |
| F2 | Spilleren kan tilføje og fjerne genstande | Skal |
| F3 | Spilleren kan søge efter genstande på navn | Skal |
| F4 | Spilleren kan sortere efter navn, vægt og kategori | Skal |
| F5 | Samlet vægt må ikke overstige 60 kg | Skal |
| F6 | Inventory starter med 40 slots og kan udvides til 160 | Skal |
| F7 | Forbrugsvarer kan samles i stakke | Skal |
| F8 | Håndudstyr skal understøtte primær hånd, off-hand og udstyr, der kræver begge hænder | Skal |
| F9 | Data kan gemmes og indlæses | Skal |
| F10 | Statistikker og avancerede filtre | Kan |

### 2.3 Ikke-funktionelle krav

Programmet skal være overskueligt at bruge, have en tydelig opdeling i klasser og pakker og håndtere ugyldigt input uden at lukke unødigt ned. Koden skal være til at læse og kunne udvides med flere genstandstyper.

### 2.4 Afgrænsning

Vi har valgt ikke at udvikle en grafisk brugergrænseflade, login, multiplayer, økonomisystem eller database. Slot-oplåsning sker i prototypen gennem en menu, hvor spilleren angiver antal slots. I en senere version kan dette kobles til spillets valuta eller belønningssystem. Udstyrstilstanden gemmes heller ikke mellem programkørsler i denne prototype.

## 3. Brugsscenarier

**Brugsscenarie: Tilføj genstand**

- Aktør: Spiller
- Forudsætning: Programmet er startet.
- Hovedforløb: Spilleren vælger tilføj, vælger en eksempelgenstand, og systemet kontrollerer vægt og slots. Hvis der er plads, tilføjes genstanden.
- Alternativt forløb: Hvis vægt eller slots overskrides, afvises handlingen, og spilleren får en fejlbesked.
- Efterfølgende tilstand: Genstanden findes i inventory.

**Brugsscenarie: Søg efter genstand**

- Aktør: Spiller
- Hovedforløb: Spilleren indtaster en søgetekst. Systemet gennemgår genstandenes navne og viser de matchende resultater.
- Efterfølgende tilstand: Lageret ændres ikke.

**Brugsscenarie: Gem lager**

- Aktør: Spiller
- Hovedforløb: Spilleren vælger gem. Repository-klassen skriver kapacitet og genstande til en tekstfil.
- Alternativt forløb: Hvis filen ikke kan skrives, vises en fejlbesked.

## 4. Domænemodel og UML

De centrale begreber er `Inventory`, `Item`, `Weapon`, `Armor`, `Tool` og `Consumable`. Et lager indeholder flere genstande. De konkrete genstandstyper nedarver fælles data fra `Item`. Våben og værktøj implementerer interfacet `HandEquippable`, fordi de kan udstyres i hænderne.

### 4.1 Klassediagram (forenklet)

```mermaid
classDiagram
    class Item {
      <<abstract>>
      -String id
      -String name
      -double unitWeight
      -Category category
      -int quantity
      +getTotalWeight() double
      +getTypeCode() String
    }
    class Weapon {
      -HandUse handUse
      -int damage
    }
    class Armor {
      -int protection
    }
    class Tool {
      -HandUse handUse
    }
    class Consumable {
      -int maxStack
      +withQuantity(int) Consumable
    }
    class HandEquippable {
      <<interface>>
      +getHandUse() HandUse
    }
    class Inventory {
      -List~Item~ items
      -int availableSlots
      +addItem(Item) void
      +removeItem(String) boolean
      +searchByName(String) List
      +getTotalWeight() double
    }
    class EquipmentManager {
      -Item primaryHand
      -Item offHand
      -Item twoHands
      +equip(Item, Inventory) void
    }
    Item <|-- Weapon
    Item <|-- Armor
    Item <|-- Tool
    Item <|-- Consumable
    HandEquippable <|.. Weapon
    HandEquippable <|.. Tool
    Inventory o-- Item
    EquipmentManager --> Inventory
```

Diagrammet viser, at `Inventory` har en liste af `Item`-objekter. Det er en form for aggregering: inventory samler objekter, men genstandene er modelleret som selvstændige objekter. Arv bruges til fælles egenskaber, mens interfacet beskriver en bestemt funktionalitet.

### 4.2 Systemsekvensdiagram: Tilføj genstand

```mermaid
sequenceDiagram
    actor Spiller
    participant Menu as ConsoleMenu
    participant Inventory
    Spiller->>Menu: Vælger tilføj genstand
    Menu->>Inventory: addItem(item)
    Inventory->>Inventory: Kontroller vægt
    Inventory->>Inventory: Kontroller slots
    alt Plads til genstanden
        Inventory-->>Menu: Genstand tilføjet
        Menu-->>Spiller: Vis succesbesked
    else Ikke plads
        Inventory-->>Menu: Exception
        Menu-->>Spiller: Vis fejlbesked
    end
```

Diagrammet er et systemsekvensdiagram i forenklet form. Det viser aktøren og systemets eksterne reaktion. I designfasen kan det udvides med de interne objekter.

## 5. Arkitektur og ansvarsfordeling

Projektet er delt op i fire pakker:

- `model`: Domæneklasser og enums. Her ligger data om genstandene.
- `service`: Regler og funktionalitet, eksempelvis vægtkontrol, slots og udstyr.
- `storage`: Gemning og indlæsning fra fil.
- `ui`: Konsolmenu og brugerinput.

`Main` starter programmet. `ConsoleMenu` håndterer brugerens valg, men selve reglerne for inventory ligger i `Inventory`. Det betyder, at reglerne ikke behøver at blive gentaget i menuen.

Arkitekturen minder om en simpel lagdelt arkitektur med brugergrænseflade, logik og dataadgang. Den er ikke en fuld MVC-implementering, fordi prototypen ikke har en separat controller- og view-struktur.

## 6. Implementering

### 6.1 Objektorientering

`Item` er en abstrakt klasse, fordi alle genstande har fælles oplysninger som ID, navn, beskrivelse og vægt, men konkrete typer har forskellige ekstra oplysninger. `Weapon`, `Armor`, `Tool` og `Consumable` arver fra `Item`.

Attributterne er private, så andre klasser ikke kan ændre dem direkte. Det er indkapsling. Konstruktøren kontrollerer blandt andet, at navn og ID ikke er tomme, og at vægt og antal er gyldige.

### 6.2 Datastrukturer

Lageret bruger `ArrayList<Item>`, fordi antallet af genstande ændrer sig under spillet. En liste er derfor mere praktisk end et almindeligt array med fast størrelse. Metoden `getItems()` returnerer en unmodifiable view, så andre klasser ikke kan ændre listen direkte.

Søgning udføres med streams, og sortering bruger Javas `Comparator`. Det giver kort kode og gør sorteringskriterierne tydelige. En `HashMap` kunne være relevant i en større version, hvis opslag på ID skulle være hurtigere ved mange tusinde genstande.

### 6.3 Vægt og slots

`Inventory` har konstanterne `MAX_WEIGHT`, `MAX_SLOTS` og `START_SLOTS`. De er `static final`, fordi værdierne er fælles for alle inventory-instanser og ikke skal ændres.

Før en genstand tilføjes, kontrollerer systemet den samlede vægt. For almindelige genstande bruges ét slot. Forbrugsvarer har en maksimal stakkens størrelse, og systemet fylder først eksisterende stakke, før det opretter nye. På den måde udnyttes pladsen bedre.

### 6.4 Håndudstyr

`HandEquippable` er et interface, som `Weapon` og `Tool` implementerer. `HandUse` beskriver, om genstanden bruger primær hånd, off-hand eller begge hænder. `EquipmentManager` sørger for, at udstyr, der kræver begge hænder rydder de to andre håndpladser, og at andet håndudstyr ikke kan udstyres, mens et våben, der kræver begge hænder er aktivt.

### 6.5 Filhåndtering

`InventoryRepository` gemmer data i `data/inventory.txt`. Tekstfelter Base64-kodes, så specialtegn ikke ødelægger det simple semikolonseparerede format. Ved indlæsning genskabes de konkrete objekttyper ud fra en typekode.

## 7. Validering og fejlhåndtering

Der valideres både i modelklasserne og i servicelaget. Eksempelvis afvises negativ vægt, tomme navne og ugyldige stakkens størrelser. Hvis vægt eller slots overskrides, kastes en `IllegalStateException`. Menuen fanger fejlene og viser en besked, så programmet kan fortsætte.

`IOException` håndteres ved indlæsning og gemning, fordi filadgang kan fejle. Det er en checked exception. `IllegalArgumentException` og `IllegalStateException` er unchecked exceptions og bruges til ugyldige argumenter eller handlinger.

## 8. Test

Følgende testcases bør gennemføres manuelt eller automatiseres i en senere version:

| Test | Handling | Forventet resultat |
|---|---|---|
| T1 | Tilføj genstand på 2 kg | Genstanden tilføjes |
| T2 | Forsøg at overskride 60 kg | Tilføjelse afvises |
| T3 | Tilføj energiceller flere gange | Eksisterende stack fyldes først |
| T4 | Lås slots op over 160 | Afvises |
| T5 | Søg efter del af et navn | Matchende genstande vises |
| T6 | Sortér efter vægt | Stigende vægt vises |
| T7 | Udstyr våben, der kræver begge hænder | Primær hånd og sekundær hånd ryddes |
| T8 | Gem og genindlæs | Genstande og slotkapacitet bevares |
| T9 | Indtast ukendt menupunkt | Fejlbesked vises, programmet fortsætter |

## 9. Iterativ udvikling og projektstyring

En hensigtsmæssig arbejdsform er at udvikle systemet i små trin. Først oprettes domæneklasserne, derefter inventory-funktionerne, så filhåndtering og til sidst menuen. Efter hvert trin testes den nye funktion, før næste del bygges ovenpå.

Et simpelt SCRUM-inspireret board kan have kolonnerne “Mangler”, “I gang” og “Færdig”. Opgaver kan eksempelvis være oprettelse af Item-klassen, implementering af vægtkontrol, søgning, filhåndtering og test. Hvis I arbejder i en gruppe, skal I indsætte de arbejdsopgaver og ansvarsområder, I faktisk har fordelt.

## 10. Evaluering og videreudvikling

Prototypen dækker de centrale funktioner, men der er også begrænsninger. Slot-oplåsning er ikke koblet til en valuta, udstyrstilstanden gemmes ikke, og brugergrænsefladen er kun tekstbaseret. Der er heller ikke en fuld automatiseret testpakke.

En videre version kunne bruge JavaFX, en database, automatiske JUnit-tests, filtrering efter kategori og vægt samt eksport af inventory-oversigter. Det ville også være relevant at gemme udstyrstilstanden og tilføje en særskilt klasse til håndtering af valuta og oplåsning.

Samlet set er opdelingen i model, service, storage og UI en styrke, fordi ændringer i brugergrænsefladen ikke behøver at ændre reglerne i inventory. En svaghed er, at `ConsoleMenu` stadig har ansvar for flere brugerflows, og at filformatet er hjemmelavet. Det er acceptabelt i en lille prototype, men bør forbedres, hvis systemet vokser.

---

## Bilag A – eksempel på central kode

```java
public void addItem(Item item) {
    Objects.requireNonNull(item, "Genstanden må ikke være null.");

    if (getTotalWeight() + item.getTotalWeight() > MAX_WEIGHT) {
        throw new IllegalStateException(
            "Genstanden overskrider bærevægten på 60 kg."
        );
    }

    // Herefter kontrolleres slots og genstanden tilføjes.
}
```

Metoden viser validering og en forretningsregel. Lagerklassen beskytter dermed systemets data, uanset hvilken del af programmet der kalder metoden.

## Bilag B – pakkestruktur

```text
dk.novaforge
├── Main
├── model
│   ├── Item
│   ├── Weapon
│   ├── Armor
│   ├── Tool
│   ├── Consumable
│   ├── Category
│   ├── HandUse
│   └── HandEquippable
├── service
│   ├── Inventory
│   └── EquipmentManager
├── storage
│   └── InventoryRepository
└── ui
    └── ConsoleMenu
```

**Bemærkning:** Testoversigten beskriver de test, der bør gennemføres. Den skal ikke forstås som dokumentation for, at alle test allerede er kørt.
