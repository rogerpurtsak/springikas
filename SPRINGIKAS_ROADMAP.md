# Springikas — Spring Boot nullist iseseisva backendini

**Eesmärk:** osata iseseisvalt kavandada, ehitada, testida, turvata ja käivitada Spring Booti REST API ning osata selgitada, miks selle komponendid vajalikud on.

**Maht:** 8 episoodi kokku (esimene filmitud, seitse plaanitud). Üks arenev Java/Gradle'i projekt: programmeerija vabanduste generaator. Videod on 10–18 minuti orientiir, mitte range piir; õppimiseks ja iseseisvaks harjutamiseks tuleb varuda rohkem aega.

Viie episoodiga jääksid andmebaasid, testimine ja turvalisus liiga kokku surutuks. Kaheksa osa on mõistlik tuumik. Täiendteemad ei ole uued kohustuslikud episoodid.

## Ülevaade

| # | Video | Tulemus | Video aeg | Seis |
|---|---|---|---|---|
| 1 | Spring Boot ei ole tegelikult nii keeruline | Töötav JSON endpoint, controller, service ja DI | 10–12 min | Tehtud |
| 2 | Kuidas REST API tegelikult töötab? | CRUD ja korrektne HTTP käitumine | 12–16 min | Järgmine |
| 3 | Paneme backendi andmeid mäletama | PostgreSQL, JPA, Repository ja migratsioonid | 14–18 min | Plaan |
| 4 | Mis juhtub, kui kasutaja saadab täielikku jama? | DTO-d, valideerimine, korralikud veavastused ja päringute struktuur | 12–16 min | Plaan |
| 5 | Kuidas me teame, et kood päriselt töötab? | Unit-, web- ja integratsioonitestid | 12–18 min | Plaan |
| 6 | Kes tohib meie vabandusi kustutada? | Autentimine, autoriseerimine ja omanikuõigused | 15–18 min | Plaan |
| 7 | Kuidas backend päriselt internetti jõuab? | Docker, keskkonnad, CI, logid ja tervisekontroll | 14–18 min | Plaan |
| 8 | Ehitame päris rakenduse lõpuni | Frontend räägib backendiga; terviklik iseseisev lõputöö | 12–18 min | Plaan |

## Õppimise ja filmimise kokkulepe

- Iga episood algab eelmise osa päris probleemist, mitte definitsioonide loetelust.
- Enne filmimist kirjuta funktsionaalsus ise läbi ja oska seletada, mis toimub kapoti all.
- Koosta lühike märksõnaspikker, mitte päheõpitav skript. Jäta ruumi katsetamisele, huumorile ja loomulikele reaktsioonidele.
- Ära lase AI-l iseseisva ülesande lahendust valmis kirjutada. Kasuta seda esialgu vihjeteks, koodi ülevaatuseks ja tagasisideks.
- Iga osa lõpetab töötav demonstratsioon, vähemalt üks kontrollitav test/katse ning iseseisev ülesanne. Testimise põhiosa on episoodis 5, kuid lihtsaid kontrolle tee algusest peale.
- Säilita eelmise episoodi seis Git commit'i või tag'iga (nt episode-01 ... episode-08). Ära muuda tagasiulatuvalt ajaloolist videokoodi. Kontrolli Gradle'i ja Spring Booti tegelikku versiooni repos enne uute sõltuvuste lisamist.
- Ära commiti paroole, API võtmeid, kohalikke andmebaasi saladusi ega toormaterjali.

## 1. Spring Boot ei ole tegelikult nii keeruline — tehtud

**Keskne küsimus:** miks on Java veebirakenduse ehitamine Spring Bootiga lihtsam?

- Java, Spring Framework, Spring Boot; starter'id, auto-configuration ja sisseehitatud veebiserver.
- Gradle, Kotlin DSL, build.gradle.kts, src/main, resources, test ja application.properties.
- @SpringBootApplication, component scanning, Tomcati käivitamine.
- GET endpoint, @RestController ja @GetMapping; HTTP request/response ning localhost.
- ExcuseService, loogika eraldamine, konstruktoripõhine DI, Bean, IoC Container.
- Java record ja JSON-serialiseerimine.

**Demonstratsioon:** olemasolev /excuse endpoint tagastab juhusliku vabanduse. Controller kasutab Springi poolt ühendatud Service'i. Bean'i loomine toimub vaikimisi käivitumisel, mitte iga päringu ajal.

**Kontrollpunkt:** suuda alustada tühjast projektist ja taastada sama API ilma koodi kopeerimata; selgita, mis juhtub, kui service'i annotatsioon eemaldada.

## 2. Kuidas REST API tegelikult töötab?

**Hook:** praegu saame vabandust ainult küsida. Kuidas kasutaja ise uue vabanduse lisab?

1. HTTP meetodid, ressursi URL, CRUD ja JSON-i vastupidine teisendus.
2. Vabanduse andmemudel (id, message), esialgu mälus olev kollektsioon. Lihtsuse huvides võib kasutada järjendit; väldi jagatud muudetava oleku võistlustingimusi (nt sünkroniseeritud operatsioonid või ConcurrentHashMap koos AtomicLong ID-ga). See pole püsiv andmebaas.
3. GET /excuses ja GET /excuses/{id}; @PathVariable.
4. POST /excuses; @RequestBody, serveri loodud ID, 201 ja Location.
5. PUT /excuses/{id} ja DELETE /excuses/{id}; täielik asendus vs osaline PATCH — viimast vaid mõistena.
6. ResponseEntity ning 200, 201, 204, 400, 404 ja 500 tähendus. 404 päris puuduva ID puhul.
7. Testi curl'i, Postmani või VS Code REST Clientiga; säilita näidispäringud .http failis.

**Tulemus:** täismahus mälupõhine CRUD, vana /excuse jääb võimalusel juhusliku vabanduse funktsiooniks.

**Iseseisev ülesanne:** lisa kategooria ja GET /excuses?category=backend päring @RequestParam abil. Kontrolli olemasoleva ja puuduva ID käitumist.

**Üleminek:** serveri restart kustutab mälus loodud andmed. Järgmises osas parandame selle.

## 3. Paneme backendi andmeid mäletama

**Hook:** ma kirjutasin parima vabanduse valmis ja nüüd on see kadunud.

1. Relatsiooniline andmebaas: tabel, rida, primary key, foreign key ning SQL põhimõtted.
2. PostgreSQL lokaalselt (nt Docker Compose); JDBC ühendus ning application.properties / keskkonnamuutujad.
3. JPA on standard, Hibernate on teostus, Spring Data JPA lihtsustab andmepäringuid.
4. @Entity, @Id, @GeneratedValue; vajadusel uus entity klass; Repository / JpaRepository.
5. Controller → Service → Repository → Database; mälupõhise CRUD-i asendamine.
6. Tuletatud päringud (nt findByCategory). Lehitsemine ja sortimine lühidalt.
7. Skeemimuudatused Flyway migratsioonidega; vältida tootmises automaatset skeemi ümberkirjutamist.
8. @Transactional põhimõte: ühest loogilisest operatsioonist tervik. Seosed (ManyToOne), eager/lazy ja N+1 lühike sissejuhatus, sügavam harjutus eraldi.

**Tulemus:** pärast serveri ja rakenduse restart'i on vabandused alles.

**Iseseisev ülesanne:** lisa Category entity või kategooriatabel, migratsioon ja kategooriapõhine päring. Proovi luua uus kategooria ja selgita, kuidas foreign key töötab.

**Üleminek:** klient saadab tühja message'i või ebareaalse pikkusega teksti. Kuidas takistada rämpsandmeid?

## 4. Mis juhtub, kui kasutaja saadab täielikku jama?

**Hook:** meie API lubab salvestada andmebaasi täiesti tühja vabanduse.

1. Entity vs DTO; eraldi request ja response mudel; mitte siduda avalikku API-t otse andmebaasi struktuuriga.
2. Käsitsi mapping; MapStruct ei ole kohustuslik.
3. Jakarta Bean Validation: @Valid, @NotBlank, @Size. 400 vigase sisendi puhul.
4. Domeeniloogika ja business rules Service'is; andmebaasi piirangud täiendava kaitsekihina.
5. Tüüpilised exception'id; @RestControllerAdvice, @ExceptionHandler ja ProblemDetail. Ühtne veavastuste formaat ilma stack trace'i või saladusteta.
6. Filtreerimine, pagination ja sortimine vajadusel; mõistlikud piirid.
7. API dokumenteerimine: .http näited, soovi korral versiooniga ühilduv OpenAPI/Swagger UI.

**Tulemus:** korrektne API leping ning kontrollitavad 400/404 (ja konflikti puhul 409) vastused.

**Iseseisev ülesanne:** lisa reegel, et identset vabandust ei saa teist korda luua. Kontrolli vigast sisendit ja konflikti; vajadusel unikaalsuspiirang andmebaasis.

## 5. Kuidas me teame, et kood päriselt töötab?

**Hook:** muudan Service'is ühte asja. Kuidas teada, et ma ei lõhkunud ülejäänud API-t?

1. Testipüramiid: unit, web slice, integratsioon; Arrange–Act–Assert.
2. JUnit ja Mockito. Service'i test ilma Springi kontekstita; mock'i üksnes sõltuvus, mitte testitav objekt.
3. MockMvc ning sobivad Springi web-testimise tööriistad, lähtudes repo Booti versioonist.
4. @SpringBootTest integratsioonitest. Testcontainers PostgreSQL-iga, kui arvuti Dockerit toetab.
5. Õnnelik tee, puuduva ressursi ja vigase sisendi testid; andmete tegelik salvestamine ja migratsioonide käivitumine.
6. Gradle'i test ning hilisema CI aluseks üks korduvkäivitatav käsk.

**Tulemus:** rakendus on kaitstud peamiste regressioonide eest.

**Iseseisev ülesanne:** kirjuta esmalt läbikukkuv test uue vabanduse kustutamise reeglile, lisa lahendus ja näita rohelist testi. Tekita tahtlik regressioon ja veendu, et test leiab selle.

## 6. Kes tohib meie vabandusi kustutada?

**Hook:** praegu saab igaüks teise inimese vabanduse kustutada.

1. Authentication vs authorization; 401 vs 403.
2. Spring Security filter chain ning SecurityFilterChain.
3. Kasutaja ja rolli mõiste, omanikuga seotud andmed. Avalik GET, autentitud POST, muutmine/kustutamine ainult omanikule või adminile.
4. Valida üks toimiv autentimismeetod: API-le eelistada standardset OAuth2/OIDC resource server'it usaldatud identiteedipakkuja väljastatud tokeniga. Alternatiiv õppimiseks: Spring Security session/login koos turvalise paroolihashimise ja CSRF kaitsega. Ära ehita ise JWT väljastamise ega allkirjastamise süsteemi.
5. JWT sisu/purpose, tokeni valideerimine, aegumine; CORS ja CSRF erinevus. Kui valitakse session, selgita vastav voog ja CSRF põhjalikumalt. Ära keela neid kaitseid pimesi.
6. Ressursipõhine authorization: kasutaja ei tohi saada ligi teise kasutaja ressursile pelgalt ID muutmisega.
7. Security testid: anonüümne, õige omanik, vale omanik, admin.

**Tulemus:** kontrollitavate ligipääsureeglitega API. Ära käsitle seda veel auditeeritud tootmisturvalisusena.

**Iseseisev ülesanne:** loo kaks testkasutajat, veendu, et teine ei saa esimese vabandust muuta ega kustutada.

## 7. Kuidas backend päriselt internetti jõuab?

**Hook:** localhost töötab, aga keegi teine ei saa seda kasutada.

1. Gradle build, bootJar, java -jar; arendus- ja tootmiskeskkonna erinevus.
2. Spring profiles, externalized configuration, tüübiturvalised @ConfigurationProperties; saladused väljastpoolt repo.
3. Docker image, container, Dockerfile või sobiv buildpack; Docker Compose API ja PostgreSQL jaoks; volume andmete säilimiseks.
4. CI: GitHub Actions ehitab Gradle'i projekti ja läbib testid. Deployment ainult siis, kui valitud keskkond on valmis ning testid rohelised.
5. Logimine (SLF4J), Actuator health endpoint, tervisekontroll ja lihtsad mõõdikud; ära avalikusta tundlikke Actuator endpointe.
6. Käivita rakendus puhtas keskkonnas. Soovi korral päris hostitud demo HTTPS-iga; kui kontot/majutust ei ole, piisab lokaalsest konteineripõhisest deploy'st.
7. Veenduda, et andmed säilivad, migratsioonid töötavad ning vigast käivitumist saab logidest diagnoosida.

**Tulemus:** dokumenteeritud ja korratav käivitus, testitud build, tervisekontroll.

**Iseseisev ülesanne:** käivita rakendus värskest clone'ist, paigalda konfiguratsioon, testi health endpointi ja API-t; peata andmebaas ning diagnoosi vea põhjus logidest.

## 8. Ehitame päris rakenduse lõpuni

**Hook:** kas saame kogu seni õpitu üheks terviklikuks rakenduseks kokku panna?

1. Väike frontend (lihtne HTML/JS või olemasolev Reacti oskus; eesmärk pole õppida uut frontend framework'i).
2. fetch/HTTP, JSON, loading, veateated, kasutaja autentimise voog; sama origin või kitsas CORS konfiguratsioon.
3. Kuvame vabandused, lisame, muudame, kustutame; kontrollime õigusi ka backendis.
4. Lisa iseseisev uus vertikaalne funktsioon, näiteks lemmikvabandused: andmemudel, migratsioon, Repository, Service, DTO, Controller, valideerimine, õigused, test ja UI.
5. Näita kogu voogu: klient → HTTP → Security → Controller → Service → Repository → PostgreSQL → JSON vastus.
6. Kogemus puhtas keskkonnas, README, seadistamisnäited ja API kasutusjuhis.

**Tulemus:** üks kasutatav väike full-stack rakendus.

**Lõpueksam (enne AI abi kasutamist):** alusta uuest Spring Booti projektist ja ehita teise domeeniga API (nt ülesanded). Lisa CRUD, püsiv andmebaas ja migratsioon, DTO, valideerimine, veahaldus, kasutajaõigused, testid ning käivitatav Docker Compose. Oskad oma otsuseid põhjendada ja vigu diagnoosida. Kui mõni osa ei õnnestu, korda konkreetset teemat, mitte kogu videosarja.

## Teemade katvus ja teadlikud piirid

Põhikursus: Spring Core/DI, Boot konfiguratsioon, MVC/REST, HTTP/JSON, JPA/SQL, transaktsioonid, migratsioonid, andmemudel/DTO, valideerimine, veahaldus, testimine, Security, konfiguratsioon, Docker, CI, jälgitavus ja kliendiga integreerimine. Osa teemadest (nt transaktsioonide piirid, N+1, CI ja OIDC) on sissejuhatavad, mitte ekspertkursused.

Edasijõudnutele hiljem vajaduspõhiselt: WebFlux, reactive programming, Kafka/RabbitMQ, Redis/cache, scheduling, async, mikroteenused, distributed tracing, Kubernetes, Spring Batch, sügavam JPA optimeerimine. Neid ei ole vaja selle tuumkursuse läbimiseks.

## Allikad õppimiseks

- [Spring Guides](https://spring.io/guides) — praktilised ametlikud näited.
- [Spring Boot Reference](https://docs.spring.io/spring-boot/) — kontrolli oma versioonile vastavaid peatükke.
- [Spring Framework Reference](https://docs.spring.io/spring-framework/reference/) — Core, DI, MVC ja transaktsioonid.
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/)
- [Spring Security](https://docs.spring.io/spring-security/reference/)
- [Gradle User Manual](https://docs.gradle.org/current/userguide/userguide.html)

## Kontrollitud lähtepunkt enne episoodi 2

Repo main-harus on Java 17, Spring Boot 4.2.0 ja Gradle Kotlin DSL, sõltuvus `spring-boot-starter-webmvc`. `ExcuseController` kasutab constructor injection'it ning `GET /excuse` tagastab `new Excuse(service.generateExcuse())`. `Excuse` on praegu `record Excuse(String message)` ning `ExcuseService` valib kolmest Stringist juhusliku väärtuse. Episood 2 jätkab selle koodi pealt; ID lisamisel tuleb kohandada ka olemasolevat endpoint'i. See on lähtekoodi kontroll, mitte rakenduse uus käivitustest.
