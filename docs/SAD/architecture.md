# SportBook — layered architecture

## Stili i zgjedhur

SportBook përdor **Layered Architecture (arkitekturë me shtresa)**. Është një aplikacion web me një backend Spring Boot dhe një frontend React. Katër modulet funksionale paraqiten në secilën prej tri shtresave të backend-it. Një modul përfaqëson funksionalitet biznesi që kalon përmes shtresave; nuk është një aplikacion ose shërbim i veçantë.

## Shtresat dhe drejtimi i varësive

```text
React UI → Presentation → Business → Data → MySQL
```

- **Presentation** — REST controllers, request/response DTO dhe ndërveprimi HTTP. React është ndërfaqja e përdoruesit dhe komunikon me backend-in përmes API-së.
- **Business** — shërbimet e rasteve të përdorimit, modelet e biznesit dhe rregullat e tyre. Këtu qëndron sjellja e moduleve.
- **Data** — qasja në databazë: JPA entities, repository implementations dhe mapper-at. Databaza përdor Code First: entitetet JPA në kod janë burimi i skemës, dhe Hibernate i krijon/përditëson tabelat.

Brenda një moduli, Presentation thërret Business; Business thërret Data; Data komunikon me MySQL. Controller-at nuk thërrasin repository-t drejtpërdrejt. Çdo shtresë varet vetëm nga shtresa menjëherë poshtë saj.

## Modulet në shtresa

Çdo modul ka paketat e veta në të tria shtresat:

- **Facility Management** — `facility` te Presentation, Business dhe Data.
- **Booking Management** — `booking` te Presentation, Business dhe Data.
- **Payment & Pricing** — `payment` te Presentation, Business dhe Data.
- **Review & Feedback** — `review` te Presentation, Business dhe Data.

Kështu, përgjegjësia e secilit anëtar mund të ndiqet nëpër të gjitha shtresat e modulit të tij. Komunikimi ndërmjet moduleve përshkruhet përmes shërbimeve të tyre të biznesit; modulet nuk janë aplikacione të ndara.

> Kërkesat e lëndës përcaktojnë që numri i moduleve të jetë i barabartë me numrin e anëtarëve të grupit. Skeleti aktual ka katër module sepse ky ishte ndarja e planifikuar; nëse grupi nuk ka katër anëtarë, emrat dhe numri i moduleve duhet të përshtaten para SAD/DDD dhe implementimit.

## Përmbajtja e paketave

- `presentation/<module>/controller` — endpoint-et REST të modulit.
- `presentation/<module>/dto` — formatet hyrëse dhe dalëse të API-së.
- `business/<module>/service` — rastet e përdorimit dhe koordinimi i rregullave.
- `business/<module>/model` — modelet e biznesit.
- `data/<module>/entity` — modelet e persistence/JPA.
- `data/<module>/repository` — qasja e modulit në të dhëna.
- `data/<module>/mapper` — përkthimi mes modeleve të biznesit dhe atyre të persistence.
- `common` — konfigurim, siguri dhe trajtim i gabimeve të përbashkëta; nuk llogaritet si modul biznesi.

Nënfolderat janë organizim i paketave dhe mund të shtohen vetëm kur ka klasa reale për t'i vendosur aty.

## Frontend

Frontend-i organizohet sipas funksionaliteteve në `features/facility`, `booking`, `payment`, `review` dhe `auth`. Këto janë pjesë të UI-së, jo module shtesë të backend-it. `shared` përmban komponentët dhe mjetet e ripërdorshme.

## Kufiri i skeletit aktual

Ky dokument dhe struktura e paketave përcaktojnë stilin dhe ndarjen. Ata nuk implementojnë ende funksionalitetet, kontratat e shërbimeve, modelin e databazës ose autentikimin. Pagesat janë planifikuar si simulim.

