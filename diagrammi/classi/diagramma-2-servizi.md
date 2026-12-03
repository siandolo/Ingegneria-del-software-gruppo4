# Diagramma 2 – Package servizi

![Diagramma delle classi del package servizi](diagramma-2-servizi.png)

Sorgente: [`diagramma-2-servizi.puml`](diagramma-2-servizi.puml)

## Elementi rappresentati

| Elemento | Tipo | Descrizione |
|---|---|---|
| `GestioneAule` | Interfaccia | Operazioni sulle aule usate dall'interfaccia grafica (FI1.x) |
| `GestioneDocenti` | Interfaccia | Operazioni sui docenti (FI2.x) |
| `GestionePrenotazioni` | Interfaccia | Ricerca delle aule libere, inserimento, consultazione e cancellazione delle prenotazioni (FI3.x); offre anche le letture che precedono una conferma: occorrenze future di una serie (`getOccorrenzeFuture`, UC18) e prenotazioni future di un'aula o di un docente (`getPrenotazioniFutureAula`, `getPrenotazioniFutureDocente`, UC3/UC8 passo 2) |
| `Segreteria` | Classe (facciata) | Realizza le tre interfacce, coordina i registri, applica le regole che coinvolgono più entità o il tempo e salva dopo ogni modifica |
| `RegistroAule`, `RegistroDocenti` | Classi | Elenchi in memoria con controllo di unicità di codice ed e-mail, una ricerca per ciascun criterio (`cercaPerNome`, `cercaPerCodice`, `cercaPerCapienzaMinima`; `cercaPerCognome`, `cercaPerEmail`) e ordinamenti |
| `RegistroPrenotazioni` | Classe | Elenco delle prenotazioni; inserimento tutto o niente con controllo dei conflitti |
| `Archivio` | Interfaccia | Astrazione dell'archivio permanente: `carica()` e `salva(dati)` (FI4.x) |
| `DatiArchivio` | Classe (immutabile) | Contenitore delle tre liste scambiate con l'archivio |
| `SovrapposizioneException`, `OperazioneNonConsentitaException`, `ArchivioException` | Eccezioni controllate | Conflitti di prenotazione, cancellazioni vietate (A8), errori di lettura o scrittura dell'archivio; estendono `java.lang.Exception`, mostrata in grigio |
| Realizzazione (`..|>`) | Relazione | `Segreteria` realizza le tre interfacce per ruolo |
| Composizione | Relazione | La segreteria possiede i tre registri, creati con lei |
| Associazione `-archivio` | Relazione | La segreteria usa un archivio ricevuto nel costruttore |

## Commento

Le eccezioni dichiarate dai metodi sono scritte tra parentesi graffe dopo la firma (`{throws …}`). In `Segreteria` non sono ripetuti i metodi delle tre interfacce, che la classe realizza tutti. Il diagramma mostra solo ciò che aggiunge: costruttore, `carica()`, l'orologio, il metodo privato `soloFuture` (la selezione delle prenotazioni future comune alle cancellazioni) e i due metodi usati solo da `App` alla chiusura, `haModificheNonSalvate()` e `salva()`, che non sono nelle interfacce per ruolo perché nessun controller li usa. I tipi del modello (`Aula`, `Prenotazione`…) compaiono solo nelle firme per non appesantire il disegno; le relazioni con il modello sono nel diagramma 5.

**Segregazione delle interfacce.** Invece di un'unica interfaccia con 27 operazioni, la segreteria offre tre interfacce piccole, una per ciascuna sezione dell'applicazione. Ogni controller dipende solo da quelle che usa: la scheda Docenti, ad esempio, non vede i metodi per inserire aule. Una modifica a un'interfaccia riguarda quindi solo i controller che la usano.

**Responsabilità e coesione.** I tre registri hanno coesione **funzionale**: ognuno gestisce un solo elenco e le regole che riguardano solo quell'elenco (codici ed e-mail univoci, ordinamenti, conflitti tra prenotazioni). `RegistroPrenotazioni.aggiungi` riceve una lista e la inserisce per intero oppure lancia `SovrapposizioneException` con tutti i conflitti senza toccare l'elenco: così la stessa operazione vale per la prenotazione singola (lista di un elemento) e per la serie (FI3.9), senza duplicare codice (DRY). Anche `ripristina` controlla i conflitti: al caricamento lancia `SovrapposizioneException` se l'archivio contiene prenotazioni sovrapposte, e la `Segreteria` la trasforma in `ArchivioException` (FI4.4). `Segreteria` ha coesione **comunicazionale**: i suoi metodi lavorano sugli stessi dati (i tre registri e l'archivio) e contengono solo le regole che coinvolgono più registri o il tempo, come il divieto di cancellare un'aula con prenotazioni future (A8), il congelamento dei dati storici prima di modificare un docente (A7) e la generazione delle occorrenze di una serie (A5). Dopo ogni modifica chiama `salva()`, che costruisce un `DatiArchivio` e lo passa all'archivio (FI4.1): il salvataggio automatico sta in un solo punto. Se il salvataggio fallisce la modifica resta in memoria e il campo `modificheNonSalvate` lo ricorda; il salvataggio successivo, dopo un'altra modifica o alla chiusura, riscrive l'intero archivio.

**Inversione della dipendenza e tempo iniettato.** La segreteria riceve nel costruttore un `Archivio` e un `Clock`. Non sa se l'archivio è un file CSV o un oggetto finto da usare nei test, e non legge l'ora di sistema direttamente: con un orologio fisso le regole su prenotazioni future e passate (A7–A10) si potranno collaudare in modo ripetibile. L'accoppiamento tra segreteria e archivio è **per timbro** (si passa un intero `DatiArchivio`); quello tra controller e servizi è per dati o per timbro a seconda del metodo (tabella in design.md, §7.2).

**Letture prima delle conferme.** `getOccorrenzeFuture`, `getPrenotazioniFutureAula` e `getPrenotazioniFutureDocente` restituiscono le liste che l'interfaccia mostra prima di chiedere conferma; `eliminaAula` ed `eliminaDocente` ripetono il controllo. Il motivo è spiegato in design.md, §3.2.

**Eccezioni.** Sono controllate perché descrivono situazioni previste che l'interfaccia deve gestire: un conflitto, una cancellazione vietata, un disco pieno. `SovrapposizioneException` e `OperazioneNonConsentitaException` portano con sé l'elenco delle prenotazioni coinvolte, che l'interfaccia mostra all'impiegato (IU4, IU5). Non abbiamo introdotto altri pattern (osservatori, DAO per ogni entità, singleton): i controller rileggono gli elenchi dopo ogni operazione, che con le dimensioni previste (A14) è immediato (KISS, YAGNI).
