# BiblioTech

API REST per la gestione di una biblioteca con più sedi: catalogo di libri, film e riviste,
prestiti con rinnovi e sanzioni, prenotazioni con coda d'attesa, recensioni e statistiche.

Progetto d'esame del corso Back End — EPICODE.

---

## Stack

| | |
|---|---|
| Linguaggio | Java 21 |
| Framework | Spring Boot 4.2.0 (Web MVC, Data JPA, Security, Validation) |
| Database | PostgreSQL 18 |
| ORM | Hibernate 7 |
| Autenticazione | JWT (JJWT 0.12.6) con password cifrate in BCrypt |
| Immagini | Cloudinary |
| API esterne | Google Books, Open Library |
| Build | Maven (wrapper incluso) |

---

## Avvio

### 1. Database


Le tabelle le crea Hibernate al primo avvio (`spring.jpa.hibernate.ddl-auto=update`).

### 2. Variabili d'ambiente

Nessuna credenziale sta nel codice: `application.properties` contiene solo segnaposto `${VARIABILE}`,
e i valori veri vivono in `env.properties`, che è escluso dal controllo di versione.


Poi apri `env.properties` e compila i campi vuoti:

| Variabile | Obbligatoria | Descrizione |
|---|---|---|
| `DB_HOST` | sì | host di PostgreSQL (`localhost`) |
| `DB_PORT` | sì | porta di PostgreSQL (`5432`) |
| `DB_NAME` | sì | nome del database (`bibliotech`) |
| `DB_USERNAME` | sì | utente PostgreSQL |
| `DB_PASSWORD` | sì | password PostgreSQL |
| `JWT_SECRET` | sì | chiave di firma dei token, almeno 32 caratteri (HMAC-SHA lo richiede) |
| `JWT_EXPIRATION_MS` | no | durata del token, default 24 ore |
| `CORS_ALLOWED_ORIGINS` | no | origini del frontend ammesse, separate da virgola |
| `SERVER_PORT` | no | porta del server, default 3001 |
| `CLOUDINARY_NAME` | no | da console.cloudinary.com → Settings → API Keys |
| `CLOUDINARY_KEY` | no | come sopra |
| `CLOUDINARY_SECRET` | no | come sopra |
| `GOOGLE_BOOKS_URL` | no | ha già un default |
| `OPENLIBRARY_URL` | no | ha già un default |
| `SEED_ENABLED` | no | `false` per non popolare il database all'avvio |

> **Cloudinary è facoltativo.** Lasciando quelle tre variabili vuote l'applicazione parte
> e funziona normalmente: rispondono 502 soltanto i tre endpoint di upload
> (avatar, copertina, foto autore). Tutto il resto è indipendente.

### 3. Esecuzione

```bash
./mvnw spring-boot:run
```

> Se compare `permission denied`, dai prima il permesso di esecuzione al wrapper: `chmod +x mvnw`

L'applicazione risponde su `http://localhost:3001`.

Al primo avvio il `DataSeeder` popola il database con dati di esempio: 7 utenti, 2 sedi, 5 categorie,
6 autori, 11 media, 12 prestiti, 3 prenotazioni, 3 sanzioni e 6 recensioni, costruiti in modo che le
statistiche abbiano qualcosa di sensato da mostrare. Ai riavvii successivi il seed si accorge che il
database è già popolato e non fa nulla.

**Utenti di prova** (password: `Password1`)

| Email | Ruolo |
|---|---|
| `admin@bibliotech.it` | ADMIN |
| `laura@bibliotech.it` | LIBRARIAN |
| `marco@bibliotech.it` | LIBRARIAN |
| `mario@example.it` | MEMBER |
| `lucia@example.it` | MEMBER |
| `paolo@example.it` | MEMBER |
| `sara@example.it` | MEMBER |

---

## Postman

Nella cartella `postman/` c'è la collection da importare:


`BiblioTech.postman_collection.json` — 97 richieste, una per ogni endpoint, divise in cartelle per risorsa, più una cartella di errori attesi (401, 403, 404, 400, 415).

## Autenticazione e ruoli

Tutti gli endpoint richiedono un token, tranne `/auth/register` e `/auth/login`. Il token si ottiene
dal login e va inviato nell'header:

```
Authorization: Bearer <token>
```

Il controllo avviene su due livelli:

- **`JwtFilter`** (`OncePerRequestFilter`) verifica la firma e la scadenza del token a ogni richiesta
  e mette l'utente nel `SecurityContext`. Le rotte elencate in `ROTTE_PUBBLICHE` saltano il filtro.
- **`@PreAuthorize`** sui metodi dei controller decide chi può fare cosa, in base al ruolo.
  Dove non basta il ruolo (un utente deve poter leggere i *propri* prestiti ma non quelli altrui)
  interviene `OwnershipChecker`.

| Ruolo | Cosa può fare |
|---|---|
| `MEMBER` | consultare il catalogo, prenotare, recensire, vedere i propri prestiti, prenotazioni e sanzioni |
| `LIBRARIAN` | tutto quanto sopra, più gestire catalogo, autori, sedi, prestiti, restituzioni, incassi e statistiche |
| `ADMIN` | tutto quanto sopra, più cambiare ruolo agli utenti, disattivarli e condonare sanzioni |

Le password non vengono mai restituite nelle risposte e sono salvate cifrate con BCrypt.

---

## Endpoint

### Autenticazione
| Metodo | Rotta | Accesso |
|---|---|---|
| POST | `/auth/register` | pubblico |
| POST | `/auth/login` | pubblico |

### Utenti
| Metodo | Rotta | Accesso |
|---|---|---|
| GET | `/users/me` | autenticato |
| PUT | `/users/me` | autenticato |
| PATCH | `/users/me/password` | autenticato |
| PATCH | `/users/me/avatar` | autenticato |
| GET | `/users` | staff |
| GET | `/users/{userId}` | staff |
| PATCH | `/users/{userId}/role` | admin |
| PATCH | `/users/{userId}/active` | admin |

### Categorie, sedi, autori
| Metodo | Rotta | Accesso |
|---|---|---|
| GET | `/categories`, `/categories/{id}` | autenticato |
| POST, PUT, DELETE | `/categories`, `/categories/{id}` | staff |
| GET | `/branches`, `/branches/{id}`, `/branches/by-city/{city}` | autenticato |
| POST, PUT, DELETE | `/branches`, `/branches/{id}` | staff |
| GET | `/authors`, `/authors/{id}` | autenticato |
| POST, PUT, DELETE | `/authors`, `/authors/{id}` | staff |
| PATCH | `/authors/{id}/photo` | staff |

### Catalogo
| Metodo | Rotta | Accesso |
|---|---|---|
| GET | `/media` — ricerca con filtri combinabili | autenticato |
| GET | `/media/{mediaId}` | autenticato |
| POST, PUT | `/media/books`, `/media/books/{id}` | staff |
| POST, PUT | `/media/movies`, `/media/movies/{id}` | staff |
| POST, PUT | `/media/magazines`, `/media/magazines/{id}` | staff |
| DELETE | `/media/{mediaId}` | staff |
| PATCH | `/media/{mediaId}/cover` | staff |
| GET | `/media/books/lookup?isbn=` — cerca su API esterna | staff |
| POST | `/media/books/from-isbn?isbn=` — crea da API esterna | staff |
| GET | `/media/{mediaId}/contributions` | autenticato |
| POST, DELETE | `/media/{mediaId}/contributions` | staff |

I filtri di `GET /media` sono tutti opzionali e si combinano fra loro:
`title`, `categoryId`, `branchId`, `onlyAvailable`, `type` (`BOOK`, `MOVIE`, `MAGAZINE`),
più `page`, `size` e `sortBy`.

### Prestiti, prenotazioni, recensioni, sanzioni
| Metodo | Rotta | Accesso |
|---|---|---|
| GET | `/loans` | staff |
| GET | `/loans/me` | autenticato |
| GET | `/loans/{loanId}` | proprietario o staff |
| POST | `/loans` | staff |
| PATCH | `/loans/{id}/return`, `/loans/{id}/lost` | staff |
| PATCH | `/loans/{id}/renew` | proprietario o staff |
| GET | `/reservations` | staff |
| GET | `/reservations/me` | autenticato |
| GET | `/reservations/{id}` | proprietario o staff |
| POST | `/reservations` | autenticato |
| PATCH | `/reservations/{id}/cancel` | proprietario o staff |
| PATCH | `/reservations/{id}/fulfill` | staff |
| GET | `/reviews`, `/reviews/{id}`, `/reviews/average/{mediaId}` | autenticato |
| GET | `/reviews/me` | autenticato |
| POST | `/reviews` | autenticato |
| PUT, DELETE | `/reviews/{id}` | proprietario o staff |
| GET | `/fines` | staff |
| GET | `/fines/me`, `/fines/me/total-unpaid` | autenticato |
| GET | `/fines/{id}`, `/fines/total-unpaid/{userId}` | staff |
| PATCH | `/fines/{id}/pay` | staff |
| PATCH | `/fines/{id}/waive` | admin |

### Statistiche (solo staff)
| Rotta | Cosa restituisce |
|---|---|
| `/stats/catalogue` | titoli totali, suddivisi per tipo, e copie in magazzino |
| `/stats/loans-by-status` | quanti prestiti per ogni stato |
| `/stats/most-borrowed` | i titoli più prestati |
| `/stats/top-borrowers` | i lettori più attivi |
| `/stats/rating-by-category` | voto medio per categoria |
| `/stats/overdue-loans` | prestiti scaduti da sollecitare |
| `/stats/monthly-fines` | sanzioni mese per mese |

---

## Regole di dominio

Le regole non stanno nei controller ma nei service, che lanciano `BadRequestException` quando
qualcosa non torna.

**Prestiti**
- durata 30 giorni, al massimo 5 prestiti attivi per utente
- si presta solo se c'è una copia disponibile e l'utente è attivo
- niente due prestiti aperti dello stesso titolo allo stesso utente
- si rinnova solo un prestito attivo, non scaduto, al massimo 2 volte; ogni rinnovo aggiunge 15 giorni
- la restituzione in ritardo genera una sanzione di 0,50 € al giorno
- un titolo dichiarato smarrito esce dal catalogo (le copie totali calano di uno) e fa scattare
  una sanzione forfettaria di 20 € a titolo di rimborso

**Prenotazioni**
- si prenota solo un titolo con zero copie disponibili: se è a scaffale lo si prende e basta
- la coda è ordinata per `queuePosition`; quando una copia rientra, la prima prenotazione passa
  a `READY` e l'utente ha 3 giorni per presentarsi
- annullando una prenotazione la coda viene rinumerata
- il ritiro (`fulfill`) trasforma la prenotazione in un prestito

**Recensioni**
- voto da 1 a 5, una sola recensione per utente e per titolo

---

## Struttura del progetto

```
src/main/java/com/christianmagnani/bibliotech/
├── entities/        14 entità JPA
├── enums/            8 enumerazioni
├── repositories/    11 repository Spring Data
├── payloads/        46 DTO (record Java)
├── exceptions/       eccezioni di dominio + @RestControllerAdvice
├── services/        13 service con la logica di dominio
├── controllers/     12 controller REST
├── security/         SecurityConfig, JwtTools, JwtFilter
├── config/           BeansConfig, CorsConfig, DataSeeder
└── integrations/     Google Books, Open Library, Cloudinary
```

### Scelte di modellazione

**Ereditarietà JOINED su `Media`.** `Book`, `Movie` e `Magazine` sono sottotipi di una classe astratta
`Media`: i campi comuni (titolo, anno, copie, categoria, sede) stanno nella tabella `media`, quelli
specifici in tabelle separate collegate dalla chiave primaria. Così l'ISBN appartiene solo ai libri e
il formato solo ai film, senza colonne nulle sparse per la tabella, e i prestiti possono puntare a
`Media` senza sapere di che tipo si tratti.

**Niente `@ManyToMany` fra media e autori.** Il collegamento è un'entità a sé, `MediaContribution`,
perché quel legame ha dati suoi: il ruolo (autore, coautore, regista, sceneggiatore, traduttore, illustratore, curatore) e
l'ordine di visualizzazione. Una `@ManyToMany` non potrebbe tenerli.

**`Address` come `@Embeddable`.** Via, città, CAP e provincia sono un valore, non un'entità:
non hanno un'identità propria e non si condividono fra sedi. Finiscono come colonne della tabella
`branches`, e restano comunque interrogabili (`findByAddress_CityIgnoreCase`).

**Tutte le relazioni sono `LAZY`**, con `spring.jpa.open-in-view=false`. Dove servono i dati collegati
le query usano `JOIN FETCH`, così una lista di media si risolve in una query sola invece che in una
per ogni riga (problema N+1).

**I DTO sono `record`.** Sono immutabili e nascono con costruttore, getter, `equals` e `toString`.
I payload di ingresso non contengono mai campi che decide il server: in `NewUserDTO` non c'è il ruolo,
altrimenti chiunque potrebbe registrarsi come amministratore.

### Gestione degli errori

Un unico `@RestControllerAdvice` traduce le eccezioni in risposte JSON con messaggio, stato e
timestamp, senza mai esporre uno stack trace.

| Situazione | Risposta |
|---|---|
| risorsa inesistente | 404 |
| regola di dominio violata, payload non valido, JSON malformato, parametro non convertibile | 400 |
| token mancante, scaduto o manomesso | 401 |
| ruolo insufficiente o risorsa di un altro utente | 403 |
| upload con `Content-Type` sbagliato | 415 |
| file più grande di 5 MB | 413 |
| API esterna non raggiungibile | 502 |
| tutto il resto | 500, con lo stack trace nei log e non nella risposta |

Sugli errori di validazione la risposta contiene la mappa `errors` con i messaggi campo per campo.

Le eccezioni sollevate dentro `JwtFilter` non passerebbero dal `@RestControllerAdvice`, perché i filtri
girano prima dei controller: per questo il filtro riceve l'`HandlerExceptionResolver` di Spring MVC e
gli affida l'eccezione, ottenendo risposte coerenti con tutte le altre.

---

## Integrazioni esterne

**Cloudinary** — gli upload di immagini (avatar, copertine, foto degli autori) non finiscono sul disco
del server ma su Cloudinary, che restituisce un URL salvato nel database. Limite di 5 MB per file.

**Google Books e Open Library** — `GET /media/books/lookup?isbn=` recupera titolo, autori, pagine,
editore e copertina a partire da un ISBN, e `POST /media/books/from-isbn` crea direttamente il libro
in catalogo. `BookLookupService` interroga prima Google Books; se non risponde o ha esaurito la quota,
ricade su Open Library. Se nessuna delle due risponde, la risposta è 502: è il comportamento corretto,
non un errore dell'applicazione.
