# Outpost Meridian – lagersystem

**Gruppe:** Lucas og Kevin  
**Dato:** 18. december 2026  
**Teknologi:** Java 17 og Maven

## Om projektet

Outpost Meridian er et mindre Java-projekt, hvor vi har arbejdet med et lagersystem til et science fiction-spil. Tanken er, at spilleren skal kunne holde styr på de genstande, der bliver samlet undervejs, og samtidig have overblik over vægt, lagerplads og udstyr.

Programmet kører i konsollen. Vi har valgt den løsning, så vi kunne koncentrere os om funktionaliteten og de objektorienterede dele af Java frem for at bruge tid på en grafisk brugerflade.

## Funktioner

- Vise genstandene i lageret.
- Tilføje og fjerne genstande.
- Søge efter genstande ud fra navn.
- Sortere genstande efter navn, vægt eller kategori.
- Kontrollere, at den samlede vægt ikke overstiger 60 kg.
- Starte med 40 pladser og udvide lageret op til 160 pladser.
- Samle forbrugsvarer i stakke.
- Udstyre våben og værktøj i primær hånd, sekundær hånd eller begge hænder.
- Gemme lagerets indhold i en lokal tekstfil og indlæse det igen.
- Håndtere ugyldige valg og forsøg på at overskride lagerets grænser.

## Opbygning

Koden er delt op i pakker, så de forskellige dele af programmet har hvert sit ansvar:

- `model` indeholder genstandstyperne og de fælles egenskaber.
- `service` indeholder reglerne for lageret og udstyr.
- `storage` står for at gemme og indlæse data.
- `ui` indeholder menuen, som brugeren arbejder med.

Programmet startes fra `dk.novaforge.Main`.

## Afgrænsning

Dette er en prototype med en tekstbaseret menu. Lagerets indhold gemmes lokalt i en tekstfil. Udvidelse af lagerplads er endnu ikke koblet til en valuta eller et belønningssystem, og udstyr i hænderne gemmes ikke, når programmet lukkes. Der er heller ikke lavet automatiserede JUnit-tests eller en grafisk brugerflade i denne version.
