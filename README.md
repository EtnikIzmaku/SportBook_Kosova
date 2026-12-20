# SportBook Kosova

Platformë web për kërkimin dhe rezervimin e fushave sportive në Kosovë.

Sportistët kërkojnë fusha, zgjedhin orarin e lirë, rezervojnë dhe kryejnë pagesa të simuluara. Pas përfundimit të rezervimit mund të vlerësojnë objektin. Pronarët menaxhojnë objektet, fushat, oraret dhe çmimet, ndërsa administratorët shqyrtojnë objektet dhe vlerësimet.

Projekt grupor për lëndën Dizajni i Sistemit të Softuerit, Kolegji UBT, 2026.

## Ekipi

- Hafir
- Etnik
- Rinor
- Amar

## Tabela e përgjegjësive

Secili anëtar përshkruan modulin e vet në SAD, e zhvillon në DDD dhe e implementon në shtresat e backend-it dhe në frontend.

Paketat e backend-it janë nën `com.sportbook`. Klasat e moduleve ndajnë paketat `api.controller`, `api.dto`, `service`, `domain` dhe `repository`.

<table>
  <thead>
    <tr>
      <th>Moduli</th>
      <th>Anëtari</th>
      <th>Përgjegjësia</th>
      <th>Paketat dhe klasat</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td>Facility</td>
      <td>Hafir</td>
      <td>Menaxhimi dhe miratimi i objekteve, fushave, sporteve, orareve dhe kërkimi sipas vendndodhjes.</td>
      <td><code>api.controller</code> — <code>FacilityController</code>, <code>CourtController</code>, <code>ScheduleController</code><br><code>api.dto</code> — <code>FacilityRequest</code>, <code>FacilityResponse</code>, <code>CourtRequest</code>, <code>CourtResponse</code>, <code>CourtSearchRequest</code>, <code>CourtSearchResponse</code>, <code>ScheduleRequest</code>, <code>ScheduleResponse</code>, <code>SportResponse</code><br><code>service</code> — <code>FacilityService</code>, <code>CourtService</code>, <code>ScheduleService</code> dhe realizimet e tyre, <code>DistanceStrategy</code>, <code>HaversineDistanceStrategy</code>, <code>EuclideanDistanceStrategy</code><br><code>domain</code> — <code>Facility</code>, <code>FacilityStatus</code>, <code>Court</code>, <code>CourtStatus</code>, <code>Sport</code>, <code>OperatingSchedule</code>, <code>ScheduleType</code>, <code>GeoLocation</code>, <code>CourtSearchResult</code><br><code>repository</code> — <code>FacilityRepository</code>, <code>CourtRepository</code>, <code>SportRepository</code>, <code>OperatingScheduleRepository</code>, entitetet dhe mapper-at përkatës<br><code>frontend/src/features/facility</code></td>
    </tr>
    <tr>
      <td>Booking</td>
      <td>Etnik</td>
      <td>Disponueshmëria, krijimi, konfirmimi, anulimi dhe përfundimi i rezervimeve.</td>
      <td><code>api.controller</code> — <code>BookingController</code>, <code>AvailabilityController</code>, <code>BookingControllerAdvice</code><br><code>api.dto</code> — <code>BookingRequest</code>, <code>BookingResponse</code>, <code>CancelBookingRequest</code>, <code>AvailabilityResponse</code>, <code>AvailabilitySlotResponse</code>, <code>TimeSlotResponse</code><br><code>service</code> — <code>BookingService</code>, <code>AvailabilityService</code>, <code>BookingAvailability</code> dhe realizimet e tyre, <code>BookingValidationService</code>, <code>BookingLifecycleScheduler</code><br><code>domain</code> — <code>Booking</code>, <code>BookingStatus</code>, <code>TimeSlot</code><br><code>repository</code> — <code>BookingEntity</code>, <code>BookingMapper</code>, <code>BookingRepository</code><br><code>frontend/src/features/booking</code></td>
    </tr>
    <tr>
      <td>Pricing &amp; Payment</td>
      <td>Rinor</td>
      <td>Rregullat e çmimeve, përllogaritja e ofertës, pagesat e simuluara dhe rimbursimet.</td>
      <td><code>api.controller</code> — <code>PricingController</code>, <code>QuoteController</code>, <code>PaymentController</code><br><code>api.dto</code> — <code>PriceRuleRequest</code>, <code>PriceRuleResponse</code>, <code>QuoteRequest</code>, <code>QuoteResponse</code>, <code>PaymentRequest</code>, <code>PaymentResponse</code>, <code>RefundRequest</code><br><code>service</code> — <code>PricingService</code>, <code>CourtPricing</code>, <code>QuoteService</code>, <code>PaymentService</code> dhe realizimet e tyre, <code>RefundCancellationService</code><br><code>domain</code> — <code>PriceRule</code>, <code>Quote</code>, <code>Payment</code>, <code>PaymentStatus</code><br><code>repository</code> — <code>PriceRuleEntity</code>, <code>PriceRuleMapper</code>, <code>PriceRuleRepository</code>, <code>PaymentEntity</code>, <code>PaymentMapper</code>, <code>PaymentRepository</code><br><code>frontend/src/features/payment</code></td>
    </tr>
    <tr>
      <td>Review</td>
      <td>Amar</td>
      <td>Vlerësimet pas rezervimit, përgjigjet e pronarit, raportimet dhe moderimi.</td>
      <td><code>api.controller</code> — <code>ReviewController</code>, <code>ReviewReportController</code><br><code>api.dto</code> — <code>CreateReviewRequest</code>, <code>ReviewResponse</code>, <code>CreateReviewReportRequest</code>, <code>ReviewReportResponse</code>, <code>OwnerReplyRequest</code>, <code>ModerationRequest</code>, <code>ResolveReviewReportRequest</code><br><code>service</code> — <code>ReviewService</code>, <code>ReviewReportService</code> dhe realizimet e tyre<br><code>domain</code> — <code>Review</code>, <code>ReviewStatus</code>, <code>ReviewReport</code>, <code>ReviewReportStatus</code><br><code>repository</code> — <code>ReviewEntity</code>, <code>ReviewMapper</code>, <code>ReviewRepository</code>, <code>ReviewReportEntity</code>, <code>ReviewReportMapper</code>, <code>ReviewReportRepository</code><br><code>frontend/src/features/review</code></td>
    </tr>
    <tr>
      <td>Punë e përbashkët</td>
      <td>I gjithë grupi</td>
      <td>Modeli konceptual, skeleti i arkitekturës, autentifikimi, rolet dhe komponentët e përbashkët.</td>
      <td><code>com.sportbook</code> — <code>BackendApplication</code><br><code>common.security</code>, <code>presentation.common.security</code>, <code>data.security</code> — autentifikimi dhe përdoruesit<br><code>common.exception</code> — <code>GlobalExceptionHandler</code><br><code>backend/src/main/resources</code> — konfigurimi i aplikacionit<br><code>frontend/src/features/auth</code>, <code>frontend/src/shared</code>, <code>frontend/src/routes</code></td>
    </tr>
  </tbody>
</table>

## Dokumentimi

Dokumentimi në shqip është mbledhur në [SportBook Kosova Dokumentimi](docs/SportBook_Kosova%20Dokumentimi.docx). Burimet e diagrameve ruhen në formatin draw.io.

<table>
  <thead>
    <tr>
      <th>Dokumenti</th>
      <th>Vendndodhja</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td>Modeli konceptual</td>
      <td><a href="docs/conceptual-model/Modeli%20Konceptual.drawio">Diagrami konceptual</a></td>
    </tr>
    <tr>
      <td>Dokumenti i arkitekturës (SAD)</td>
      <td><a href="docs/SAD/">SAD</a> dhe <a href="docs/SAD/diagrams/">diagramet</a></td>
    </tr>
    <tr>
      <td>Dokumenti i dizajnit të detajuar (DDD)</td>
      <td><a href="docs/DDD/">DDD</a> dhe <a href="docs/DDD/diagrams/">diagramet</a></td>
    </tr>
  </tbody>
</table>

## Teknologjitë

- **Backend** — Java 21, Spring Boot, Maven, JPA dhe Hibernate.
- **Frontend** — React, React Router dhe Vite.
- **Databaza** — MySQL me emrin `sportbook_db`.

## Struktura e projektit

```text
.
├── backend/     Aplikacioni Java dhe testet Maven
├── frontend/    Ndërfaqja React
└── docs/        Dokumentimi dhe burimet e diagrameve
```

## Nisja lokale

Për backend-in nevojiten Java 21 dhe MySQL me databazën lokale `sportbook_db`. Përdorni konfigurimin lokal të databazës së projektit.

Nga `backend` në PowerShell

```powershell
.\mvnw.cmd spring-boot:run
```

Nga `frontend` në një terminal tjetër

```powershell
npm install
npm run dev
```

Hapni adresën që shfaq Vite në terminal. Backend-i duhet të jetë aktiv për faqet që marrin të dhëna.

## Testimi

Nga `backend`

```powershell
.\mvnw.cmd test
```

Nga `frontend`

```powershell
npm run build
npm run lint
```

Testi i nisjes së backend-it kërkon lidhje funksionale me databazën lokale.
