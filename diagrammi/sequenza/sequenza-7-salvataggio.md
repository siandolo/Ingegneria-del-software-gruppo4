# Sequenza 7 – Salvataggio automatico dell'archivio

![Diagramma di sequenza 7 – Salvataggio automatico](sequenza-7-salvataggio.png)

Sorgente: [`sequenza-7-salvataggio.puml`](sequenza-7-salvataggio.puml)

## Elementi rappresentati

| Elemento | Tipo | Descrizione |
|---|---|---|
| Impiegato | Attore | Conferma l'inserimento di un'aula (esempio di operazione che modifica i dati) |
| `c : AuleController` | Oggetto | Chiama il servizio e gestisce l'eventuale errore di salvataggio |
| `s : Segreteria` | Oggetto | Applica la modifica, chiama il proprio metodo `salva()` e aggiorna l'indicatore delle modifiche non salvate |
| `ra : RegistroAule` | Oggetto | Registra la nuova aula |
| `archivio : ArchivioCsv` | Oggetto | Completa un eventuale salvataggio interrotto, scrive i file temporanei, crea il marcatore, sposta i temporanei sui definitivi e cancella il marcatore |
| break | Frammento combinato | Uscita per errore di scrittura in un passo qualsiasi |

La nuova `Aula`, `DatiArchivio`, `CodificaCsv`, la classe `Files` di `java.nio.file` e `Dialoghi` non compaiono come linee di vita: i loro passaggi sono riassunti nei messaggi e descritti nel commento.

## Commento

Il diagramma mostra il salvataggio automatico dopo ogni modifica (FI4.1, A16) prendendo come esempio l'inserimento di un'aula; tutte le operazioni che modificano i dati terminano allo stesso modo con la chiamata a `salva()`.

La segreteria crea l'aula, la aggiunge al registro e chiama `salva()`, che costruisce un `DatiArchivio` con il contenuto dei tre registri e lo passa all'archivio. `ArchivioCsv.salva` chiama per prima cosa `completaSalvataggioInterrotto()` (passo 0): se è rimasto il marcatore di un salvataggio precedente completa gli spostamenti, poi cancella i temporanei orfani e il marcatore, così un salvataggio fallito non blocca i successivi e non vengono mai promossi temporanei parziali. Poi crea la cartella se manca e, per ciascuno dei tre file, compone le righe con `CodificaCsv.componiRiga` e le scrive in un file temporaneo `*.csv.tmp`. Quando i tre temporanei sono completi crea il file vuoto `salvataggio.pronto`, sposta i temporanei sui definitivi con `Files.move` e `ATOMIC_MOVE` (se il file system non supporta lo spostamento atomico, con `REPLACE_EXISTING`) e cancella il marcatore. Una modifica confermata è quindi già su disco quando il controller riceve la risposta (NF3).

Il marcatore divide il salvataggio in due fasi. Se l'applicazione si interrompe prima della sua creazione, i definitivi sono ancora quelli del salvataggio precedente e i temporanei rimasti vengono cancellati al caricamento; se si interrompe dopo, i temporanei sono completi e il passo 0 del caricamento (sequenza 6) o del salvataggio successivo completa gli spostamenti. In entrambi i casi al riavvio c'è un archivio completo e coerente (NF4).

Se uno dei passi di scrittura fallisce (disco pieno, file in sola lettura) i passi successivi non vengono eseguiti (frammento `break`): l'archivio trasforma l'`IOException` in `ArchivioException`, che risale fino al controller. La modifica resta in memoria e la segreteria ricorda che ci sono modifiche non salvate; il controller segnala con `Dialoghi.mostraErrore` che l'aula è attiva ma non ancora salvata (FI4.5). Il salvataggio successivo, dopo un'altra modifica o alla chiusura della finestra, riscrive l'intero archivio e quindi anche questa modifica.

Salvare sempre tutto l'archivio, anziché solo la parte modificata, è la soluzione più semplice (KISS): con le dimensioni previste (A14) la scrittura dei tre file è rapida, e il formato resta un'istantanea completa e coerente dei dati.
