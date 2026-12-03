# Diagramma 3 – Package persistenza

![Diagramma delle classi del package persistenza](diagramma-3-persistenza.png)

Sorgente: [`diagramma-3-persistenza.puml`](diagramma-3-persistenza.puml)

## Elementi rappresentati

| Elemento | Tipo | Descrizione |
|---|---|---|
| `ArchivioCsv` | Classe | Realizza `Archivio` con tre file CSV (`aule.csv`, `docenti.csv`, `prenotazioni.csv`) in una cartella, più il file marcatore `salvataggio.pronto` usato solo durante il salvataggio |
| `CodificaCsv` | Classe di utilità | Compone e scompone una riga CSV con separatore `;`, gestendo virgolette e separatori nei campi; costruttore privato |
| `Archivio`, `DatiArchivio`, `ArchivioException` | Elementi di `servizi` | Interfaccia realizzata, dati scambiati ed eccezione lanciata |
| `Aula`, `Docente`, `Prenotazione`, `FasciaOraria`, `TipoAttivita` | Elementi di `modello` | Oggetti ricostruiti durante il caricamento |
| Realizzazione (`..|>`) | Relazione | `ArchivioCsv` realizza l'interfaccia `Archivio` |
| «create», «throws», «use» | Dipendenze | Creazione di `DatiArchivio` e degli oggetti del modello, eccezione lanciata, uso di `CodificaCsv` |

## Commento

Il package contiene solo due classi, perché il formato su file è semplice e non serve altro. Dei metodi privati di `ArchivioCsv` mostriamo nome e tipo restituito (i parametri sono indicati con `…`; `scriviTemporaneo` restituisce il percorso del file temporaneo): sono dettagli interni, utili solo per orientarsi nel codice.

**Inversione della dipendenza.** `ArchivioCsv` realizza un'interfaccia definita in `servizi`. La freccia di realizzazione va dal basso verso l'alto, cioè dalla persistenza verso la logica: è la persistenza ad adattarsi alla logica e non il contrario. Un altro formato (JSON, database) richiederebbe una nuova classe accanto a questa, senza modificare `Segreteria` (principio aperto/chiuso).

**Responsabilità e coesione.** `CodificaCsv` ha coesione **funzionale**: fa solo la codifica e la decodifica di una riga, non sa nulla di aule o docenti e si potrà collaudare da sola con casi limite (punto e virgola nella denominazione, virgolette, campi vuoti). Anche `ArchivioCsv` ha coesione **funzionale**: tutti i suoi metodi servono a un solo compito, conservare l'archivio in CSV. Il separatore `;` è quello usato da Excel in italiano, così i file si possono aprire anche con un foglio di calcolo.

**Robustezza del salvataggio.** `salva()` chiama per prima cosa `completaSalvataggioInterrotto()`, così un marcatore o dei temporanei rimasti da un salvataggio fallito non bloccano il salvataggio e non vengono promossi temporanei parziali; poi scrive i tre file temporanei `*.csv.tmp`; quando sono tutti completi crea il marcatore vuoto `salvataggio.pronto`, sposta i temporanei sui definitivi con `Files.move` e `ATOMIC_MOVE` (con `REPLACE_EXISTING` se il file system non supporta lo spostamento atomico) e infine cancella il marcatore. All'inizio di ogni caricamento e di ogni salvataggio `completaSalvataggioInterrotto()` guarda il marcatore: se c'è, i temporanei sono completi e gli spostamenti rimasti vengono completati; poi cancella i temporanei orfani (una scrittura interrotta, mentre i definitivi sono ancora quelli precedenti) e il marcatore. In entrambi i casi l'archivio torna a uno stato completo e coerente (NF4). `carica()` restituisce dati vuoti se i file non esistono (FI4.3) e lancia `ArchivioException` con nome del file e numero di riga nei casi elencati in design.md, §6.5 (FI4.4); un archivio danneggiato non viene toccato. Le prenotazioni riferiscono aula e docente tramite codice ed e-mail attuali al momento del salvataggio, quindi il collegamento resta valido anche dopo una modifica dell'e-mail.

**Accoppiamento.** Con `servizi` l'accoppiamento è **per timbro** (`DatiArchivio` in ingresso e in uscita); con `CodificaCsv` è **per dati** (liste di stringhe). Abbiamo scartato la serializzazione binaria di Java perché produce file illeggibili e fragili rispetto alle modifiche delle classi, e un unico file CSV perché aule, docenti e prenotazioni hanno colonne diverse.
