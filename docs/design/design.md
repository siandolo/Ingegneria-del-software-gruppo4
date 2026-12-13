# Documento di Design – Prenotazione Aule

Gruppo 4 · Versione 2

Modifiche rispetto alla versione 1, emerse durante l'implementazione: aggiunti il metodo `mostraSalvataggioNonRiuscito` a `Dialoghi` e i metodi `leggiData`, `formattaOrario` e `formattaDocente` a `FormatoCampi` (sezione 3.4, diagramma 4); i controlli sui testi comuni alle entità sono raccolti in una classe di supporto del package `modello` (sezione 7.3); le date si scelgono solo dal calendario (sezione 5, IU7); il foglio di stile delle schermate è indicato nella sezione 8.1; corretta la descrizione della coesione di `ArchivioCsv` (sezione 7.1).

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

## 3. Diagrammi delle classi

### 3.1 Modello

![Diagramma delle classi 1 – Modello](../../diagrammi/classi/diagramma-1-modello.png)

*Diagramma delle classi 1 · package `modello`*

| Classe | Tipo | Responsabilità |
|---|---|---|
| `TipoAttivita` | enumerazione | Elenca i tipi di attività ammessi, `LEZIONE`, `ESAME`, `SEMINARIO`, `ALTRO` (ED5, A11), ciascuno con l'etichetta mostrata nell'interfaccia (`getEtichetta()`, `toString()`) |
| `DatiNonValidiException` | eccezione non controllata | Segnala che un dato viola un vincolo; porta il nome del campo come appare nell'interfaccia (`getCampo()`) e il vincolo da rispettare (`getMessage()`), cioè le due informazioni richieste da IU3 |
| `Aula` | entità | Rappresenta un'aula (ED1) e garantisce le proprie invarianti: codice, nome, edificio non vuoti, capienza maggiore di zero (A12), codice immutabile (A7). Offre i confronti usati dalle ricerche: `haCodice` (che ignora anche gli spazi iniziali e finali) e `nomeContiene`, senza distinguere maiuscole e minuscole (A3) |
| `Docente` | entità | Rappresenta un docente (ED2) e garantisce nome e cognome non vuoti ed e-mail valida secondo A13 (`isEmailValida`). Offre `copia()` per i dati storici (A7), i confronti `haEmail` e `cognomeContiene` (A3) e l'ordinamento `ORDINE_ALFABETICO` per cognome e nome (FI2.8) |
| `FasciaOraria` | valore immutabile | Rappresenta data, ora di inizio e ora di fine di una prenotazione (A4); garantisce che la fine segua l'inizio e incapsula le operazioni sul tempo: sovrapposizione con fine esclusa (`siSovrapponeA`), appartenenza di un istante (`contiene`), spostamento di N settimane per le serie (`spostaDiSettimane`), ordinamento cronologico (`compareTo`) |
| `Prenotazione` | entità | Collega un'aula, un docente responsabile, un tipo, una denominazione e una fascia (ED3) e, per le occorrenze di una serie, l'identificativo della serie e la data di termine (ED4). Risponde alle domande su sé stessa: se è futura o conclusa rispetto a un istante, se appartiene a una serie, se è in conflitto con un'altra prenotazione (`confliggeCon`). Conserva i dati storici del docente (`congelaDatiDocente`, `getDatiDocente`) |

**Commento delle scelte.**

*Validazione nelle entità.* Ogni costruttore e ogni metodo di modifica verifica tutti i dati prima di cambiare lo stato e, se un dato non è valido, lancia `DatiNonValidiException` senza modificare nulla. Le invarianti delle singole entità valgono quindi per qualunque oggetto esistente, comunque sia stato creato: dal modulo dell'interfaccia o dalla lettura del file CSV. Le regole di FI1.3, FI2.3 e FI3.4 sono scritte una sola volta, nelle entità. Per questo i servizi, negli inserimenti e nella modifica di un docente, creano prima l'entità (che valida i dati e toglie gli spazi) e solo dopo controllano l'unicità di codice o e-mail sul valore ripulito.

*Eccezione non controllata.* `DatiNonValidiException` estende `RuntimeException` perché un dato non valido è un errore del dato in ingresso, non una condizione dell'ambiente da cui il chiamante deve necessariamente riprendersi; renderla controllata avrebbe costretto a dichiararla anche nei metodi che costruiscono entità da dati già verificati. Tutti i metodi che possono lanciarla la documentano con `@throws`, e i controller la catturano esplicitamente per mostrarla.

*`FasciaOraria` come oggetto valore.* La regola della sovrapposizione con fine esclusa (A4) serve in due punti: nella ricerca delle aule disponibili (FI3.1) e nel controllo dei conflitti (FI3.7, FI3.8). Concentrandola in `siSovrapponeA` la regola ha un solo punto di definizione: andrà implementata e testata una volta sola. La classe è immutabile e ridefinisce `equals`/`hashCode` per valore, perché due fasce con gli stessi dati sono la stessa fascia; `spostaDiSettimane` restituisce un nuovo oggetto invece di modificare quello esistente.

*`Prenotazione` senza metodi di modifica.* Per A6 una prenotazione non si modifica: aula, docente, tipo, denominazione, fascia e dati della serie sono `final`. L'unico campo che cambia è `datiDocenteStorici`, che non modifica la prenotazione ma ne fissa la storia.

*Riferimenti invece di copie.* `Prenotazione` tiene un riferimento allo stesso oggetto `Aula` presente nell'elenco delle aule. Quando i dati dell'aula cambiano con `Aula.modifica`, tutte le prenotazioni mostrano subito i dati nuovi: FI1.12 è realizzato dalla struttura delle associazioni, senza codice di aggiornamento.

*Dati storici del docente (A7, FI2.11).* Per il docente la regola è diversa: le modifiche valgono solo per le prenotazioni future. `Prenotazione` ha due associazioni verso `Docente`: `docente` (molteplicità 1), il docente responsabile presente in elenco, usato per i filtri e per i controlli di sovrapposizione; `datiDocenteStorici` (molteplicità 0..1), una copia scollegata dall'elenco che appartiene solo a quella prenotazione, per questo disegnata come composizione con molteplicità 1 dal lato di `Prenotazione`. Prima di modificare un docente, la `Segreteria` chiama `congelaDatiDocente()` sulle sue prenotazioni non future, che salvano una copia dei dati attuali se non ne hanno già una. `getDatiDocente()` restituisce la copia se esiste, altrimenti i dati attuali. Il congelamento avviene solo quando serve, cioè alla prima modifica successiva all'inizio della prenotazione: in quel momento i dati attuali sono ancora quelli che il docente aveva quando la prenotazione si è svolta, quindi la copia è corretta senza conservare la storia di tutte le modifiche.

*Identità per riferimento.* `Aula` e `Docente` non ridefiniscono `equals` e `hashCode`. Per il docente l'e-mail è modificabile e non può fare da identità; per l'aula il codice è immutabile, ma l'unicità è una regola dell'elenco (`RegistroAule`), non della singola aula. Per questo `confliggeCon` confronta aula e docente per identità degli oggetti: due prenotazioni sono in conflitto se riguardano lo stesso oggetto `Aula` o lo stesso oggetto `Docente`.

*Rappresentazione testuale.* `toString()` di `Aula` ("codice – nome"), `Docente` ("Cognome Nome (email)") e `TipoAttivita` (l'etichetta) è il testo mostrato dalle `ComboBox` di JavaFX, che usano `toString()` in assenza di un convertitore: l'interfaccia non ha bisogno di classi di conversione per ciascuna entità.

*Molteplicità.* Una prenotazione è associata a esattamente un'aula, un docente responsabile, una fascia oraria e un tipo di attività, e compone al più un oggetto con i dati storici del docente. Le associazioni sono navigabili solo da `Prenotazione` verso le altre classi: aule e docenti non conoscono le proprie prenotazioni. Gli elenchi delle prenotazioni di un'aula o di un docente si ottengono dal `RegistroPrenotazioni`, così le entità non devono mantenere riferimenti reciproci coerenti.

### 3.2 Servizi

![Diagramma delle classi 2 – Servizi](../../diagrammi/classi/diagramma-2-servizi.png)

*Diagramma delle classi 2 · package `servizi`*

| Classe | Tipo | Responsabilità |
|---|---|---|
| `GestioneAule` | interfaccia | Operazioni sulle aule offerte all'interfaccia grafica: inserimento, modifica, cancellazione vincolata, elenco, ricerca per nome, per codice e per capienza minima (FI1.x) |
| `GestioneDocenti` | interfaccia | Operazioni sui docenti: inserimento, modifica con aggiornamento dei dati storici, cancellazione vincolata, elenco, ricerca per cognome e per e-mail (FI2.x) |
| `GestionePrenotazioni` | interfaccia | Ricerca delle aule disponibili, inserimento singolo e ricorrente, elenchi filtrati, letture per il dettaglio di aule e docenti (IU11–IU13), cancellazione singola e delle occorrenze future (FI3.x); letture che precedono le conferme (`getOccorrenzeFuture`, `getPrenotazioniFutureAula`, `getPrenotazioniFutureDocente`) |
| `Segreteria` | classe | Facciata della logica applicativa: implementa le tre interfacce, coordina i tre registri, applica le regole che coinvolgono più registri o l'orologio e salva l'archivio dopo ogni modifica (FI4.1); ricorda se un salvataggio è fallito (`haModificheNonSalvate`) e offre `salva()` ad `App` per la chiusura |
| `RegistroAule` | classe | Elenco in memoria delle aule: unicità del codice senza distinguere maiuscole e minuscole (FI1.2), ricerche `cercaPerNome`, `cercaPerCodice`, `cercaPerCapienzaMinima` (FI1.9–FI1.11), elenco ordinato per codice (FI1.8, A15) |
| `RegistroDocenti` | classe | Elenco in memoria dei docenti: unicità dell'e-mail anche in modifica (FI2.2, `verificaEmailDisponibile`), ricerche `cercaPerCognome` e `cercaPerEmail` (FI2.9, FI2.10), elenco in ordine alfabetico (FI2.8) |
| `RegistroPrenotazioni` | classe | Elenco in memoria delle prenotazioni: inserimento "tutto o niente" con controllo dei conflitti (FI3.7–FI3.9), disponibilità di un'aula in una fascia (FI3.1), elenchi ordinati per fascia, per aula, per docente e per serie (FI3.10–FI3.12) |
| `Archivio` | interfaccia | Astrazione dell'archivio permanente: `carica()` e `salva(DatiArchivio)` (FI4.x, NF11) |
| `DatiArchivio` | valore immutabile | Contenitore delle tre liste scambiate con l'`Archivio`; fa copie difensive in ingresso e restituisce liste non modificabili |
| `SovrapposizioneException` | eccezione controllata | Rifiuto per sovrapposizione; porta l'elenco ordinato delle prenotazioni esistenti in conflitto (IU4) |
| `OperazioneNonConsentitaException` | eccezione controllata | Rifiuto di una cancellazione; porta le prenotazioni future che la impediscono (A8, FI1.6, FI2.6) |
| `ArchivioException` | eccezione controllata | Errore di lettura o di scrittura dell'archivio, con messaggio leggibile e causa originale (FI4.4, FI4.5) |

**Commento delle scelte.**

*Una facciata con tre interfacce.* La `Segreteria` è l'unico punto d'ingresso della logica: i controller non vedono i registri. Implementa però tre interfacce distinte, una per area funzionale, e ogni controller riceve solo quelle che usa (sezione 7.3, segregazione delle interfacce). In questo modo i controller dipendono da contratti piccoli e stabili e i test dei controller, se servissero, potrebbero usare implementazioni finte di una sola interfaccia.

*Registri e facciata.* Le regole che riguardano un solo elenco stanno nel registro corrispondente: l'unicità del codice in `RegistroAule`, l'unicità dell'e-mail in `RegistroDocenti`, i conflitti tra prenotazioni in `RegistroPrenotazioni`. Le regole che coinvolgono più elenchi o il tempo stanno nella `Segreteria`: la cancellazione di un'aula o di un docente richiede di guardare le prenotazioni (A8); la modifica di un docente richiede di congelare i dati delle prenotazioni passate (A7); il rifiuto di un inizio passato (A10) e la scelta delle occorrenze future (A9) dipendono dall'orologio. I registri non conoscono l'orologio né l'archivio e si potranno testare isolatamente.

*Tutto o niente.* `RegistroPrenotazioni.aggiungi` riceve una lista: cerca i conflitti di tutte le nuove prenotazioni e, se ne trova anche uno, lancia `SovrapposizioneException` con tutti i conflitti senza modificare l'elenco. Una prenotazione singola è una lista di un elemento; una serie è la lista delle sue occorrenze. Lo stesso metodo realizza così FI3.7, FI3.8 e il rifiuto dell'intera serie di FI3.9.

*Eccezioni controllate per i rifiuti attesi.* Sovrapposizione, cancellazione non consentita ed errore dell'archivio sono esiti normali delle operazioni, che l'interfaccia deve gestire mostrando un messaggio. Le eccezioni sono controllate e dichiarate nelle firme delle interfacce: il compilatore impedisce che un controller dimentichi di gestirle. Ciascuna porta i dati necessari al messaggio (le prenotazioni in conflitto o quelle future), così il controller non deve ricalcolarli.

*Letture prima delle conferme.* IU5 chiede che ogni conferma dica cosa verrà cancellato, e UC3 e UC8 prevedono che la verifica delle prenotazioni future (passo 2) preceda la conferma (passo 3). Per questo `GestionePrenotazioni` offre letture che restituiscono le liste, non solo un conteggio. `getOccorrenzeFuture` restituisce le occorrenze future della serie ordinate per data: l'interfaccia ne ricava il numero e le date della prima e dell'ultima occorrenza per la conferma di UC18 e, se la lista è vuota, segnala che la serie non ha occorrenze future (UC18 1a). `getPrenotazioniFutureAula` e `getPrenotazioniFutureDocente` permettono di indicare quante e quali prenotazioni impediscono la cancellazione prima ancora di chiedere conferma. Il controller legge solo un elenco preparato dalla `Segreteria`, che decide con il suo orologio quali prenotazioni sono future (una prenotazione in corso non lo è, A9). La regola resta comunque nella `Segreteria`: `eliminaAula` ed `eliminaDocente` ripetono il controllo al momento della cancellazione e lanciano `OperazioneNonConsentitaException` se trovano prenotazioni future, così A8 vale qualunque sia il client (robustezza). Le letture e i ricontrolli usano lo stesso metodo privato, `soloFuture`.

*Salvataggio automatico.* Ogni metodo che modifica i dati termina chiamando `salva()`, che costruisce un `DatiArchivio` con il contenuto dei tre registri e lo passa all'`Archivio` (FI4.1, A16). Se il salvataggio fallisce la modifica resta in memoria, la `Segreteria` ricorda che ci sono modifiche non salvate e l'`ArchivioException` arriva al controller, che spiega all'impiegato che la modifica è attiva ma non ancora salvata e che si riproverà (FI4.5). Ogni salvataggio successivo riscrive l'intero archivio, quindi anche quella modifica. Alla chiusura della finestra `App` usa `haModificheNonSalvate()` e `salva()`, due metodi pubblici della sola `Segreteria`: non sono nelle interfacce per ruolo perché nessun controller li usa.

*Caricamento con `ripristina`.* I registri hanno un metodo `ripristina(List)` che sostituisce il contenuto. I dati caricati passano dai costruttori delle entità, quindi le invarianti di ogni aula, docente e prenotazione sono verificate, e `ArchivioCsv` segnala riferimenti mancanti e duplicati (FI4.4). Anche le sovrapposizioni sono controllate: `RegistroPrenotazioni.ripristina` ordina le prenotazioni per aula e fascia e poi per docente e fascia e confronta solo quelle vicine nell'ordine, con un costo O(n log n) compatibile con NF2. Se trova un conflitto lancia `SovrapposizioneException` senza modificare l'elenco; `Segreteria.carica`, che riempie per primo il registro delle prenotazioni, la trasforma in `ArchivioException` ("L'archivio contiene prenotazioni sovrapposte", FI4.4) e la segreteria resta vuota. Così l'invariante del registro (nessuna coppia di prenotazioni in conflitto) vale anche per un file modificato a mano.

*`DatiArchivio`.* Il contenitore evita che l'interfaccia `Archivio` abbia sei metodi (tre di lettura e tre di scrittura) e rende esplicito che i tre elenchi si salvano e si caricano insieme: le prenotazioni fanno riferimento ad aule e docenti e non hanno senso da sole.

### 3.3 Persistenza

![Diagramma delle classi 3 – Persistenza](../../diagrammi/classi/diagramma-3-persistenza.png)

*Diagramma delle classi 3 · package `persistenza`*

| Classe | Tipo | Responsabilità |
|---|---|---|
| `ArchivioCsv` | classe, realizza `Archivio` | Legge e scrive i tre file `aule.csv`, `docenti.csv`, `prenotazioni.csv` in una cartella; ricollega le prenotazioni ad aule e docenti tramite codice ed e-mail; segnala la prima riga non valida con nome del file e numero di riga, fermando il caricamento (FI4.4); salva passando da file temporanei e da un file marcatore, così dopo un'interruzione l'archivio torna sempre completo e coerente (NF3, NF4) |
| `CodificaCsv` | classe di utilità | Compone e scompone una riga CSV con separatore `;`, racchiudendo tra virgolette i campi che contengono separatore, virgolette o a capo e raddoppiando le virgolette interne |

**Commento delle scelte.**

*Separazione tra formato della riga e contenuto dei file.* `CodificaCsv` sa solo come trasformare una lista di stringhe in una riga e viceversa; `ArchivioCsv` sa quali colonne ha ogni file e come diventano entità. Il quoting dei campi, che è la parte più soggetta a errori (una denominazione come `Fisica II; prova scritta` contiene il separatore), è isolato in due metodi statici puri, testabili con semplici coppie ingresso/uscita.

*Collegamenti per chiave attuale.* Nel file una prenotazione indica l'aula con il codice e il docente con l'e-mail che hanno al momento del salvataggio. Dato che il file viene riscritto per intero dopo ogni modifica, anche dopo un cambio di e-mail (A7) il collegamento resta valido. Al caricamento `ArchivioCsv` legge prima aule e docenti, costruisce due mappe per chiave (codice ed e-mail in minuscolo) e poi le usa per ricollegare le prenotazioni allo stesso oggetto `Aula` o `Docente`: dopo il caricamento la condivisione dei riferimenti descritta in 3.1 è ricostruita.

*Errori.* Ogni errore di lettura (l'elenco completo è in 6.5) produce un'`ArchivioException` con nome del file e numero di riga. Il caricamento non corregge e non salta righe: un archivio letto a metà sarebbe poi salvato sopra quello originale, perdendo dati. Il file non viene toccato e la decisione su come proseguire è dell'impiegato (FI4.4).

*Salvataggio su tre file.* Il salvataggio passa da file temporanei e da un file marcatore, così dopo un'interruzione l'archivio torna sempre a uno stato completo e coerente (NF4); il procedimento è descritto in 6.6.

### 3.4 Interfaccia utente

![Diagramma delle classi 4 – Interfaccia utente](../../diagrammi/classi/diagramma-4-interfaccia.png)

*Diagramma delle classi 4 · package `interfaccia` e classe `App`*

| Classe | Tipo | Responsabilità |
|---|---|---|
| `App` | classe (radice) | Avvio dell'applicazione JavaFX e composizione degli oggetti: crea `ArchivioCsv`, `Segreteria`, `Navigatore`, gestisce l'archivio danneggiato all'avvio (FI4.4) e, alla chiusura, le modifiche non ancora salvate (FI4.5), per cui tiene la `Segreteria` in un campo |
| `Navigatore` | classe | Passaggio tra le schermate nella finestra principale (`mostraHome`, `mostraAule`, `mostraDocenti`, `mostraPrenotazioni`) e apertura della finestra modale di inserimento (`apriNuovaPrenotazione`); riceve le tre interfacce `Gestione…` e crea i controller passando a ciascuno solo quelle che gli servono |
| `HomeController` | controller | Schermata iniziale: tre pulsanti verso le tre sezioni (IU1) |
| `AuleController` | controller | Scheda Aule: ricerca con il menu "Cerca per" (UC5), tabella, dettaglio con stato e giornata dell'aula (IU11, IU12), modulo di inserimento e modifica, cancellazione preceduta dalla verifica delle prenotazioni future (UC3) |
| `DocentiController` | controller | Scheda Docenti: ricerca con il menu "Cerca per" (UC10), tabella, dettaglio con prenotazioni da svolgere (IU13), modulo di inserimento e modifica, cancellazione preceduta dalla verifica delle prenotazioni future (UC8) |
| `PrenotazioniController` | controller | Scheda Prenotazioni: ricerca delle aule disponibili, tabella filtrata per aula o docente, avvio dell'inserimento, cancellazione con un solo pulsante "Elimina" (`onElimina`): prenotazione singola, sola occorrenza selezionata o tutte le occorrenze future della serie (UC17, UC18) |
| `NuovaPrenotazioneController` | controller | Finestra modale di inserimento: raccolta dei dati, scelta tra prenotazione singola e ricorrente, visualizzazione dei conflitti |
| `Dialoghi` | classe di utilità | Tutte le finestre di avviso e di conferma: errore generico, dato non valido con campo e vincolo (IU3), conferma (IU5), elenco di prenotazioni per conflitti o cancellazioni rifiutate (IU4, A8), scelta tra più opzioni (`chiediScelta`, UC17), informazione su esiti positivi e avvisi che non sono errori (`mostraInformazione`), salvataggio non riuscito (`mostraSalvataggioNonRiuscito`, FI4.5) |
| `FormatoCampi` | classe di utilità | Conversione tra il testo dei campi e i valori: lettura di testi obbligatori (`leggiTesto`, valore delle ricerche), di interi (`leggiIntero`, piano e capienza del modulo), di interi maggiori di zero (`leggiInteroPositivo`, solo capienza minima delle ricerche), di orari hh:mm e di date gg/mm/aaaa con `DatiNonValidiException` sul campo (IU3, IU7); formattazione di date, orari, fasce (`formattaOrario`, "08:30–10:30") e nomi dei docenti (`formattaDocente`, "Rossi Mario") come compaiono nelle tabelle |

**Commento delle scelte.**

*Controller senza regole del dominio.* Ogni gestore di evento segue lo stesso schema: legge i campi, converte i testi con `FormatoCampi`, chiama un metodo dell'interfaccia di servizio, aggiorna la tabella oppure mostra l'errore con `Dialoghi`. Nessun controller decide se una prenotazione è in conflitto, se un'aula si può cancellare o se un'e-mail è già usata: queste decisioni sono nei servizi e nelle entità, che si possono testare senza JavaFX (NF10 esclude dai test obbligatori le classi dell'interfaccia grafica, quindi è importante che la logica non stia lì). Anche la verifica che precede la conferma di una cancellazione è una lettura (3.2).

*Dipendenze passate dal `Navigatore`.* I controller ricevono le dipendenze nel costruttore e le tengono in campi `final`, per questo nel diagramma 4 sono associazioni. Il `Navigatore` riceve da `App` le tre interfacce `Gestione…` (non la `Segreteria`) e carica ogni file FXML con `FXMLLoader.setControllerFactory`; la fabbrica (`creaController`) crea il controller richiesto con le interfacce che gli servono: `AuleController` riceve `GestioneAule` e `GestionePrenotazioni`, `HomeController` solo il `Navigatore`. I controller non creano i propri servizi e non li cercano in variabili globali, e nessuna classe del package dipende da una classe concreta dei servizi.

*Ricerca con il criterio.* Le schede Aule e Docenti hanno il menu "Cerca per", il campo del valore e i pulsanti "Cerca" e "Mostra tutte"/"Mostra tutti", come in UC5 e UC10. `onCerca()` sceglie il metodo di servizio in base al criterio (`cercaAulePerNome`, `cercaAulaPerCodice`, `cercaAulePerCapienza`; `cercaDocentiPerCognome`, `cercaDocentePerEmail`); il valore è letto con `FormatoCampi.leggiTesto`, che segnala un campo vuoto (UC5 2b, UC10 2a, IU3), e una capienza minima non valida è segnalata da `FormatoCampi.leggiInteroPositivo` (UC5 2a); gli errori sono mostrati con `Dialoghi.mostraDatiNonValidi`. Se non ci sono risultati la tabella mostra "Nessuna aula trovata" o "Nessun docente trovato" (UC5 3a, UC10 3a); `onMostraTutti()` torna all'elenco completo (UC5 3b, UC10 3b). I testi delle tabelle vuote sono impostati in `initialize()`.

*Salvataggio fallito.* Su `ArchivioException` i controller mostrano con `Dialoghi.mostraSalvataggioNonRiuscito` che la modifica è attiva ma non ancora salvata e che si riproverà al prossimo salvataggio o alla chiusura; il testo dell'avviso è scritto una sola volta, in `Dialoghi`, invece che in ogni controller. `NuovaPrenotazioneController` in questo caso imposta comunque `inserita` a `true` e chiude la finestra: le prenotazioni sono già in memoria e non devono poter essere inserite una seconda volta.

*Una finestra, contenuto sostituito.* Le tre sezioni si alternano nella stessa finestra: il `Navigatore` sostituisce la radice della scena. Ogni scheda ha un pulsante "indietro" verso la schermata iniziale. La finestra di inserimento è invece modale, perché è un'operazione breve che termina con un esito (`apriNuovaPrenotazione` restituisce `true` se ha inserito almeno una prenotazione) e può essere aperta già compilata (IU9).

*Aggiornamento delle tabelle.* Dopo ogni operazione il controller rilegge l'elenco dal servizio e lo rimette nella tabella. Con un solo utente (NF14) e una sola schermata visibile alla volta, nessun'altra vista può diventare obsoleta: un meccanismo di notifica non porterebbe benefici (sezione 7.4).

*`FormatoCampi` senza JavaFX.* La classe lavora su `String`, `int`, `LocalDate` e `LocalTime` e non importa nulla di JavaFX: i messaggi di errore dei campi di testo, numerici e orari sono testabili con JUnit anche se la classe appartiene al package dell'interfaccia. `leggiTesto` toglie gli spazi iniziali e finali e rifiuta un valore vuoto ("Il valore da cercare non può essere vuoto"). `leggiInteroPositivo` serve solo alla capienza minima delle ricerche e produce il messaggio di UC5 2a e UC11 3a ("La capienza minima deve essere un numero intero maggiore di zero"); nella ricerca delle aule disponibili un campo capienza minima vuoto non viene letto e vale 0, cioè nessun filtro. La capienza del modulo si legge con `leggiIntero`: la regola "maggiore di zero" la verifica solo `Aula` (DRY). `leggiData` è l'inverso di `formattaData`: le colonne "Data" delle tabelle mostrano il testo gg/mm/aaaa e la usano come criterio di ordinamento, così il riordino per colonna (IU10) segue la data e non l'ordine alfabetico del testo.

*Scelte e informazioni.* Per la cancellazione di una prenotazione ricorrente `Dialoghi.chiediScelta` mostra le opzioni "Solo questa occorrenza" e "Tutte le occorrenze future" e restituisce l'indice di quella scelta, oppure -1 se l'impiegato annulla. `Dialoghi.mostraInformazione` mostra gli esiti positivi ("Inserite 14 prenotazioni") e gli avvisi che non sono errori ("La serie non ha occorrenze future"), distinti graficamente dagli errori di `mostraErrore`.

### 3.5 Vista complessiva

![Diagramma delle classi 5 – Vista complessiva](../../diagrammi/classi/diagramma-5-complessivo.png)

*Diagramma delle classi 5 · tutte le classi, raggruppate per package*

Il diagramma riporta tutte le classi senza attributi e metodi, con le relazioni principali. Si leggono le scelte delle sezioni precedenti:

- da `modello` non parte nessuna freccia verso altri package: il dominio non dipende da nulla;
- la `Segreteria` è composta dai tre registri (rombo pieno), che esistono solo dentro di lei; ogni registro aggrega le proprie entità (rombo vuoto, molteplicità *), che continuano a esistere anche fuori dal registro, per esempio nei `DatiArchivio` o nelle prenotazioni;
- `ArchivioCsv` realizza `Archivio` e usa `CodificaCsv`; non ha relazioni con l'interfaccia grafica, e la `Segreteria` conosce solo l'interfaccia `Archivio`;
- i controller sono collegati alle interfacce `Gestione…` che usano, come nel diagramma 4 e nella tabella di 7.3 (`HomeController` non ne usa nessuna); i controller delle schede, non la finestra di inserimento, sono collegati anche al `Navigatore`; dall'interfaccia grafica non parte nessuna relazione verso la classe concreta `Segreteria`;
- `App` crea («create») le tre classi concrete `ArchivioCsv`, `Segreteria` e `Navigatore`; è collegata a `interfaccia`, `servizi` e `persistenza`, non al `modello`, perché non usa le sue classi.

## 4. Diagrammi di sequenza

I diagrammi di sequenza descrivono le interazioni che coinvolgono più classi o che realizzano le regole più delicate dei requisiti. Le operazioni semplici, come l'inserimento di un'aula o l'elenco dei docenti, non sono disegnate: seguono lo schema controller → interfaccia di servizio → registro e terminano con il salvataggio del diagramma 7. Ogni diagramma mostra solo gli oggetti principali (controller, `Segreteria`, registri e archivio): i passaggi interni sono riassunti in un messaggio e descritti per esteso nel testo, le finestre di `Dialoghi` compaiono come risposte del controller all'impiegato e le uscite anticipate (dati non validi, conflitti, annullamenti) sono frammenti `break`.

### 4.1 Inserimento di una prenotazione ricorrente

![Diagramma di sequenza 1 – Prenotazione ricorrente](../../diagrammi/sequenza/sequenza-1-prenotazione-ricorrente.png)

*Diagramma di sequenza 1 · UC14 e UC15*

**Cosa mostra.** Le interazioni che vanno dalla pressione di "Conferma" nella finestra Nuova prenotazione, con la casella "Ripeti ogni settimana" selezionata, fino al salvataggio dell'intera serie o al suo rifiuto.

**Flusso normale.**

1. `c : NuovaPrenotazioneController` legge aula, docente e tipo dalle `ComboBox`, la denominazione, la data, gli orari (con `FormatoCampi.leggiOra`) e la data di termine, e costruisce la `FasciaOraria` della prima occorrenza.
2. Il controller chiama `inserisciPrenotazioneRicorrente(aula, docente, tipo, denominazione, primaOccorrenza, fineSerie)` su `s : Segreteria`.
3. La `Segreteria` verifica che l'inizio della prima occorrenza sia successivo all'istante dell'orologio (A10: un inizio uguale all'istante attuale è rifiutato) e che `fineSerie` sia presente e non preceda la sua data (FI3.6), poi genera l'identificativo della serie con `UUID.randomUUID()`.
4. In un ciclo, finché la data non supera `fineSerie`, ottiene la fascia della settimana i-esima con `spostaDiSettimane(i)` e crea una `Prenotazione` con l'identificativo della serie e la data di termine (FI3.3, ED4, A5). Se `fineSerie` coincide con la prima data la serie ha una sola occorrenza, e resta comunque una serie.
5. La lista delle occorrenze passa a `RegistroPrenotazioni.aggiungi`, che per ogni occorrenza chiama `trovaConflitti`; questo confronta l'occorrenza con le prenotazioni esistenti tramite `confliggeCon`, che a sua volta usa `FasciaOraria.siSovrapponeA` (UC15).
6. Non ci sono conflitti: il registro aggiunge tutte le occorrenze.
7. La `Segreteria` chiama `salva()`, che passa un nuovo `DatiArchivio` ad `Archivio.salva` (FI4.1), e restituisce la lista delle occorrenze; il controller indica quante prenotazioni sono state inserite (UC14, passo 4) con `Dialoghi.mostraInformazione` ("Inserite N prenotazioni"), chiude la finestra e `isInserita()` restituisce `true`.

**Flussi alternativi.**

- Un dato non è valido (orario non nel formato hh:mm, fine non successiva all'inizio, inizio della prima occorrenza non successivo all'istante attuale, "Ripeti ogni settimana" selezionato con "Ripeti fino al" vuoto, data di termine precedente): `DatiNonValidiException` arriva al controller, che la mostra con `Dialoghi.mostraDatiNonValidi`; la finestra resta aperta (IU3, UC14 1a).
- Almeno un'occorrenza è in conflitto: `aggiungi` lancia `SovrapposizioneException` con tutti i conflitti, senza aggiungere nulla; l'eccezione attraversa la `Segreteria`, che non salva, e il controller chiama `Dialoghi.mostraPrenotazioni` con `getConflitti()` (FI3.9, IU4, UC14 3a).
- Il salvataggio fallisce: le occorrenze sono già in memoria; il controller imposta `inserita` a `true`, mostra l'errore con `Dialoghi.mostraErrore` e chiude la finestra, così la serie non può essere inserita due volte (il resto nel diagramma 7).

**Requisiti realizzati.** UC12, UC14, UC15; FI3.3, FI3.4, FI3.5, FI3.6, FI3.7, FI3.8, FI3.9, FI4.1, FI4.5; ED4; IU3, IU4, IU7; A4, A5, A10.

### 4.2 Ricerca delle aule disponibili

![Diagramma di sequenza 2 – Aule disponibili](../../diagrammi/sequenza/sequenza-2-aule-disponibili.png)

*Diagramma di sequenza 2 · UC11*

**Cosa mostra.** Come la ricerca delle aule libere riusa la stessa regola di sovrapposizione del controllo dei conflitti.

**Flusso normale.**

1. `PrenotazioniController.onCercaDisponibili()` legge la data dal `DatePicker`, converte ora di inizio e ora di fine con `FormatoCampi.leggiOra` e, solo se il campo è compilato, la capienza minima con `FormatoCampi.leggiInteroPositivo`; un campo vuoto non viene letto e vale 0, cioè nessun filtro.
2. Crea la `FasciaOraria` richiesta e chiama `cercaAuleDisponibili(fascia, capienzaMinima)` sulla `Segreteria`.
3. La `Segreteria` ottiene da `RegistroAule.cercaPerCapienzaMinima(capienzaMinima)` le aule con capienza sufficiente (tutte, se la capienza minima è 0), già ordinate per codice.
4. Per ogni aula chiama `RegistroPrenotazioni.isAulaLibera(aula, fascia)`, che scorre le prenotazioni dell'aula e restituisce `false` alla prima per cui `siSovrapponeA` è vero, senza guardare le altre; se non ne trova restituisce `true`.
5. Il controller mostra le aule libere nella tabella dei risultati.

**Flussi alternativi.**

- Orario non valido, fine non successiva all'inizio o capienza minima che non è un numero intero maggiore di zero: `DatiNonValidiException` da `FormatoCampi` o dal costruttore di `FasciaOraria`, mostrata con `Dialoghi.mostraDatiNonValidi` (UC11 3a).
- Nessuna aula libera: la tabella vuota mostra il messaggio "Nessuna aula disponibile" (UC11 4a).

**Requisiti realizzati.** UC11; FI3.1; IU3, IU7; A4. Il risultato alimenta IU9 (pulsante "Prenota quest'aula").

### 4.3 Modifica di un docente

![Diagramma di sequenza 3 – Modifica docente](../../diagrammi/sequenza/sequenza-3-modifica-docente.png)

*Diagramma di sequenza 3 · UC7*

**Cosa mostra.** L'ordine delle operazioni che garantisce A7, nell'ordine dei passi di UC7: le prenotazioni passate conservano i dati che il docente aveva, quelle future mostrano i dati nuovi.

**Flusso normale.**

1. `DocentiController.onConferma()`, in modalità modifica, chiama `modificaDocente(docente, email, nome, cognome)` sulla `Segreteria`.
2. La `Segreteria` crea un `Docente` temporaneo con i nuovi dati: il costruttore li valida e toglie gli spazi iniziali e finali (FI2.3, UC7 passo 4).
3. Chiama `RegistroDocenti.verificaEmailDisponibile(nuovi.getEmail(), docente)`: l'e-mail ripulita non deve appartenere a un altro docente (FI2.2, UC7 passo 5).
4. Ottiene le prenotazioni del docente con `RegistroPrenotazioni.perDocente(docente)` e, in un ciclo, chiama `congelaDatiDocente()` su quelle per cui `isFutura(adesso)` è falso; ciascuna salva una copia ottenuta con `Docente.copia()`, se non ne ha già una.
5. Chiama `docente.modifica(...)` con i dati già verificati, che a questo punto non può fallire (FI2.4). Le prenotazioni future, che fanno riferimento allo stesso oggetto, mostrano i dati nuovi (FI2.11).
6. Chiama `salva()` (FI4.1); il controller aggiorna tabella e dettaglio.

**Flussi alternativi.**

- Dati non validi: il costruttore del docente temporaneo lancia `DatiNonValidiException` al passo 2, prima di qualunque modifica (UC7 4a).
- E-mail già usata da un altro docente: `DatiNonValidiException` sul campo "E-mail" al passo 3, anche qui prima di qualunque modifica (UC7 5a).
- Il salvataggio fallisce: diagramma 7.

Con questo ordine il congelamento dei dati storici avviene solo quando la modifica è sicura, e l'impiegato non vede mai effetti parziali.

**Requisiti realizzati.** UC7; FI2.2, FI2.3, FI2.4, FI2.11, FI4.1; IU3; A7, A13.

### 4.4 Cancellazione di un'aula

![Diagramma di sequenza 4 – Cancellazione di un'aula](../../diagrammi/sequenza/sequenza-4-elimina-aula.png)

*Diagramma di sequenza 4 · UC3*

**Cosa mostra.** La cancellazione vincolata di A8 nell'ordine dei passi di UC3: verifica delle prenotazioni future, eventuale rifiuto, conferma, cancellazione. Un'aula con prenotazioni future non si cancella, le prenotazioni passate si cancellano con lei. La cancellazione di un docente (UC8) segue lo stesso schema con `getPrenotazioniFutureDocente`, `perDocente`, `RegistroDocenti.rimuovi` ed `eliminaDocente`.

**Flusso normale.**

1. `AuleController.onElimina()` chiama `getPrenotazioniFutureAula(aula)` sulla `Segreteria`, che ottiene le prenotazioni dell'aula con `perAula(aula)` e restituisce quelle per cui `isFutura(adesso)` è vero (UC3 passo 2).
2. La lista è vuota: il controller chiede conferma con `Dialoghi.chiediConferma`, indicando l'aula e avvisando che verranno cancellate anche le sue prenotazioni passate o in corso (IU5, UC3 passo 3).
3. L'impiegato conferma; il controller chiama `eliminaAula(aula)` sulla `Segreteria`.
4. La `Segreteria` ripete il controllo (3.2): ottiene le prenotazioni con `perAula(aula)` e le divide con `isFutura(adesso)`; una prenotazione in corso non è futura (A9) e va con le passate.
5. Non ci sono prenotazioni future: chiama `rimuoviTutte(passate)` sul registro delle prenotazioni, poi `RegistroAule.rimuovi(aula)` (FI1.5, FI1.7), poi `salva()`.
6. Il controller ricarica la tabella e svuota il dettaglio.

**Flussi alternativi.**

- L'aula ha prenotazioni future (passo 1): il controller indica quante e quali sono con `Dialoghi.mostraPrenotazioni` e si ferma, senza chiedere conferma e senza chiamare `eliminaAula` (FI1.6, UC3 2a).
- L'impiegato annulla: nessuna chiamata ai servizi (UC3 4a).
- Caso difensivo: `eliminaAula` trova comunque prenotazioni future. La `Segreteria` lancia `OperazioneNonConsentitaException` con l'elenco, senza rimuovere nulla, e il controller lo mostra con lo stesso `Dialoghi.mostraPrenotazioni`.

**Requisiti realizzati.** UC3 (e, con lo stesso schema, UC8); FI1.5, FI1.6, FI1.7, FI2.5, FI2.6, FI2.7, FI4.1; IU5; A8; ED6.

### 4.5 Cancellazione di una prenotazione ricorrente

![Diagramma di sequenza 5 – Cancellazione di una prenotazione ricorrente](../../diagrammi/sequenza/sequenza-5-elimina-serie.png)

*Diagramma di sequenza 5 · UC17 e UC18*

**Cosa mostra.** La cancellazione di una prenotazione che fa parte di una serie, con il solo pulsante "Elimina" della scheda Prenotazioni: la scelta tra la sola occorrenza selezionata e tutte le occorrenze future (UC17 2a) e, nel secondo caso, la conferma di UC18 (3.2).

**Flusso normale.**

1. Con una prenotazione selezionata, `PrenotazioniController.onElimina()` verifica con `isRicorrente()` che appartenga a una serie e chiede con `Dialoghi.chiediScelta` se cancellare "Solo questa occorrenza" o "Tutte le occorrenze future".
2. L'impiegato sceglie "Tutte le occorrenze future": il controller chiama `getOccorrenzeFuture(occorrenza)` sulla `Segreteria`, che ottiene le occorrenze con `occorrenzeDellaSerie(occorrenza.getIdSerie())` e restituisce, ordinate per data, quelle per cui `isFutura(adesso)` è vero (A9, UC18 passo 1).
3. La lista non è vuota: il controller mostra `Dialoghi.chiediConferma` con il riepilogo ricavato dalla lista, con le date scritte da `FormatoCampi.formattaData` (IU5, UC18 passo 2).
4. Dopo la conferma chiama `eliminaOccorrenzeFuture(occorrenza)`; la `Segreteria` ripete la selezione partendo da `occorrenza.getIdSerie()` e passa le occorrenze future a `rimuoviTutte`.
5. Chiama `salva()`; il controller ricarica la tabella.

**Flussi alternativi.**

- Prenotazione singola: non c'è la finestra di scelta; il controller chiede conferma mostrando i dati della prenotazione e chiama `eliminaPrenotazione` (UC17, flusso normale).
- L'impiegato sceglie "Solo questa occorrenza": conferma con i dati della prenotazione, poi `eliminaPrenotazione`, che la rimuove con `RegistroPrenotazioni.rimuovi` lasciando invariate le altre occorrenze (FI3.13, UC17 2a).
- La serie non ha occorrenze future (lista vuota): il controller lo segnala con `Dialoghi.mostraInformazione` ("La serie non ha occorrenze future") e non chiama `eliminaOccorrenzeFuture` (UC18 1a).
- L'impiegato annulla la scelta (`chiediScelta` restituisce -1) o la conferma: nessuna modifica (UC17 3a, UC18 3a).

La precondizione `@pre occorrenza.isRicorrente()` di `eliminaOccorrenzeFuture` è garantita dall'interfaccia: il ramo che porta a questo metodo esiste solo dopo la finestra di scelta, che compare solo per le prenotazioni ricorrenti. In ogni caso `getOccorrenzeFuture` restituisce una lista vuota per una prenotazione singola.

**Requisiti realizzati.** UC17, UC18; FI3.13, FI3.14, FI4.1; IU5, IU8; A9; ED4, ED6.

### 4.6 Avvio e caricamento dell'archivio

![Diagramma di sequenza 6 – Avvio](../../diagrammi/sequenza/sequenza-6-avvio.png)

*Diagramma di sequenza 6 · avvio dell'applicazione*

**Cosa mostra.** La composizione degli oggetti all'avvio e la lettura dell'archivio.

**Flusso normale.**

1. `App.start` crea `ArchivioCsv` sulla cartella dell'archivio e `Segreteria` con l'archivio e l'orologio di sistema.
2. Chiama `carica()` sulla `Segreteria`, che chiama `carica()` sull'archivio.
3. `ArchivioCsv` chiama prima `completaSalvataggioInterrotto()`: se trova il marcatore `salvataggio.pronto` completa gli spostamenti rimasti, poi cancella i temporanei orfani e il marcatore (6.6).
4. Legge `aule.csv` e `docenti.csv`, poi `prenotazioni.csv`: ogni riga è scomposta con `CodificaCsv.scomponiRiga` e trasformata in entità con i costruttori; alle prenotazioni con i campi storici compilati passa una copia del docente con `ripristinaDatiDocenteStorici`. Restituisce un `DatiArchivio`.
5. La `Segreteria` passa le prenotazioni a `RegistroPrenotazioni.ripristina`, che controlla che non ci siano sovrapposizioni (3.2), e poi aule e docenti agli altri due registri (FI4.2).
6. `App` crea il `Navigatore` con la segreteria vista come tre interfacce, imposta la richiesta di chiusura della finestra e chiama `mostraHome()`.

**Flussi alternativi.**

- Nessuno dei tre file esiste: `carica()` restituisce `DatiArchivio.vuoto()`; i file verranno creati al primo salvataggio (FI4.3).
- Prenotazioni sovrapposte: `ripristina` lancia `SovrapposizioneException`, che la `Segreteria` trasforma in `ArchivioException` ("L'archivio contiene prenotazioni sovrapposte"); nessun registro è stato riempito e si prosegue come nel caso seguente.
- Un file è illeggibile o contiene un errore (6.5): `ArchivioException` con file e numero di riga; la `Segreteria` resta vuota e `App` chiede con `Dialoghi.chiediConferma` se proseguire con un archivio vuoto, avvisando che i file attuali verranno sovrascritti alla prima modifica. Se l'impiegato prosegue si continua dal passo 6; se rifiuta (frammento `break`), l'applicazione si chiude senza creare il `Navigatore` e i file restano intatti (FI4.4).

**Requisiti realizzati.** FI4.2, FI4.3, FI4.4; NF2, NF4, NF11; A7 (ripristino dei dati storici).

### 4.7 Salvataggio dell'archivio

![Diagramma di sequenza 7 – Salvataggio](../../diagrammi/sequenza/sequenza-7-salvataggio.png)

*Diagramma di sequenza 7 · salvataggio automatico*

**Cosa mostra.** Il salvataggio eseguito al termine di ogni operazione che modifica i dati e la segnalazione degli errori. L'operazione d'esempio è l'inserimento di un'aula (UC1); lo schema è lo stesso per tutte le altre.

**Flusso normale.**

1. `salva()` della `Segreteria` crea un `DatiArchivio` con gli elenchi dei tre registri e chiama `salva(dati)` sull'archivio.
2. `ArchivioCsv` chiama per prima cosa `completaSalvataggioInterrotto()` (passo 0 di 6.6), così un marcatore rimasto da un salvataggio fallito non blocca questo salvataggio e non vengono promossi temporanei parziali; poi crea la cartella se manca e, per ciascuno dei tre file, scrive l'intestazione e una riga per elemento, composta con `CodificaCsv.componiRiga`, in un file `*.csv.tmp`.
3. Quando i tre temporanei sono completi crea il marcatore vuoto `salvataggio.pronto`.
4. Sposta i temporanei sui definitivi con `Files.move` e `ATOMIC_MOVE` (se il file system non lo supporta, con `REPLACE_EXISTING`).
5. Cancella il marcatore; la `Segreteria` registra che non ci sono modifiche non salvate.

**Flussi alternativi.**

- Errore di scrittura in un passo qualsiasi (disco pieno, cartella in sola lettura): i passi successivi all'errore non vengono eseguiti (frammento `break`). L'`IOException` diventa `ArchivioException` con un messaggio leggibile e la causa originale. Se l'errore avviene prima del marcatore, i definitivi sono quelli del salvataggio precedente; se avviene dopo, il passo 0 del caricamento o del salvataggio successivo completa gli spostamenti (NF4). L'eccezione attraversa la `Segreteria`, dove la modifica resta in memoria e viene registrata come non salvata, e arriva al controller, che la mostra con `Dialoghi.mostraErrore` (FI4.5).

**Requisiti realizzati.** FI4.1, FI4.5; NF3, NF4, NF11; A16.

## 5. Interfaccia utente

L'interfaccia parte dalle bozze a mano delle schermate iniziale, Aule e Docenti; la scheda Prenotazioni e la finestra di inserimento sono state progettate con la stessa struttura. Dalle bozze viene anche la navigazione: la schermata iniziale è la finestra principale e offre le tre sezioni, ciascuna a un clic (IU1); ogni scheda ha la freccia "indietro" per tornarci. Dove le bozze divergevano dai requisiti valgono i requisiti: gli elenchi sono tabelle (IU2), la ricerca di aule e docenti usa il menu "Cerca per" come in UC5 e UC10, la cancellazione di un'aula o di un docente con prenotazioni future è rifiutata prima di chiedere conferma, come in UC3 e UC8 (A8). Le etichette dei pulsanti seguono i casi d'uso ("Nuova aula", "Nuovo docente", "Modifica", "Elimina").

| Requisito | Dove è realizzato |
|---|---|
| IU1 | La schermata iniziale, finestra principale, offre le tre sezioni con tre pulsanti; freccia "indietro" in ogni scheda (5.1) |
| IU2 | Tabelle di aule, docenti, prenotazioni, aule disponibili, prenotazioni da svolgere, conflitti (5.2–5.5) |
| IU3 | `Dialoghi.mostraDatiNonValidi` con campo e vincolo da `DatiNonValidiException` (tutte le schermate con moduli) |
| IU4 | Finestra dei conflitti con data, orario, aula, docente (5.5) |
| IU5 | `Dialoghi.chiediConferma` prima di ogni cancellazione, con l'oggetto da cancellare oppure il riepilogo delle occorrenze future (5.2–5.4; motivazione in 3.2); per aule e docenti la conferma compare solo dopo la verifica delle prenotazioni future |
| IU6 | `ComboBox` di aula e docente nella finestra di inserimento (5.5) |
| IU7 | `DatePicker` per le date, non modificabile da tastiera: la data si sceglie solo dal calendario, così non può essere scritta in un formato sbagliato; campi hh:mm letti da `FormatoCampi.leggiOra` (5.4, 5.5) |
| IU8 | Colonna "Serie" con il simbolo ↻ (5.3, 5.4) |
| IU9 | Pulsante "Prenota quest'aula" nei risultati della ricerca (5.4) |
| IU10 | Riordino per colonna delle `TableView` (5.2–5.4) |
| IU11 | Indicatore "Libera/Occupata adesso" nel dettaglio dell'aula, `isAulaOccupataOra` (5.2) |
| IU12 | Riquadro "Giornata dell'aula" con le frecce per il giorno precedente e successivo, `getPrenotazioniAulaNelGiorno` (5.2) |
| IU13 | Tabella "Prenotazioni da svolgere" nel dettaglio del docente, `getPrenotazioniDaSvolgere` (5.3) |

### 5.1 Schermata iniziale

![Wireframe 1 – Schermata iniziale](../../diagrammi/interfaccia/schermata-1-home.png)

`Home.fxml`, `HomeController`. È la finestra principale: tre pulsanti grandi aprono le tre sezioni con un clic (IU1); da ciascuna sezione ogni funzionalità richiede al massimo altri due clic (NF5). Descrizione completa: [`schermata-1-home.md`](../../diagrammi/interfaccia/schermata-1-home.md).

### 5.2 Scheda Aule

![Wireframe 2 – Scheda Aule](../../diagrammi/interfaccia/schermata-2-aule.png)

`Aule.fxml`, `AuleController`. A sinistra il menu "Cerca per" (Nome, Codice, Capienza minima) con il campo del valore, "Cerca" e "Mostra tutte" (UC5, FI1.9–FI1.11), e la tabella delle aule ordinata per codice (FI1.8, IU2, IU10). A destra il dettaglio dell'aula selezionata con Modifica ed Elimina, l'indicatore "Libera/Occupata adesso" (IU11) e la giornata dell'aula, sfogliabile con le frecce (IU12). "Nuova aula" e "Modifica" trasformano il pannello di destra nel modulo mostrato sotto la schermata; nella modifica il codice non è modificabile (A7). "Elimina" verifica prima le prenotazioni future dell'aula e chiede conferma solo se non ce ne sono, con le stesse finestre della scheda Docenti. Descrizione completa: [`schermata-2-aule.md`](../../diagrammi/interfaccia/schermata-2-aule.md).

### 5.3 Scheda Docenti

![Wireframe 3 – Scheda Docenti](../../diagrammi/interfaccia/schermata-3-docenti.png)

`Docenti.fxml`, `DocentiController`. Stessa struttura della scheda Aule: menu "Cerca per" (Cognome, E-mail) con il campo del valore, "Cerca" e "Mostra tutti" (UC10, FI2.9, FI2.10), tabella in ordine alfabetico (FI2.8), dettaglio con la tabella delle prenotazioni da svolgere (IU13). Sotto la schermata sono disegnati il modulo e le due finestre aperte da "Elimina", nell'ordine di UC8: se il docente ha prenotazioni future, il rifiuto che indica quante sono e le elenca (A8); altrimenti la conferma con il riepilogo (IU5). Le stesse finestre sono usate dalla scheda Aule. Descrizione completa: [`schermata-3-docenti.md`](../../diagrammi/interfaccia/schermata-3-docenti.md).

### 5.4 Scheda Prenotazioni

![Wireframe 4 – Scheda Prenotazioni](../../diagrammi/interfaccia/schermata-4-prenotazioni.png)

`Prenotazioni.fxml`, `PrenotazioniController`. In alto il riquadro "Cerca aule disponibili" con data, orari, capienza minima e tabella dei risultati, da cui "Prenota quest'aula" apre la finestra di inserimento già compilata (FI3.1, IU9). Sotto, i filtri per aula o per docente e la tabella delle prenotazioni in ordine di data e ora, con la colonna "Serie" (FI3.10–FI3.12, IU8). In fondo i pulsanti "Nuova prenotazione" ed "Elimina". Per una prenotazione ricorrente "Elimina" apre la finestra di scelta tra "Solo questa occorrenza" e "Tutte le occorrenze future"; la seconda porta alla conferma di UC18 (UC17, UC18). I due filtri non si combinano: scegliere un'aula riporta il docente su "Tutti" e viceversa, perché FI3.11 e FI3.12 chiedono le prenotazioni di un'aula oppure di un docente. Le due finestre sono disegnate sotto la schermata. Descrizione completa: [`schermata-4-prenotazioni.md`](../../diagrammi/interfaccia/schermata-4-prenotazioni.md).

### 5.5 Finestra Nuova prenotazione

![Wireframe 5 – Finestra Nuova prenotazione](../../diagrammi/interfaccia/schermata-5-nuova-prenotazione.png)

`NuovaPrenotazione.fxml`, `NuovaPrenotazioneController`. Finestra modale con aula e docente scelti da elenchi (IU6), tipo di attività, denominazione, data con selettore di calendario e orari hh:mm (IU7), casella "Ripeti ogni settimana" che abilita "Ripeti fino al" (FI3.3). Se la prenotazione o la serie è rifiutata per sovrapposizione, la seconda finestra elenca le prenotazioni in conflitto (IU4). Descrizione completa: [`schermata-5-nuova-prenotazione.md`](../../diagrammi/interfaccia/schermata-5-nuova-prenotazione.md).

## 6. Formato dei file dell'archivio

### 6.1 Organizzazione

L'archivio è formato da tre file di testo nella cartella `PrenotazioneAule` della home dell'utente (NF11), uno per tipo di entità. Regole comuni ai tre file:

- codifica UTF-8, per i caratteri accentati di nomi e denominazioni (NF6);
- separatore `;` (`CodificaCsv.SEPARATORE`), lo stesso usato da Excel con le impostazioni italiane: i file si aprono con un foglio di calcolo importandoli come testo UTF-8 con separatore punto e virgola (non scriviamo il BOM);
- prima riga di intestazione con i nomi delle colonne;
- un campo che contiene `;`, virgolette o un a capo è racchiuso tra virgolette, e le virgolette interne sono raddoppiate;
- date in formato ISO `aaaa-mm-gg`, orari `hh:mm`, numeri interi in notazione decimale;
- un campo facoltativo assente è vuoto.

### 6.2 `aule.csv`

| Colonna | Contenuto | Vincoli |
|---|---|---|
| `codice` | Codice univoco dell'aula | Non vuoto; unico senza distinguere maiuscole e minuscole (FI1.2) |
| `nome` | Nome dell'aula | Non vuoto |
| `edificio` | Edificio | Non vuoto |
| `piano` | Piano | Intero; 0 = piano terra, negativo = interrato (A12) |
| `capienza` | Numero di posti | Intero maggiore di zero (A12) |

Esempio:

```
codice;nome;edificio;piano;capienza
A101;Aula 101;Edificio A;1;120
```

### 6.3 `docenti.csv`

| Colonna | Contenuto | Vincoli |
|---|---|---|
| `email` | E-mail istituzionale | Formato valido secondo A13; unica senza distinguere maiuscole e minuscole (FI2.2) |
| `nome` | Nome | Non vuoto |
| `cognome` | Cognome | Non vuoto |

Esempio:

```
email;nome;cognome
m.rossi@unisa.it;Mario;Rossi
```

### 6.4 `prenotazioni.csv`

| Colonna | Contenuto | Vincoli |
|---|---|---|
| `codiceAula` | Codice attuale dell'aula prenotata | Deve esistere in `aule.csv` |
| `emailDocente` | E-mail attuale del docente responsabile | Deve esistere in `docenti.csv` |
| `tipo` | Tipo di attività | Nome di una costante di `TipoAttivita`: `LEZIONE`, `ESAME`, `SEMINARIO`, `ALTRO` |
| `denominazione` | Denominazione dell'attività | Non vuota |
| `data` | Data della prenotazione | `aaaa-mm-gg` |
| `oraInizio` | Ora di inizio | `hh:mm` |
| `oraFine` | Ora di fine | `hh:mm`, successiva a `oraInizio` (A4) |
| `idSerie` | Identificativo della serie | Vuoto per le prenotazioni singole; uguale per tutte le occorrenze della stessa serie (ED4) |
| `fineSerie` | Data di termine della serie | Vuota se e solo se `idSerie` è vuoto; non precede `data` |
| `nomeStorico` | Nome del docente quando la prenotazione si è svolta | Vuoto se non ci sono dati storici (A7) |
| `cognomeStorico` | Cognome storico | Come sopra |
| `emailStorica` | E-mail storica | Come sopra; i tre campi storici sono tutti presenti o tutti vuoti |

Esempio, con un'occorrenza di una serie e una prenotazione singola passata con dati storici (la docente ha cambiato e-mail dopo l'esame) e una denominazione che contiene il separatore:

```
codiceAula;emailDocente;tipo;denominazione;data;oraInizio;oraFine;idSerie;fineSerie;nomeStorico;cognomeStorico;emailStorica
A101;m.rossi@unisa.it;LEZIONE;Analisi I;2027-03-03;08:30;10:30;3f2b6c1e-8d4a-4c1b-9a77-2e5d0c9b1f42;2027-05-26;;;
B001;a.bianchi@unisa.it;ESAME;"Fisica II; prova scritta";2026-01-20;09:00;12:00;;;Anna;Bianchi;anna.bianchi@unisa.it
```

Il tipo è salvato con il nome della costante e non con l'etichetta: l'etichetta è un testo dell'interfaccia e potrebbe cambiare senza invalidare i file già scritti.

### 6.5 Caricamento ed errori

`ArchivioCsv.carica()` chiama prima `completaSalvataggioInterrotto()` (6.6), poi legge `aule.csv` e `docenti.csv` e infine `prenotazioni.csv`, risolvendo `codiceAula` ed `emailDocente` sugli oggetti appena creati. Se nessuno dei tre file esiste restituisce un archivio vuoto (FI4.3). In ogni altro caso di errore lancia `ArchivioException` con un messaggio come "prenotazioni.csv, riga 42: l'aula B007 non esiste" e non modifica i file (FI4.4). Sono errori:

- un file mancante quando gli altri esistono;
- un'intestazione diversa da quella attesa;
- una riga con un numero di campi sbagliato o con virgolette non bilanciate;
- un numero, una data o un orario illeggibili;
- un codice d'aula o un'e-mail duplicati;
- un riferimento a un'aula o a un docente inesistente;
- un dato che viola le invarianti delle entità (per esempio una capienza pari a zero o un'ora di fine che precede l'inizio);
- due prenotazioni sovrapposte per la stessa aula o lo stesso docente, rilevate da `RegistroPrenotazioni.ripristina` e segnalate da `Segreteria.carica` con il messaggio "L'archivio contiene prenotazioni sovrapposte" (3.2).

Il caricamento si ferma al primo errore.

### 6.6 Salvataggio

`ArchivioCsv.salva(dati)` scrive i tre file per intero dopo ogni modifica (A16):

0. chiama `completaSalvataggioInterrotto()`, descritto sotto, così un marcatore o dei temporanei rimasti da un salvataggio precedente fallito non bloccano questo salvataggio e nessun temporaneo parziale viene promosso;
1. crea la cartella se non esiste;
2. scrive `aule.csv.tmp`, `docenti.csv.tmp`, `prenotazioni.csv.tmp` e li chiude;
3. quando i tre temporanei sono completi, crea il file vuoto `salvataggio.pronto`;
4. sposta ciascun temporaneo sul definitivo con `Files.move(tmp, definitivo, ATOMIC_MOVE)`; se il file system non supporta lo spostamento atomico (`AtomicMoveNotSupportedException`) usa `Files.move(tmp, definitivo, REPLACE_EXISTING)`;
5. cancella `salvataggio.pronto`.

All'inizio di ogni caricamento e di ogni salvataggio, `completaSalvataggioInterrotto()` guarda il marcatore:

- se `salvataggio.pronto` esiste, il gruppo di temporanei è completo: completa gli spostamenti rimasti;
- poi cancella i file `*.csv.tmp` rimasti senza marcatore (la scrittura si è interrotta al passo 2, e i definitivi sono ancora quelli del salvataggio precedente, coerenti tra loro) e il marcatore.

Così dopo un'interruzione in qualunque punto l'archivio torna sempre a uno stato completo e coerente: quello precedente oppure quello nuovo, mai un misto dei due (NF4). Poiché il salvataggio avviene prima che il metodo di servizio restituisca il controllo all'interfaccia, una modifica confermata è già su disco quando l'impiegato vede il risultato (NF3). Se il salvataggio fallisce per un errore del disco, la modifica resta in memoria e il salvataggio successivo, dopo un'altra modifica o alla chiusura della finestra, riscrive l'intero archivio (3.2).

## 7. Scelte progettuali

### 7.1 Coesione

Livelli usati, dal più alto al più basso: funzionale > sequenziale > comunicazionale > procedurale > temporale > logica > coincidentale.

| Classe | Livello | Motivazione |
|---|---|---|
| `TipoAttivita` | Funzionale | Rappresenta solo l'insieme dei tipi ammessi e la loro etichetta |
| `DatiNonValidiException` | Funzionale | Trasporta solo il campo errato e il vincolo violato |
| `Aula` | Funzionale | Tutti i metodi servono a rappresentare un'aula e a mantenerne valide le invarianti; i confronti `haCodice` e `nomeContiene` riguardano i suoi dati |
| `Docente` | Funzionale | Come `Aula`; anche `isEmailValida` e `ORDINE_ALFABETICO`, pur statici, descrivono regole del docente e stanno con i dati a cui si applicano |
| `FasciaOraria` | Funzionale | Ogni operazione riguarda un intervallo di tempo: confronto, sovrapposizione, appartenenza, spostamento |
| `Prenotazione` | Funzionale | Tutti i metodi rispondono a domande su una singola prenotazione (è futura? è conclusa? è in conflitto? appartiene a una serie? quali dati del docente mostrare?) |
| `SovrapposizioneException`, `OperazioneNonConsentitaException`, `ArchivioException` | Funzionale | Ciascuna rappresenta un solo tipo di rifiuto o errore, con i dati per descriverlo |
| `DatiArchivio` | Comunicazionale | Raggruppa tre liste che non hanno operazioni comuni ma viaggiano sempre insieme tra `Segreteria` e `Archivio` |
| `Archivio` | Funzionale | Due operazioni simmetriche sullo stesso compito: conservare l'archivio |
| `RegistroAule`, `RegistroDocenti`, `RegistroPrenotazioni` | Funzionale | Ognuno gestisce un solo elenco e i vincoli che riguardano solo quell'elenco |
| `GestioneAule`, `GestioneDocenti`, `GestionePrenotazioni` | Funzionale | Ognuna raccoglie le operazioni di una sola area dei requisiti (FI1, FI2, FI3) |
| `Segreteria` | Comunicazionale | Le operazioni delle tre interfacce sono legate dal fatto di lavorare sugli stessi registri, sullo stesso archivio e sullo stesso orologio. È la classe meno coesa del modello e lo è per scelta: tiene insieme le regole che attraversano più elenchi. La coesione bassa è contenuta perché ogni metodo delega ai registri il lavoro sul singolo elenco e perché i client la vedono attraverso tre interfacce coese |
| `CodificaCsv` | Funzionale | Due operazioni inverse sullo stesso formato di riga |
| `ArchivioCsv` | Funzionale | Conserva l'archivio in CSV; internamente i metodi privati formano catene sequenziali (`leggiAule` e `leggiDocenti` producono gli elenchi con cui `leggiPrenotazioni` ricollega le prenotazioni; `scriviTemporaneo` precede `sostituisci`) |
| `Navigatore` | Funzionale | Tutti i metodi servono a mostrare una schermata e a preparare il suo controller |
| `HomeController` | Funzionale | Tre gestori, tutti di navigazione |
| `AuleController`, `DocentiController` | Comunicazionale | I gestori (ricerca, inserimento, modifica, cancellazione, giornata) operano sugli stessi campi della schermata e sull'aula o il docente selezionato |
| `PrenotazioniController` | Comunicazionale | I due riquadri della schermata (aule disponibili ed elenco) condividono gli stessi servizi e lo stesso stato della scheda |
| `NuovaPrenotazioneController` | Funzionale | Un solo compito: raccogliere i dati di una prenotazione e inserirla |
| `Dialoghi` | Logica | Metodi indipendenti della stessa categoria (finestre di avviso), scelti dal chiamante. Il livello è accettato consapevolmente: la classe non ha stato, quindi non introduce accoppiamento, e dà un solo punto per l'aspetto e i testi delle finestre (DRY) |
| `FormatoCampi` | Logica | Conversioni indipendenti tra testi dei campi e valori. Stesso ragionamento di `Dialoghi`: nessuno stato, messaggi d'errore uniformi in un solo punto, testabile senza JavaFX |
| `App` | Temporale | Raccoglie ciò che si fa all'avvio (creazione degli oggetti, caricamento, gestione dell'archivio danneggiato, prima schermata) e alla chiusura (salvataggio delle modifiche rimaste in memoria). È il livello tipico del punto di composizione, che non contiene altra logica |

Le classi con coesione inferiore a quella funzionale sono poche e hanno un motivo preciso: la `Segreteria` coordina, i controller seguono la struttura di una schermata, le classi di utilità raccolgono operazioni senza stato, `App` è il punto di avvio. Nessuna classe ha coesione coincidentale.

### 7.2 Accoppiamento

Livelli usati, dal più forte al più debole: per contenuti > per aree comuni > per controllo > per timbro > per dati (> nessun accoppiamento).

| Dipendenza | Livello | Motivazione |
|---|---|---|
| `AuleController` → `GestioneAule` (`inserisciAula`, `modificaAula`, `eliminaAula`, ricerche) | Per dati / per timbro | Per l'inserimento e le ricerche passano solo testi e interi letti dai campi; per modifica e cancellazione passa l'oggetto `Aula` selezionato, di cui il servizio usa l'identità |
| `DocentiController` → `GestioneDocenti` | Per dati / per timbro | Come sopra: stringhe per inserimento, modifica e ricerche, l'oggetto `Docente` per identificare quello da modificare o cancellare |
| `PrenotazioniController`, `NuovaPrenotazioneController` → `GestionePrenotazioni` | Per timbro | Passano oggetti del dominio (`Aula`, `Docente`, `FasciaOraria`, `TipoAttivita`, `Prenotazione`) già costruiti; i servizi usano solo i membri che servono (per esempio solo `getIdSerie()` dell'occorrenza in `eliminaOccorrenzeFuture`) |
| Controller → `FormatoCampi` | Per dati | Passano il testo del campo e il nome del campo, ricevono un `int` o un `LocalTime` |
| Controller → `Dialoghi` | Per dati / per timbro | Titolo e messaggio come stringhe; l'eccezione `DatiNonValidiException` o la lista di prenotazioni da mostrare; per `chiediScelta` la lista dei testi delle opzioni, con l'indice scelto come risultato |
| Controller → `Navigatore` | Per dati / per timbro | `mostraHome()` senza parametri; `apriNuovaPrenotazione(aula, fascia)` con due oggetti e un `boolean` di ritorno |
| `Navigatore` → controller | Per timbro | Passa nel costruttore le interfacce di servizio e sé stesso |
| `Segreteria` → `RegistroAule`, `RegistroDocenti` | Per dati / per timbro | Un testo o un intero per ciascuna ricerca; entità per aggiunta e rimozione |
| `Segreteria` → `RegistroPrenotazioni` | Per timbro | Liste di prenotazioni, aule, docenti, fasce |
| `Segreteria` → `Archivio` | Per timbro | Un solo oggetto `DatiArchivio` in ciascuna direzione |
| `Segreteria` → `Clock` | Per dati | Usa solo l'istante corrente |
| `ArchivioCsv` → `CodificaCsv` | Per dati | Liste di stringhe e stringhe |
| `ArchivioCsv` → entità del modello | Per dati | Chiama i costruttori con valori elementari e legge i getter |
| `Prenotazione` → `Aula`, `Docente`, `FasciaOraria` | Per timbro | Tiene i riferimenti ma usa solo pochi membri: `confliggeCon` usa `siSovrapponeA` e l'identità degli oggetti, `congelaDatiDocente` usa `copia()` |
| `RegistroPrenotazioni` → `Prenotazione` | Per timbro | Usa `confliggeCon`, `getAula`, `getDocente`, `getFascia`, `appartieneAllaSerie` |
| `App` → `ArchivioCsv`, `Segreteria`, `Navigatore` | Per dati / per timbro | Una `Path`, un `Clock`, lo `Stage` e la segreteria vista come tre interfacce; alla chiusura `haModificheNonSalvate()` e `salva()` |

Le forme più forti sono assenti per costruzione:

- **Per contenuti.** Tutti i campi sono privati e ogni modifica di stato passa per un metodo che verifica le invarianti (`Aula.modifica`, `Docente.modifica`, `congelaDatiDocente`). `DatiArchivio` copia le liste ricevute e restituisce liste non modificabili: impedisce di cambiare la composizione delle liste dopo lo scambio, mentre le entità contenute restano condivise e si modificano solo con i loro metodi. Le eccezioni portano copie degli elenchi.
- **Per aree comuni.** Non esistono variabili globali, campi statici modificabili o singleton. I membri statici sono solo costanti immutabili, per esempio `Docente.ORDINE_ALFABETICO`, `CodificaCsv.SEPARATORE`, i nomi dei file di `ArchivioCsv`, `App.CARTELLA_ARCHIVIO` e i nomi dei file FXML nel `Navigatore`. Anche l'istante corrente, che di solito si legge da una fonte globale, arriva alla `Segreteria` come `Clock` iniettato.
- **Per controllo.** Nessun metodo, nemmeno privato, riceve un indicatore che ne cambia il comportamento. Dove l'operazione ha due varianti ci sono due metodi distinti: `inserisciPrenotazione` e `inserisciPrenotazioneRicorrente` invece di un parametro `boolean ricorrente`; `eliminaPrenotazione` ed `eliminaOccorrenzeFuture` invece di un parametro "solo questa / tutta la serie". La scelta tra le varianti è fatta da `NuovaPrenotazioneController` e da `PrenotazioniController`, dove si trova l'informazione (la casella "Ripeti ogni settimana", l'opzione scelta nella finestra di `Dialoghi.chiediScelta`). L'indice restituito da `chiediScelta` è un dato prodotto dall'impiegato, che il controller usa per decidere quale metodo di servizio chiamare: non è un indicatore passato a un altro modulo per guidarne il comportamento. Allo stesso modo le ricerche hanno un metodo per criterio (`cercaAulePerNome`, `cercaAulaPerCodice`, `cercaAulePerCapienza`, `cercaDocentiPerCognome`, `cercaDocentePerEmail`) invece di un parametro che sceglie il criterio: la scelta la fa il controller, in base al menu "Cerca per". Nei controller il passaggio tra dettaglio e modulo usa due metodi privati, `apriModulo()` e `chiudiModulo()`, invece di un metodo con un parametro `boolean`.

### 7.3 Principi di buona progettazione

#### Singola responsabilità

Ogni classe ha un solo motivo per cambiare.

- `FasciaOraria` cambia solo se cambia la regola del tempo (per esempio fasce che superano la mezzanotte, oggi escluse da A4).
- `CodificaCsv` cambia solo se cambia la sintassi della riga; `ArchivioCsv` solo se cambiano le colonne o l'organizzazione dei file.
- `RegistroDocenti` cambia se cambiano unicità, ricerca o ordinamento dei docenti, non se cambia la regola delle cancellazioni (che sta nella `Segreteria`).
- `Dialoghi` cambia solo se cambia l'aspetto delle finestre di avviso; `FormatoCampi` solo se cambiano i formati di inserimento.
- I controller cambiano solo se cambia la loro schermata.

#### Aperto/chiuso

Le parti più soggette a cambiare sono aperte all'estensione senza modificare il codice che le usa.

- **Formato dell'archivio.** Un formato diverso (JSON, database locale) si aggiunge con una nuova classe che implementa `Archivio`; `Segreteria` e controller restano invariati, e cambia solo la riga di `App` che sceglie l'implementazione.
- **Tipi di attività.** Un nuovo tipo si aggiunge come costante di `TipoAttivita`: la `ComboBox` della finestra di inserimento si popola con `TipoAttivita.values()` e il file salva il nome della costante, quindi né l'interfaccia né l'archivio cambiano.
- **Ordinamenti.** L'ordine dei docenti è un `Comparator` (`ORDINE_ALFABETICO`) e quello delle prenotazioni deriva da `FasciaOraria.compareTo`: le tabelle e i registri li usano senza conoscerne i criteri.

Non abbiamo cercato l'apertura ovunque: un nuovo criterio di ricerca delle aule richiede un nuovo metodo in `RegistroAule` e `GestioneAule` e una voce nel menu "Cerca per". Con i criteri fissati dai requisiti, un meccanismo generico di filtri sarebbe stato codice senza un uso (YAGNI).

#### Sostituzione di Liskov

Nel dominio non c'è ereditarietà tra classi: le relazioni sono associazioni.

- Una prenotazione ricorrente non è una sottoclasse di `Prenotazione`: è una `Prenotazione` con `idSerie` e `fineSerie` valorizzati. Una sottoclasse `OccorrenzaSerie` avrebbe costretto tabelle, filtri, controllo dei conflitti e archivio a distinguere i due tipi con `instanceof`, mentre tutte queste operazioni trattano singole e occorrenze allo stesso modo; l'unica differenza, la possibilità di cancellare la serie, è espressa da `isRicorrente()`.
- I dati storici del docente non sono una sottoclasse "docente storico": sono un secondo oggetto `Docente`, ottenuto con `copia()` e associato con molteplicità 0..1.

Le ereditarietà presenti rispettano il principio: le tre eccezioni controllate estendono `Exception` e `DatiNonValidiException` estende `RuntimeException` senza cambiarne il comportamento. Le realizzazioni di interfacce rispettano i contratti documentati: `ArchivioCsv` e l'archivio finto previsto per i test devono entrambi restituire dati vuoti se l'archivio non esiste e lanciare `ArchivioException` se è danneggiato, così la `Segreteria` funziona allo stesso modo con l'uno o con l'altro.

#### Segregazione delle interfacce

Le tre interfacce della `Segreteria` contano 27 operazioni (7 in `GestioneAule`, 6 in `GestioneDocenti`, 14 in `GestionePrenotazioni`), ma nessun client le usa tutte. Le tre interfacce le dividono per area, e ogni controller dipende solo da quelle che usa:

| Controller | `GestioneAule` | `GestioneDocenti` | `GestionePrenotazioni` |
|---|---|---|---|
| `HomeController` | | | |
| `AuleController` | sì | | sì (stato e giornata dell'aula) |
| `DocentiController` | | sì | sì (prenotazioni da svolgere) |
| `PrenotazioniController` | sì (filtro per aula) | sì (filtro per docente) | sì |
| `NuovaPrenotazioneController` | sì (elenco delle aule) | sì (elenco dei docenti) | sì |

Una modifica a un metodo di `GestioneDocenti` non riguarda `AuleController`, e `DocentiController` non può chiamare per errore `eliminaAula`. Per lo stesso motivo il package `persistenza` vede di `servizi` solo `Archivio`, `DatiArchivio` e `ArchivioException`.

#### Inversione della dipendenza

I moduli di alto livello dipendono da astrazioni, non da dettagli. Il principio è applicato nei punti descritti in 2.3 e 2.4: la `Segreteria` usa `Archivio` e `Clock`, i controller e il `Navigatore` usano le interfacce `Gestione…`, `App` è l'unico punto che collega le astrazioni alle classi concrete.

L'astrazione `Archivio` interrompe la catena di dipendenze controller → logica → file: senza di essa, una modifica al formato CSV potrebbe richiedere di ricompilare e ritestare la logica e, attraverso questa, l'interfaccia grafica.

#### KISS

- I dati stanno in memoria in liste ordinate, scorse in modo lineare. Con le dimensioni di A14 il controllo di una serie di 52 occorrenze su 20.000 prenotazioni richiede circa un milione di confronti tra fasce, un numero che si stima ben al di sotto del secondo richiesto da NF1; strutture indicizzate per data o per aula non sono necessarie.
- L'archivio è riscritto per intero a ogni modifica: niente aggiornamenti parziali dei file, niente registro delle modifiche.
- La serie non è un oggetto: le occorrenze condividono un identificativo, e ED4 non chiede altro.
- Le tabelle si ricaricano dopo ogni operazione invece di osservare i registri.

#### DRY

- La regola della sovrapposizione è scritta solo in `FasciaOraria.siSovrapponeA` ed è usata da `confliggeCon` (FI3.7, FI3.8) e da `isAulaLibera` (FI3.1).
- Le regole di validità dei dati sono scritte solo nei costruttori e nei metodi di modifica delle entità, e valgono sia per i dati inseriti dall'impiegato sia per quelli letti dal file.
- L'inserimento singolo e quello ricorrente usano lo stesso `RegistroPrenotazioni.aggiungi`.
- Le cancellazioni di aule e docenti condividono la stessa logica nella `Segreteria`: il metodo privato `soloFuture` seleziona le prenotazioni future e serve sia alle letture che precedono la conferma (`getPrenotazioniFutureAula`, `getPrenotazioniFutureDocente`, `getOccorrenzeFuture`) sia ai ricontrolli di `eliminaAula`, `eliminaDocente` ed `eliminaOccorrenzeFuture` (3.2).
- La regola "capienza maggiore di zero" è solo in `Aula` (3.4).
- Il controllo dei conflitti usa sempre `Prenotazione.confliggeCon`, sia negli inserimenti sia nel caricamento (`RegistroPrenotazioni.ripristina`).
- I controlli sui testi comuni alle entità (campo obbligatorio senza spazi iniziali e finali, confronto e ricerca senza distinguere maiuscole e minuscole) sono in `Testi`, una classe di supporto del package `modello` visibile solo al package: `Aula`, `Docente` e `Prenotazione` la usano invece di ripetere gli stessi controlli. In `Aula` e `Docente` il costruttore e `modifica` passano dallo stesso metodo privato di verifica.
- Le finestre di avviso sono tutte in `Dialoghi`, le conversioni dei campi tutte in `FormatoCampi`, il quoting CSV tutto in `CodificaCsv`, l'ordine dei docenti tutto in `Docente.ORDINE_ALFABETICO`.
- Le schede Aule e Docenti hanno controller distinti ma la stessa struttura e gli stessi nomi di gestori (`onCerca`, `onNuovo`, `onModifica`, `onConferma`, `onAnnulla`, `onElimina`, `onIndietro`); non abbiamo estratto una superclasse comune perché le parti condivise sono pochi gestori di una riga, mentre campi, tabelle e servizi sono diversi.

#### YAGNI

Abbiamo escluso ciò che i requisiti non chiedono: modifica diretta delle prenotazioni (A6), utenti e autenticazione (A1), accesso concorrente all'archivio (NF14), notifiche ai docenti, pattern Observer, DAO per entità, singleton, gerarchie di entità, filtri generici o combinabili. Ognuna di queste aggiunte avrebbe aumentato classi e dipendenze senza realizzare un requisito. Le funzioni del dettaglio di aule e docenti (stato attuale, giornata dell'aula, prenotazioni da svolgere) non fanno eccezione: sono i requisiti IU11–IU13, e ciascuna è realizzata da un solo metodo di lettura di `GestionePrenotazioni`.

#### Separazione delle preoccupazioni

Ogni preoccupazione ha il suo posto: le regole dei dati nel `modello`, le regole tra più entità e il salvataggio automatico nei `servizi`, il formato del file nella `persistenza`, l'aspetto e il flusso delle schermate nell'`interfaccia` (FXML per la disposizione, controller per gli eventi). Il tempo è una preoccupazione separata, gestita con il `Clock`; la conversione dei testi è separata dalla logica dei controller in `FormatoCampi`.

#### Ortogonalità

Le modifiche in un'area non si propagano nelle altre:

- cambiare il formato dei file tocca solo `persistenza`;
- cambiare la disposizione di una schermata tocca solo il suo FXML e, se cambiano i campi, il suo controller;
- cambiare quali prenotazioni contano come future nelle cancellazioni (A8, A9) tocca solo la `Segreteria`: i controller ricevono le liste già selezionate da `getPrenotazioniFutureAula`, `getPrenotazioniFutureDocente` e `getOccorrenzeFuture`.

Il limite è l'aggiunta di un dato a un'entità: un nuovo attributo dell'aula richiede di modificare `Aula`, le colonne di `ArchivioCsv` e la scheda Aule. È inevitabile, perché il dato attraversa per natura tutti gli strati.

#### Minima sorpresa

- I nomi di classi e metodi usano il vocabolario dei requisiti e del glossario: `FasciaOraria`, `Prenotazione`, `isFutura`, `occorrenzeDellaSerie`, `eliminaOccorrenzeFuture`.
- I metodi booleani iniziano con `is`, `ha` o un verbo di domanda (`siSovrapponeA`, `confliggeCon`, `contiene`).
- Le operazioni con più modifiche sono "tutto o niente": `Aula.modifica` e `Docente.modifica` non cambiano nulla se un dato non è valido, `RegistroPrenotazioni.aggiungi` non inserisce nulla se c'è un conflitto, `eliminaAula` non rimuove nulla se ci sono prenotazioni future.
- I confronti di codici, e-mail e nomi non distinguono maiuscole e minuscole ovunque, come stabilito da A3, FI1.2 e FI2.2; codici ed e-mail sono confrontati senza gli spazi iniziali e finali.
- `getDocente()` e `getDatiDocente()` sono due metodi diversi con significati diversi (docente responsabile in elenco, dati da mostrare); la differenza è documentata in entrambi e i controller usano sempre `getDatiDocente()` per la visualizzazione.
- Nell'interfaccia ogni scheda ha la stessa intestazione e la stessa posizione dei pulsanti, e "Conferma"/"Annulla" hanno lo stesso significato in tutti i moduli.
- Nella scheda Prenotazioni c'è un solo pulsante "Elimina", come in UC17: la domanda tra la sola occorrenza e tutte le occorrenze future compare solo per le prenotazioni ricorrenti. Le cancellazioni di aule e docenti seguono l'ordine dei casi d'uso (3.2).

#### Robustezza

- Le entità rifiutano i dati non validi nei costruttori: nessuna aula, docente, fascia o prenotazione che viola le proprie invarianti entra nel sistema, nemmeno da un file modificato a mano. Anche l'assenza di sovrapposizioni tra prenotazioni è verificata sia negli inserimenti sia al caricamento (3.2).
- Le operazioni composte sono atomiche in memoria (tutto o niente, vedi sopra).
- Un archivio danneggiato non viene corretto né sovrascritto senza conferma (FI4.4). Un salvataggio fallito non perde la modifica in memoria, è segnalato e viene ripetuto dal salvataggio successivo o alla chiusura della finestra (FI4.5). Il salvataggio passa per file temporanei e per il marcatore `salvataggio.pronto`, così un'interruzione lascia sempre un archivio completo e coerente (NF4); i resti di un salvataggio fallito sono sistemati all'inizio del caricamento o del salvataggio successivo.
- I controller catturano tutte le eccezioni previste e le mostrano con un messaggio comprensibile: l'impiegato non vede mai uno stack trace.
- Le precondizioni che l'interfaccia garantisce (per esempio `occorrenza.isRicorrente()` per `eliminaOccorrenzeFuture`) sono documentate con `@pre` e rispettate dall'interfaccia, che offre la cancellazione delle occorrenze future solo per le prenotazioni ricorrenti.
- Le regole che l'interfaccia anticipa per seguire i casi d'uso restano garantite dalla logica (3.2).

### 7.4 Alternative valutate e scartate

| Alternativa | Motivo per cui è stata scartata |
|---|---|
| **Serializzazione binaria** degli oggetti (`ObjectOutputStream`) invece del CSV | Il formato dipende dalla struttura delle classi: aggiungere un campo renderebbe illeggibili gli archivi esistenti. Le classi del modello dovrebbero implementare `Serializable`, legando il dominio alla persistenza. Il file non sarebbe leggibile né correggibile a mano, mentre i CSV si aprono con un foglio di calcolo e i messaggi di errore indicano file e riga. |
| **Un solo file CSV** con una colonna che indica il tipo di riga | Righe con numero di colonne diverso nello stesso file, intestazione non significativa, impossibilità di aprirlo utilmente con un foglio di calcolo. Tre file rispecchiano le tre entità, ciascuno con la sua intestazione. L'unico vantaggio, la scrittura dell'intero archivio in un solo spostamento, si ottiene anche con tre file grazie al marcatore `salvataggio.pronto` (6.6). |
| **Database locale** (per esempio SQLite) | Aggiunge una dipendenza esterna e uno strato di mappatura per una quantità di dati (A14) che sta comodamente in memoria. NF11 chiede un file locale, e il CSV è sufficiente. |
| **Controller unico** per tutta l'applicazione | Una classe con i campi e i gestori di tutte le schermate avrebbe coesione logica o coincidentale, dipenderebbe da tutte e tre le interfacce di servizio e cambierebbe a ogni modifica di qualunque schermata. |
| **Docente immutabile**, sostituito da un nuovo oggetto a ogni modifica | Le prenotazioni future dovrebbero passare al nuovo oggetto: dato che `Prenotazione` è immutabile (A6), bisognerebbe ricrearle e sostituirle nel registro, con il rischio di perdere riferimenti e di spezzare le serie. Con il docente modificabile le prenotazioni future si aggiornano da sole e solo quelle passate ricevono una copia (3.1). |
| **Copia dei dati del docente in ogni prenotazione** fin dall'inserimento | Le prenotazioni future dovrebbero essere aggiornate una per una a ogni modifica del docente (FI2.11), duplicando i dati e la logica di aggiornamento. La copia pigra (`congelaDatiDocente`) duplica i dati solo per le prenotazioni passate, e solo quando serve. |
| **Classe `Serie`** con la lista delle occorrenze | Una singola occorrenza può essere cancellata (FI3.13), quindi la serie avrebbe buchi da gestire; la serie dovrebbe essere salvata e ricollegata come quarta entità. ED4 chiede solo di riconoscere le occorrenze della stessa serie e la data di termine, e `idSerie` con `fineSerie` bastano. |
| **Pattern Observer** (registri osservabili, `ObservableList` collegate alle tabelle) | Legherebbe i servizi a JavaFX oppure richiederebbe un meccanismo di notifica scritto da noi. Con un solo utente (NF14) e una schermata visibile alla volta non c'è nessuna vista da tenere sincronizzata: ricaricare la tabella dopo ogni operazione è sufficiente e più semplice da testare. |
| **DAO per entità** (`AulaDao`, `DocenteDao`, `PrenotazioneDao`) | I DAO servono quando ogni entità si legge e si scrive separatamente. Qui l'archivio si carica e si salva per intero, e le prenotazioni non si possono leggere senza aule e docenti: un'unica interfaccia `Archivio` con `DatiArchivio` descrive meglio il problema. |
| **Registro generico** `Registro<T>` da cui derivano i tre registri | Le parti comuni sarebbero solo l'aggiunta e la rimozione da una lista. Chiave (codice immutabile o e-mail modificabile), ricerca, ordinamento e controlli (unicità o conflitti) sono diversi in ogni registro: una superclasse avrebbe aggiunto ereditarietà senza eliminare codice. |
| **Ricerca con una sola barra** che prova tutti i criteri sullo stesso testo | Più veloce da usare, ma diversa da UC5 e UC10, dove l'impiegato sceglie il criterio, e ambigua per la capienza (un numero potrebbe essere anche parte di un nome o di un codice). Con il menu "Cerca per" ogni criterio ha un metodo di servizio e il messaggio d'errore è sempre quello del criterio scelto. |
| **Interfacce di sola lettura** per le entità date all'interfaccia grafica | Impedirebbero a un controller di chiamare `Aula.modifica` aggirando la `Segreteria` e quindi il salvataggio. Avrebbero però raddoppiato i tipi del modello. La regola "i controller usano solo i getter delle entità" è semplice da verificare nella revisione del codice, e le operazioni di modifica passano tutte dalle interfacce `Gestione…`. |
| **Navigazione a schede** (`TabPane`) | IU1 cita le schede come esempio. Abbiamo tenuto la navigazione delle bozze: è la finestra principale, con la schermata iniziale, a offrire le tre sezioni, ciascuna a un clic, e ogni sezione occupa poi tutta la finestra, utile per l'elenco e il dettaglio affiancati. |

## 8. Design di dettaglio

### 8.1 Scheletri delle classi

Per ogni classe dei diagrammi esiste uno scheletro Java nel package corrispondente, sotto `src/main/java/it/unisa/diem/softeng/gruppo4/`:

| Package | Classi |
|---|---|
| `modello` | `TipoAttivita`, `DatiNonValidiException`, `Aula`, `Docente`, `FasciaOraria`, `Prenotazione` |
| `servizi` | `GestioneAule`, `GestioneDocenti`, `GestionePrenotazioni`, `Segreteria`, `RegistroAule`, `RegistroDocenti`, `RegistroPrenotazioni`, `Archivio`, `DatiArchivio`, `SovrapposizioneException`, `OperazioneNonConsentitaException`, `ArchivioException` |
| `persistenza` | `ArchivioCsv`, `CodificaCsv` |
| `interfaccia` | `Navigatore`, `HomeController`, `AuleController`, `DocentiController`, `PrenotazioniController`, `NuovaPrenotazioneController`, `Dialoghi`, `FormatoCampi` |
| radice | `App` (sostituisce la versione iniziale; il file `MainView.fxml` viene eliminato e al suo posto ci sarà `Home.fxml`) |

I file FXML delle schermate (`Home.fxml`, `Aule.fxml`, `Docenti.fxml`, `Prenotazioni.fxml`, `NuovaPrenotazione.fxml`) stanno in `src/main/resources/it/unisa/diem/softeng/gruppo4/interfaccia/`, nello stesso package del `Navigatore` che li carica, insieme al foglio di stile `stile.css` che il `Navigatore` applica a ogni scena: colori, caratteri e stati (aula libera o occupata) sono definiti in un solo punto.

Gli scheletri contengono i campi, i costruttori e tutti i metodi pubblici con le firme dei diagrammi delle classi, i principali metodi privati (per esempio `ArchivioCsv.completaSalvataggioInterrotto()` e i metodi di lettura e scrittura di `ArchivioCsv`, `App.onRichiestaChiusura`) e la documentazione Doxygen completa. Negli scheletri i corpi dei metodi lanciavano `UnsupportedOperationException("Da implementare")`; nella fase di implementazione sono stati scritti, insieme ai test JUnit in `src/test/java` (NF10). Gli scheletri sono scritti per Java 8 e JavaFX 8 (NF7).

### 8.2 Contratti

Ogni elemento pubblico è documentato con i comandi Doxygen (NF9):

| Comando | Uso |
|---|---|
| `@brief` | Descrizione in una riga della classe o del metodo |
| `@param[in]` | Significato e vincoli di ogni parametro |
| `@return` | Valore restituito, compreso l'ordinamento delle liste |
| `@throws` | Ogni eccezione, controllata o no, con la condizione che la provoca e il campo indicato |
| `@pre` | Condizione che il chiamante deve garantire |
| `@post` | Effetto garantito al termine, compreso il caso di eccezione ("tutto o niente") |
| `@invariant` | Proprietà sempre vera per gli oggetti della classe |
| `@see` | Rimando alle classi o ai metodi collegati |

Invarianti principali:

| Classe | Invariante |
|---|---|
| `Aula` | Codice, nome, edificio non nulli né vuoti; capienza > 0; il codice non cambia mai |
| `Docente` | Nome e cognome non vuoti; e-mail valida secondo A13 |
| `FasciaOraria` | Data, inizio e fine non nulli; fine successiva a inizio nello stesso giorno |
| `Prenotazione` | Aula, docente, tipo, fascia non nulli; denominazione non vuota; `idSerie` e `fineSerie` entrambi nulli o entrambi presenti; `fineSerie` non precede la data della fascia |
| `RegistroAule` | Nessuna coppia di aule con lo stesso codice, senza distinguere maiuscole e minuscole |
| `RegistroDocenti` | Nessuna coppia di docenti con la stessa e-mail, senza distinguere maiuscole e minuscole |
| `RegistroPrenotazioni` | Nessuna coppia di prenotazioni in conflitto secondo `confliggeCon` |
| `DatiArchivio` | Le tre liste non sono nulle e non cambiano dopo la creazione |
| `Segreteria` | Ogni prenotazione fa riferimento a un'aula e a un docente presenti nei registri |

Contratti dei metodi con le regole più importanti:

| Metodo | Precondizione | Postcondizione |
|---|---|---|
| `Aula.modifica(nome, edificio, piano, capienza)` | — | Se lancia `DatiNonValidiException` l'aula non è cambiata; altrimenti ha i nuovi dati e lo stesso codice |
| `Prenotazione.congelaDatiDocente()` | — | `getDatiDocente()` restituisce dati che non cambiano più con le modifiche successive al docente |
| `RegistroPrenotazioni.aggiungi(nuove)` | `nuove` non nulla, senza conflitti interni | Se lancia `SovrapposizioneException` l'elenco non è modificato; altrimenti contiene tutte le nuove prenotazioni |
| `RegistroPrenotazioni.ripristina(prenotazioni)` | `prenotazioni` non nulla | Se lancia `SovrapposizioneException` (due prenotazioni in conflitto) l'elenco non è modificato; altrimenti contiene esattamente le prenotazioni indicate |
| `Segreteria.inserisciPrenotazioneRicorrente(...)` | — | Se lancia `DatiNonValidiException` o `SovrapposizioneException` non è inserita nessuna occorrenza (FI3.9) |
| `Segreteria.modificaDocente(docente, email, nome, cognome)` | `docente` presente nel registro | Se lancia `DatiNonValidiException` nulla è cambiato, nemmeno i dati storici delle prenotazioni; altrimenti il docente ha i nuovi dati e le prenotazioni non future conservano quelli precedenti |
| `Segreteria.eliminaAula(aula)` | `aula` presente nel registro | Se lancia `OperazioneNonConsentitaException` nulla è cambiato; altrimenti l'aula e le sue prenotazioni passate o in corso non ci sono più |
| `Segreteria.carica()` | — | Se lancia `ArchivioException` (archivio illeggibile o con prenotazioni sovrapposte) i tre registri sono vuoti; altrimenti contengono i dati dell'archivio |
| `Segreteria.salva()` | — | Se riesce `haModificheNonSalvate()` restituisce `false`; se lancia `ArchivioException` i dati in memoria non cambiano e `haModificheNonSalvate()` restituisce `true` |
| `Segreteria.getPrenotazioniFutureAula(aula)` | — | Restituisce, ordinate, le prenotazioni dell'aula che iniziano dopo l'istante dell'orologio; lista vuota se non ce ne sono; nessun dato modificato (analogo `getPrenotazioniFutureDocente`) |
| `Segreteria.getOccorrenzeFuture(occorrenza)` | — | Restituisce, ordinate per data, le occorrenze della serie che iniziano dopo l'istante dell'orologio; lista vuota se non ce ne sono o se `occorrenza` non è ricorrente; nessun dato modificato |
| `Segreteria.eliminaOccorrenzeFuture(occorrenza)` | `occorrenza.isRicorrente()` | Nessuna occorrenza futura della serie è nel registro; le passate sono invariate (A9) |
| `ArchivioCsv.salva(dati)` | `dati` non nullo | Prima completa un eventuale salvataggio interrotto; se non lancia l'eccezione i file contengono esattamente `dati`; se l'errore avviene prima del marcatore i file definitivi sono quelli precedenti |
| `ArchivioCsv.carica()` | — | I file definitivi cambiano solo per completare un salvataggio interrotto; un archivio danneggiato non viene riscritto |

Esempio di documentazione, dallo scheletro di `RegistroPrenotazioni`:

```java
/**
 * @brief Aggiunge un insieme di prenotazioni, tutte o nessuna (FI3.9, A5).
 *
 * Per una prenotazione singola la lista contiene un solo elemento, per una
 * serie tutte le occorrenze.
 *
 * @param[in] nuove Le prenotazioni da aggiungere.
 * @throws SovrapposizioneException Se anche una sola prenotazione confligge con
 *         una prenotazione esistente; l'eccezione contiene tutti i conflitti trovati.
 * @pre nuove non è null e le sue prenotazioni non sono in conflitto tra loro.
 * @post Se l'eccezione viene lanciata l'elenco non è modificato; altrimenti
 *       contiene tutte le nuove prenotazioni.
 */
public void aggiungi(List<Prenotazione> nuove) throws SovrapposizioneException {
    throw new UnsupportedOperationException("Da implementare");
}
```

I contratti faranno da specifica per i test: ogni `@post` e ogni `@throws` dovrà corrispondere ad almeno un caso di test JUnit nella fase di implementazione (per esempio, per `aggiungi` andranno previsti: lista senza conflitti, conflitto per aula, conflitto per docente, serie con un solo conflitto all'ultima occorrenza, fasce adiacenti 9–11 e 11–13 che non sono in conflitto per A4).

### 8.3 Generazione della documentazione

Il file `Doxyfile` nella radice del repository configura Doxygen: sorgenti in `src/main/java` letti ricorsivamente, ottimizzazione per Java, lingua italiana, solo elementi documentati e non privati (`EXTRACT_ALL = NO`, `EXTRACT_PRIVATE = NO`), avvisi per gli elementi o i parametri non documentati, uscita HTML. Dalla radice del repository:

```
doxygen Doxyfile
```

La documentazione viene generata in `docs/doxygen/html`; la pagina iniziale è `docs/doxygen/html/index.html`. Gli avvisi di Doxygen su elementi non documentati segnalano le parti dell'interfaccia pubblica ancora prive di contratto.

## 9. Tracciabilità

La tabella completa la colonna "Componenti" della matrice di tracciabilità del documento dei requisiti e copre tutti i business flow, i requisiti funzionali, le esigenze di dati, i requisiti di interfaccia (compresi IU11–IU13) e i requisiti non funzionali. Per brevità `S` indica la `Segreteria`, `RA`, `RD`, `RP` i tre registri; i metodi della `Segreteria` sono quelli delle interfacce `GestioneAule`, `GestioneDocenti`, `GestionePrenotazioni`. La colonna "Diagrammi" rimanda ai diagrammi di sequenza (Sq) e ai wireframe (W).

| Requisito | Classi e metodi | Diagrammi |
|---|---|---|
| BF1 | `GestioneAule`, `GestioneDocenti` (FI1.x, FI2.x); `AuleController`, `DocentiController` | Sq3, Sq4, W2, W3 |
| BF2 | `S.cercaAuleDisponibili`, `S.inserisciPrenotazione`, `RP.aggiungi`; `PrenotazioniController.onCercaDisponibili`, `onPrenotaAulaDisponibile`, `NuovaPrenotazioneController.onConferma` | Sq2, W4, W5 |
| BF3 | `S.inserisciPrenotazioneRicorrente`, `FasciaOraria.spostaDiSettimane`, `RP.aggiungi` | Sq1, W5 |
| BF4 | `S.getPrenotazioniAula`, `S.getPrenotazioniDocente`, `RP.perAula`, `RP.perDocente`; `PrenotazioniController.onFiltro` | W4 |
| BF5 | `S.eliminaPrenotazione`, `S.getOccorrenzeFuture`, `S.eliminaOccorrenzeFuture`; `PrenotazioniController.onElimina` | Sq5, W4 |
| BF6 | `Segreteria.salva`, `Archivio`, `ArchivioCsv.salva`, `ArchivioCsv.carica`, `App` | Sq6, Sq7 |
| FI1.1 | `S.inserisciAula`, `Aula(codice, nome, edificio, piano, capienza)`, `RA.aggiungi`; `AuleController.onNuovo`, `onConferma` | Sq7, W2 |
| FI1.2 | `RA.aggiungi` (codice ripulito duplicato, campo "Codice"), `Aula.haCodice` | W2 |
| FI1.3 | Costruttore e `Aula.modifica` (invarianti, capienza maggiore di zero), `FormatoCampi.leggiIntero` (piano e capienza), `DatiNonValidiException` | W2 |
| FI1.4 | `S.modificaAula`, `Aula.modifica` (codice escluso); `AuleController.onModifica` | W2 |
| FI1.5 | `S.eliminaAula`, `RA.rimuovi`; `AuleController.onElimina`, `Dialoghi.chiediConferma` | Sq4, W2 |
| FI1.6 | `S.getPrenotazioniFutureAula` (verifica prima della conferma), `S.eliminaAula` (ricontrollo), `RP.perAula`, `Prenotazione.isFutura`, `OperazioneNonConsentitaException`; `AuleController.onElimina`, `Dialoghi.mostraPrenotazioni` | Sq4, W2, W3 |
| FI1.7 | `S.eliminaAula`, `RP.rimuoviTutte` (prenotazioni passate o in corso) | Sq4 |
| FI1.8 | `S.getAule`, `RA.getAule` (ordine per codice); `AuleController.initialize`, `onMostraTutti` | W2 |
| FI1.9 | `S.cercaAulePerNome`, `RA.cercaPerNome`, `Aula.nomeContiene`; `AuleController.onCerca` (criterio "Nome") | W2 |
| FI1.10 | `S.cercaAulaPerCodice`, `RA.cercaPerCodice`, `Aula.haCodice`; `AuleController.onCerca` (criterio "Codice") | W2 |
| FI1.11 | `S.cercaAulePerCapienza`, `RA.cercaPerCapienzaMinima`, `FormatoCampi.leggiInteroPositivo`; `AuleController.onCerca` (criterio "Capienza minima") | W2 |
| FI1.12 | Associazione `Prenotazione` → `Aula` per riferimento, `Aula.modifica` | — |
| FI2.1 | `S.inserisciDocente`, `Docente(email, nome, cognome)`, `RD.aggiungi`; `DocentiController.onNuovo`, `onConferma` | W3 |
| FI2.2 | `RD.aggiungi`, `RD.verificaEmailDisponibile` (e-mail ripulita), `Docente.haEmail` | Sq3, W3 |
| FI2.3 | Costruttore e `Docente.modifica`, `Docente.isEmailValida`; docente temporaneo in `S.modificaDocente` | Sq3, W3 |
| FI2.4 | `S.modificaDocente`, `Docente.modifica`; `DocentiController.onModifica` | Sq3, W3 |
| FI2.5 | `S.eliminaDocente`, `RD.rimuovi`; `DocentiController.onElimina`, `Dialoghi.chiediConferma` | W3 |
| FI2.6 | `S.getPrenotazioniFutureDocente` (verifica prima della conferma), `S.eliminaDocente` (ricontrollo), `RP.perDocente`, `Prenotazione.isFutura`, `OperazioneNonConsentitaException`; `DocentiController.onElimina`, `Dialoghi.mostraPrenotazioni` | W3 (schema di Sq4) |
| FI2.7 | `S.eliminaDocente`, `RP.rimuoviTutte` (prenotazioni passate o in corso) | schema di Sq4 |
| FI2.8 | `S.getDocenti`, `RD.getDocenti`, `Docente.ORDINE_ALFABETICO`; `DocentiController.initialize`, `onMostraTutti` | W3 |
| FI2.9 | `S.cercaDocentiPerCognome`, `RD.cercaPerCognome`, `Docente.cognomeContiene`; `DocentiController.onCerca` (criterio "Cognome") | W3 |
| FI2.10 | `S.cercaDocentePerEmail`, `RD.cercaPerEmail`, `Docente.haEmail`; `DocentiController.onCerca` (criterio "E-mail") | W3 |
| FI2.11 | `S.modificaDocente`, `Prenotazione.congelaDatiDocente`, `Prenotazione.getDatiDocente`, `Docente.copia` | Sq3 |
| FI3.1 | `S.cercaAuleDisponibili`, `RA.cercaPerCapienzaMinima`, `RP.isAulaLibera`, `FasciaOraria.siSovrapponeA`; `PrenotazioniController.onCercaDisponibili`, `FormatoCampi.leggiInteroPositivo` (capienza minima) | Sq2, W4 |
| FI3.2 | `S.inserisciPrenotazione`, `Prenotazione(aula, docente, tipo, denominazione, fascia)`; `NuovaPrenotazioneController.onConferma` | W5 |
| FI3.3 | `S.inserisciPrenotazioneRicorrente`, `FasciaOraria.spostaDiSettimane`, costruttore di `Prenotazione` con `idSerie` e `fineSerie`; `NuovaPrenotazioneController.onRicorrenteCambiata` | Sq1, W5 |
| FI3.4 | Costruttori di `FasciaOraria` e `Prenotazione`, `FormatoCampi.leggiOra` | Sq1, Sq2, W5 |
| FI3.5 | `S.inserisciPrenotazione`, `S.inserisciPrenotazioneRicorrente` (inizio non successivo all'istante del `Clock`) | Sq1 |
| FI3.6 | `S.inserisciPrenotazioneRicorrente` (data di termine mancante o precedente, campo "Ripeti fino al") | Sq1 |
| FI3.7 | `RP.aggiungi`, `RP.trovaConflitti`, `Prenotazione.confliggeCon` (stessa aula), `FasciaOraria.siSovrapponeA`, `SovrapposizioneException` | Sq1, W5 |
| FI3.8 | `RP.aggiungi`, `RP.trovaConflitti`, `Prenotazione.confliggeCon` (stesso docente) | Sq1, W5 |
| FI3.9 | `RP.aggiungi` (tutto o niente), `S.inserisciPrenotazioneRicorrente` | Sq1, W5 |
| FI3.10 | `S.getPrenotazioni`, `RP.getPrenotazioni`, `FasciaOraria.compareTo` | W4 |
| FI3.11 | `S.getPrenotazioniAula`, `RP.perAula`; `PrenotazioniController.onFiltro` (filtro "Aula") | W4 |
| FI3.12 | `S.getPrenotazioniDocente`, `RP.perDocente`; `PrenotazioniController.onFiltro` (filtro "Docente") | W4 |
| FI3.13 | `S.eliminaPrenotazione`, `RP.rimuovi`; `PrenotazioniController.onElimina`, `Dialoghi.chiediScelta` ("Solo questa occorrenza"), `Dialoghi.chiediConferma` | Sq5, W4 |
| FI3.14 | `S.getOccorrenzeFuture`, `S.eliminaOccorrenzeFuture`, `RP.occorrenzeDellaSerie`, `Prenotazione.isFutura`, `RP.rimuoviTutte`; `PrenotazioniController.onElimina`, `Dialoghi.chiediScelta` ("Tutte le occorrenze future"), `Dialoghi.mostraInformazione` (nessuna occorrenza futura) | Sq5, W4 |
| FI4.1 | `Segreteria.salva` chiamato da ogni operazione di modifica, `Archivio.salva`, `ArchivioCsv.salva` | Sq1, Sq3, Sq4, Sq5, Sq7 |
| FI4.2 | `S.carica`, `Archivio.carica`, `ArchivioCsv.carica`, `ripristina` dei tre registri, `App.start` | Sq6 |
| FI4.3 | `ArchivioCsv.carica` (nessun file: `DatiArchivio.vuoto()`; i file sono creati da `ArchivioCsv.salva`) | Sq6 |
| FI4.4 | `ArchivioCsv.carica` (`ArchivioException` con file e riga, casi di 6.5), `RP.ripristina` (`SovrapposizioneException`) convertita da `S.carica`, `App.start` con `Dialoghi.chiediConferma` | Sq6 |
| FI4.5 | `ArchivioCsv.salva` (`ArchivioException`), `Segreteria.haModificheNonSalvate`, controller con `Dialoghi.mostraSalvataggioNonRiuscito`, `NuovaPrenotazioneController.onConferma`, `App` alla chiusura | Sq1, Sq7 |
| ED1 | `Aula` (campi `codice`, `nome`, `edificio`, `piano`, `capienza`), `RA`; `aule.csv` | — |
| ED2 | `Docente` (campi `email`, `nome`, `cognome`), `RD`; `docenti.csv` | — |
| ED3 | `Prenotazione` (`aula`, `docente`, `tipo`, `denominazione`, `fascia`), `FasciaOraria`; `prenotazioni.csv` | — |
| ED4 | `Prenotazione.getIdSerie`, `getFineSerie`, `isRicorrente`, `appartieneAllaSerie`; colonne `idSerie` e `fineSerie` | Sq1, Sq5 |
| ED5 | `TipoAttivita` | W5 |
| ED6 | `RP` conserva le prenotazioni passate; rimozione solo in `S.eliminaAula`, `S.eliminaDocente`, `S.eliminaPrenotazione` | Sq4, Sq5 |
| IU1 | `HomeController` (schermata iniziale, finestra principale), `Navigatore.mostraHome`, `mostraAule`, `mostraDocenti`, `mostraPrenotazioni` | W1 |
| IU2 | `TableView` nei controller delle schede, con una colonna per dato (anche tipo e attività separati nella giornata dell'aula e nelle prenotazioni da svolgere, piano nelle aule disponibili) | W2, W3, W4 |
| IU3 | `DatiNonValidiException.getCampo`, `getMessage`; `FormatoCampi` (`leggiTesto`, `leggiIntero`, `leggiInteroPositivo`, `leggiOra`); `Dialoghi.mostraDatiNonValidi` | Sq1, Sq2, Sq3 |
| IU4 | `SovrapposizioneException.getConflitti`, `Prenotazione.toString`; `Dialoghi.mostraPrenotazioni` | Sq1, W5 |
| IU5 | `Dialoghi.chiediConferma`, `Dialoghi.chiediScelta`; `S.getOccorrenzeFuture`, `S.getPrenotazioniFutureAula`, `S.getPrenotazioniFutureDocente` | Sq4, Sq5, W3, W4 |
| IU6 | `ComboBox` di `NuovaPrenotazioneController`, `S.getAule`, `S.getDocenti`, `Aula.toString`, `Docente.toString` | W5 |
| IU7 | `DatePicker`; `FormatoCampi.leggiOra`, `FormatoCampi.leggiData`, `FormatoCampi.formattaData`, `FormatoCampi.formattaOra` | W4, W5 |
| IU8 | `Prenotazione.isRicorrente` (colonna "Serie" della scheda Prenotazioni e delle prenotazioni da svolgere del docente) | W3, W4 |
| IU9 | `PrenotazioniController.onPrenotaAulaDisponibile`, `Navigatore.apriNuovaPrenotazione`, `NuovaPrenotazioneController.precompila` | W4, W5 |
| IU10 | Ordinamento per colonna delle `TableView` | W2, W3, W4 |
| IU11 | `S.isAulaOccupataOra`, `FasciaOraria.contiene`; indicatore di `AuleController` | W2 |
| IU12 | `S.getPrenotazioniAulaNelGiorno`; `AuleController.onGiornoPrecedente`, `onGiornoSuccessivo` | W2 |
| IU13 | `S.getPrenotazioniDaSvolgere`, `Prenotazione.isConclusa`; tabella "Prenotazioni da svolgere" di `DocentiController` | W3 |
| NF1 | Liste in memoria scorse linearmente (7.3, KISS); `RP.aggiungi`, `RP.isAulaLibera` | Sq1, Sq2 |
| NF2 | Lettura lineare dei tre file in `ArchivioCsv.carica`; controllo delle sovrapposizioni in `RP.ripristina` con ordinamento, O(n log n) | Sq6 |
| NF3 | `Segreteria.salva` prima del ritorno all'interfaccia, `ArchivioCsv.salva` | Sq7 |
| NF4 | `ArchivioCsv.salva` (file `*.csv.tmp`, marcatore `salvataggio.pronto`, `Files.move` con `ATOMIC_MOVE`), `completaSalvataggioInterrotto` all'inizio di `ArchivioCsv.carica` e di `ArchivioCsv.salva` | Sq6, Sq7 |
| NF5 | Schermata iniziale con le tre sezioni a un clic, funzioni di ogni sezione a uno o due clic | W1–W5 |
| NF6 | Testi delle finestre (`Dialoghi`), messaggi di `DatiNonValidiException`, etichette di `TipoAttivita`, FXML | W1–W5 |
| NF7 | Package `interfaccia` (JavaFX 8), resto del codice in Java 8 | — |
| NF8 | Struttura Maven: `src/main/java`, `src/test/java`, `pom.xml` | — |
| NF9 | Documentazione Doxygen di tutte le classi, `Doxyfile` (sezione 8) | — |
| NF10 | `Archivio` sostituibile con un archivio finto, `Clock` iniettato, `FormatoCampi` e `CodificaCsv` senza dipendenze da JavaFX o file | — |
| NF11 | `Archivio`, `ArchivioCsv` (tre file nella cartella `App.CARTELLA_ARCHIVIO`) | Sq6, Sq7 |
| NF12 | Solo Java e JavaFX; percorsi costruiti con `java.nio.file.Path` a partire dalla home dell'utente; file in UTF-8 | — |
| NF13 | Sorgenti, diagrammi e documenti nel repository Git (cartelle `src`, `diagrammi`, `docs`) | — |
| NF14 | Un solo utente: nessun blocco dell'archivio né aggiornamento delle viste da altri processi (7.4, Observer) | — |
