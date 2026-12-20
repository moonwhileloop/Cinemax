# CINEMAX

CINEMAX è un'applicazione Java per la gestione di un cinema monosala, sviluppata nell'ambito di un progetto universitario.

L'obiettivo è realizzare un sistema che permetta di gestire gli utenti e le principali attività di un cinema monosala, tra cui la programmazione delle proiezioni, la prenotazione dei posti e la vendita dei biglietti.

## Tecnologie utilizzate

- **Java 23** – linguaggio di programmazione.
- **Maven** – gestione delle dipendenze e configurazione del progetto.
- **Apache Commons CSV** – lettura e gestione dei file CSV.
- **CSV** – archiviazione e persistenza dei dati.
- **SHA-256** – hashing delle password.
- **IntelliJ IDEA** – ambiente di sviluppo.
- **Git e GitHub** – versionamento del codice.

## Funzionalità implementate

### Gestione degli utenti

- Registrazione dei clienti.
- Controllo dei campi obbligatori.
- Validazione della data di nascita.
- Verifica dei requisiti di sicurezza delle password.
- Controllo di unicità di username e indirizzo email.
- Autenticazione tramite email e password.
- Gestione degli accessi in base al ruolo.
- Salvataggio e caricamento degli utenti tramite file CSV.
- Memorizzazione delle password sotto forma di hash SHA-256.

### Gestione delle proiezioni

- Caricamento delle proiezioni da file CSV.
- Ricerca delle proiezioni tramite titolo del film e data/ora di inizio.
- Ricerca dei film associati alle proiezioni.
- Inserimento di nuove proiezioni.
- Modifica della data, dell'ora e del costo del biglietto.
- Eliminazione delle proiezioni.
- Controllo delle sovrapposizioni temporali tra proiezioni, considerando la durata dei film.
- Aggiornamento e persistenza delle modifiche nel file CSV.

## Gestione dei ruoli

Il sistema prevede diverse tipologie di utenti:

- **CLIENTE:** utente che usufruisce dei servizi del cinema.
- **PROIEZIONISTA:** personale addetto alla gestione delle proiezioni.
- **BIGLIETTAIO:** personale addetto alla vendita dei biglietti.
- **ADMIN:** utente con privilegi amministrativi destinato alla gestione degli account del personale.

## Architettura del progetto

Il progetto è organizzato in package, con l'obiettivo di separare le responsabilità delle diverse componenti.

- `model`: definizione delle entità e dei ruoli.
- `repository`: accesso ai dati e gestione della persistenza su CSV.
- `service`: logica applicativa e validazione delle operazioni.
- `Util`: funzioni di utilità, tra cui l'hashing delle password.
- `test`: classi dedicate alla verifica delle funzionalità.

La classe `Main` rappresenta il punto di ingresso dell'applicazione e gestisce l'interazione con l'utente tramite console.

### Flusso applicativo

L'applicazione segue un'architettura a livelli, in cui le responsabilità sono distribuite tra le diverse componenti.

**Gestione degli utenti:**

`Main → GestioneUtenti → RepoUtenti`

- **Main:** gestisce l'interazione con l'utente tramite console.
- **GestioneUtenti:** gestisce la logica applicativa e i controlli.
- **RepoUtenti:** si occupa del caricamento, della ricerca e del salvataggio degli utenti.

**Gestione delle proiezioni:**

`GestioneProiezioni → RepoProiezioni`

- **GestioneProiezioni:** gestirà le operazioni richieste dal proiezionista e la relativa logica applicativa.
- **RepoProiezioni:** si occupa del caricamento, della ricerca, dell'inserimento, della modifica e dell'eliminazione delle proiezioni, oltre alla persistenza dei dati su CSV.

## Avvio del progetto

1. Clonare il repository:

```bash
git clone https://github.com/moonwhileloop/Cinemax.git
```

2. Aprire il progetto con IntelliJ IDEA.
3. Verificare che sia configurato JDK 23.
4. Verificare che Maven abbia scaricato le dipendenze necessarie.
5. Controllare la presenza dei file CSV nella cartella `data`.
6. Avviare la classe `Main`.

## Test

Il progetto include classi di test dedicate alla verifica delle funzionalità implementate.

### Repository utenti

- Ricerca degli utenti.
- Verifica delle password.
- Autenticazione con credenziali corrette.
- Gestione di password errate.
- Gestione di indirizzi email inesistenti.

### Repository proiezioni

- Caricamento delle proiezioni.
- Ricerca di una proiezione.
- Inserimento di nuove proiezioni.
- Rifiuto di proiezioni sovrapposte.
- Validazione del costo del biglietto.
- Verifica della persistenza dei dati.
- Modifica delle proiezioni.
- Eliminazione delle proiezioni e verifica della persistenza dell'eliminazione.

## Sviluppi futuri

Tra le funzionalità previste per le successive fasi di sviluppo:

- Completamento della gestione degli account del personale da parte dell'amministratore.
- Implementazione della logica applicativa per la gestione delle proiezioni.
- Gestione delle prenotazioni e della disponibilità dei posti in sala.
- Vendita e gestione dei biglietti.
- Controllo delle prenotazioni associate alle proiezioni prima della loro modifica o eliminazione.
- Ampliamento dei test delle funzionalità applicative.
- Introduzione di un database relazionale SQL e gestione della concorrenza.

---

**Progetto universitario del corso di laurea in Informatica.**

*Lo sviluppo di CINEMAX è in corso.*
