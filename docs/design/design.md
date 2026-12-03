# Documento di Design – Prenotazione Aule

Gruppo 4

## 1. Introduzione

### 1.1 Scopo del documento

Il documento descrive la progettazione dell'applicazione Prenotazione Aule: la suddivisione in package, le classi con le loro responsabilità, le interazioni che realizzano i casi d'uso principali, l'interfaccia grafica, il formato dei file dell'archivio e le scelte progettuali, con le alternative valutate. Chiude il documento la matrice che collega ogni requisito alle classi e ai metodi che lo realizzano.

### 1.2 Riferimenti

Il documento parte dalla specifica dei requisiti ([`docs/requisiti/requisiti.md`](../requisiti/requisiti.md)) e ne usa gli stessi codici: business flow (BF), requisiti funzionali (FI), esigenze di dati (ED), interfacce utente (IU), requisiti non funzionali (NF), assunzioni (A1–A16) e casi d'uso (UC1–UC18). IU11–IU13 sono stati aggiunti nella versione 2 dei requisiti: riguardano il dettaglio di aule e docenti (stato attuale dell'aula, giornata dell'aula, prenotazioni da svolgere del docente).

### 1.3 Sorgenti dei diagrammi

I diagrammi sono scritti in PlantUML (i wireframe con Salt; i dati mostrati sono di esempio) e si trovano nella cartella `diagrammi` del repository, divisi per tipo:

| Cartella | Contenuto |
|---|---|
| `diagrammi/classi/` | Diagramma dei package e diagrammi delle classi (sezioni 2 e 3) |
| `diagrammi/sequenza/` | Diagrammi di sequenza (sezione 4) |
| `diagrammi/interfaccia/` | Wireframe delle schermate (sezione 5) |

Per ogni diagramma ci sono tre file con lo stesso nome: `nome.puml` (sorgente), `nome.png` (immagine generata) e `nome.md` (elementi rappresentati e commento). Le immagini si rigenerano con `java -jar plantuml.jar -tpng nome.puml`.

## 2. Architettura

La sezione descrive l'applicazione al livello dei package. Per spiegare le dipendenze tra gli strati cita alcune classi, descritte nella sezione 3:

| Classe | Package | Ruolo | Dettagli |
|---|---|---|---|
| `App` | radice | Avvia l'applicazione e collega gli oggetti concreti | 3.4 |
| `GestioneAule`, `GestioneDocenti`, `GestionePrenotazioni` | `servizi` | Interfacce con le operazioni offerte all'interfaccia grafica, una per area | 3.2 |
| `Segreteria` | `servizi` | Implementa le tre interfacce `Gestione…` e contiene la logica applicativa | 3.2 |
| `Archivio`, `DatiArchivio`, `ArchivioException` | `servizi` | Astrazione dell'archivio permanente, dati scambiati con esso, errore di lettura o scrittura | 3.2 |
| `ArchivioCsv` | `persistenza` | Implementazione di `Archivio` su file CSV | 3.3 |
| `Navigatore` | `interfaccia` | Passaggio tra le schermate; consegna ai controller le interfacce `Gestione…` | 3.4 |
| `…Controller`, `Dialoghi`, `FormatoCampi` | `interfaccia` | Controller delle schermate, finestre di avviso e di conferma, conversione dei campi di testo | 3.4 |

### 2.1 Strati

Il sistema è diviso in quattro package sotto il package radice `it.unisa.diem.softeng.gruppo4`, più la classe `App` nella radice. Ogni package corrisponde a uno strato con una preoccupazione precisa.

| Package | Responsabilità | Dipende da |
|---|---|---|
| `modello` | Entità del dominio (aula, docente, prenotazione, fascia oraria, tipo di attività) e regole di validità dei loro dati | nessun altro package |
| `servizi` | Logica applicativa: elenchi in memoria, regole che coinvolgono più entità o il tempo (sovrapposizioni, cancellazioni vincolate, dati storici dei docenti), salvataggio automatico; definisce l'astrazione `Archivio` | `modello` |
| `persistenza` | Implementazione dell'archivio su file CSV | `servizi` (solo `Archivio`, `DatiArchivio`, `ArchivioException`), `modello` |
| `interfaccia` | Interfaccia grafica JavaFX: navigazione, controller delle schermate, finestre di dialogo, conversione dei campi di testo | `servizi` (solo `GestioneAule`, `GestioneDocenti`, `GestionePrenotazioni` e le eccezioni), `modello` |
| radice (`App`) | Punto di avvio e di composizione: crea gli oggetti concreti e li collega; alla chiusura salva le modifiche rimaste in memoria | `interfaccia`, `servizi`, `persistenza` |

**Strati e pattern MVC.** Il package `modello` contiene il modello del dominio e non coincide con il *Model* del pattern Model-View-Controller. Nello schema MVC dell'interfaccia grafica il Model è l'insieme di `modello` e `servizi`: i controller modificano i dati solo attraverso le interfacce `Gestione…`, mentre delle entità leggono i dati e creano solo i valori da passare ai servizi (per esempio la fascia oraria di una ricerca). La View sono i file FXML delle schermate e la classe `Dialoghi`. I Controller sono le classi `…Controller`, aiutate dal `Navigatore` per il passaggio tra le schermate e da `FormatoCampi` per la conversione dei campi. La `persistenza` resta fuori dallo schema: i controller non la vedono e la `Segreteria` la usa solo attraverso `Archivio`.

### 2.2 Diagramma dei package

![Diagramma dei package](../../diagrammi/classi/diagramma-0-package.png)

*Diagramma 0 · package e dipendenze*

### 2.3 Regole di dipendenza

1. Le dipendenze tra package non formano cicli: `modello` è la base, `servizi` dipende solo da `modello`, `persistenza` e `interfaccia` dipendono da `servizi` e `modello` ma non tra loro.
2. `modello` non conosce né i file né JavaFX: le regole dei dati (capienza positiva, formato dell'e-mail, fine successiva all'inizio, sovrapposizione di fasce) si possono verificare e testare senza interfaccia e senza archivio.
3. `interfaccia` non conosce `persistenza`: nessun controller sa che l'archivio è in CSV. Nessuna classe del package conosce la classe concreta `Segreteria`: il `Navigatore` riceve da `App` le tre interfacce `Gestione…` e le passa ai controller.
4. `App` è l'unico punto che conosce le classi concrete: crea `ArchivioCsv`, `Segreteria` e `Navigatore` e li collega. Non usa classi del `modello`.

### 2.4 Inversione della dipendenza

La dipendenza naturale andrebbe dalla logica verso il file: la `Segreteria` deve salvare i dati dopo ogni modifica (FI4.1). Per evitare che la logica dipenda dal formato del file, l'interfaccia `Archivio` è definita nel package `servizi`, cioè dal lato di chi la usa, e la classe `ArchivioCsv` del package `persistenza` la implementa. La freccia di dipendenza va quindi da `persistenza` verso `servizi`, e non viceversa.

Le conseguenze sono tre:

- la `Segreteria` lavora con `carica()` e `salva(DatiArchivio)` senza sapere come e dove i dati vengono scritti; un formato diverso richiederebbe una nuova classe che implementa `Archivio`, senza modificare la logica (NF11 resta soddisfatto da qualunque implementazione su file locale);
- la `Segreteria` si potrà testare con un archivio finto in memoria, che registri i `DatiArchivio` ricevuti e simuli un errore di scrittura (NF10, FI4.5);
- l'oggetto concreto si sceglie in un solo punto, `App`.

Lo stesso principio vale per il tempo. Le regole su prenotazioni future, passate e concluse (A7, A8, A9, A10) dipendono dall'istante corrente; la `Segreteria` non chiama `LocalDateTime.now()` ma riceve un `java.time.Clock` nel costruttore. In esercizio `App` passa `Clock.systemDefaultZone()`; nei test si potrà passare un orologio fisso (`Clock.fixed`), così i casi limite diventano riproducibili: per esempio una prenotazione che inizia esattamente adesso non è futura (A9) e un nuovo inserimento con quell'inizio è rifiutato (A10), perché si accettano solo inizi successivi all'istante dell'orologio.

### 2.5 Avvio

All'avvio `App`:

1. crea `ArchivioCsv` sulla cartella `CARTELLA_ARCHIVIO` (`PrenotazioneAule`) nella home dell'utente;
2. crea `Segreteria` con l'archivio e l'orologio di sistema;
3. chiama `Segreteria.carica()` (FI4.2); se l'archivio non esiste la segreteria parte vuota (FI4.3); se è danneggiato chiede con `Dialoghi.chiediConferma` se proseguire con un archivio vuoto, avvisando che i file attuali verranno sovrascritti alla prima modifica, oppure chiudere l'applicazione (FI4.4);
4. se si prosegue, crea il `Navigatore` sulla finestra principale passandogli la segreteria come `GestioneAule`, `GestioneDocenti` e `GestionePrenotazioni`, imposta la richiesta di chiusura della finestra e mostra la schermata iniziale.

Alla chiusura della finestra, se un salvataggio precedente è fallito (`Segreteria.haModificheNonSalvate()`), `App` prova di nuovo con `Segreteria.salva()`; se anche questo fallisce chiede con `Dialoghi.chiediConferma` se chiudere comunque, perdendo le ultime modifiche, e in caso contrario annulla la chiusura.

Il dettaglio è nel diagramma di sequenza 6 (sezione 4.6).
