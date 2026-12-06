# Sequenza 6 – Avvio dell'applicazione e caricamento dell'archivio

![Diagramma di sequenza 6 – Avvio dell'applicazione](sequenza-6-avvio.png)

Sorgente: [`sequenza-6-avvio.puml`](sequenza-6-avvio.puml)

## Elementi rappresentati

| Elemento | Tipo | Descrizione |
|---|---|---|
| Impiegato | Attore | Risponde alla domanda se proseguire con un archivio vuoto e vede la schermata iniziale |
| `app : App` | Oggetto | Riceve `start(stage)` da JavaFX e compone l'applicazione |
| `archivio : ArchivioCsv` | Oggetto creato | Archivio su file nella cartella `PrenotazioneAule` della home dell'utente |
| `s : Segreteria` | Oggetto creato | Facciata della logica; crea i tre registri e li riempie con i dati caricati |
| `n : Navigatore` | Oggetto creato | Riceve la segreteria come tre interfacce e mostra la schermata iniziale |
| loop, opt, break | Frammenti combinati | Lettura delle righe dei file; domanda all'impiegato se il caricamento fallisce; chiusura se l'impiegato non prosegue |

`CodificaCsv`, le entità lette dai file, `DatiArchivio`, i tre registri e `Dialoghi` non compaiono come linee di vita: i loro passaggi sono riassunti nei messaggi e descritti nel commento.

## Commento

Il diagramma mostra l'avvio (FI4.2–FI4.4) e il ruolo di `App` come unico punto di composizione. `App` crea l'`ArchivioCsv` sulla cartella `CARTELLA_ARCHIVIO` e la `Segreteria`, a cui passa l'archivio e l'orologio di sistema (`Clock.systemDefaultZone()`); la segreteria crea al suo interno i tre registri vuoti.

`carica()` della segreteria chiede i dati all'archivio. Prima di leggere, `ArchivioCsv` chiama `completaSalvataggioInterrotto()`: se trova il marcatore `salvataggio.pronto` completa gli spostamenti di un salvataggio interrotto, poi cancella i temporanei orfani e il marcatore (NF4, sequenza 7). Se nessuno dei tre file esiste l'archivio restituisce dati vuoti e l'applicazione parte vuota: i file saranno creati al primo salvataggio (FI4.3). Altrimenti l'archivio legge le righe, le scompone con `CodificaCsv.scomponiRiga` e ricostruisce aule e docenti, poi le prenotazioni, collegate all'aula e al docente tramite codice ed e-mail; alle prenotazioni con i campi storici compilati passa una copia del docente con `ripristinaDatiDocenteStorici` (A7). Tutte le entità passano dai costruttori, quindi le loro invarianti sono verificate. La segreteria riempie per primo il registro delle prenotazioni: `ripristina` controlla che non ci siano prenotazioni sovrapposte, ordinandole per aula e fascia e per docente e fascia (O(n log n), compatibile con NF2). Se ce ne sono lancia `SovrapposizioneException`, che la segreteria trasforma in `ArchivioException` ("L'archivio contiene prenotazioni sovrapposte"); nessun registro viene riempito. Altrimenti la segreteria riempie anche i registri di aule e docenti.

Se un file manca mentre gli altri esistono, un'intestazione è sbagliata, una riga non si legge, c'è un duplicato, un riferimento inesistente o un dato non valido (elenco completo in design.md, §6.5), l'archivio lancia `ArchivioException` con il nome del file e il numero di riga, senza modificare i file. La segreteria resta vuota ma utilizzabile e l'eccezione arriva ad `App`, che con `Dialoghi.chiediConferma` mostra il problema e chiede se continuare con un archivio vuoto, avvisando che i file attuali verranno sovrascritti alla prima modifica (FI4.4). Se l'impiegato prosegue (o se il caricamento è riuscito) `App` crea il `Navigatore`, passandogli la segreteria come `GestioneAule`, `GestioneDocenti` e `GestionePrenotazioni`, imposta la richiesta di chiusura della finestra e mostra la schermata iniziale; se rifiuta (frammento `break`), l'applicazione si chiude senza creare il navigatore e i file restano intatti.
