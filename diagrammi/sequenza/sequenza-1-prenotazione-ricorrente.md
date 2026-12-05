# Sequenza 1 – Inserimento di una prenotazione ricorrente

![Diagramma di sequenza 1 – Inserimento di una prenotazione ricorrente](sequenza-1-prenotazione-ricorrente.png)

Sorgente: [`sequenza-1-prenotazione-ricorrente.puml`](sequenza-1-prenotazione-ricorrente.puml)

## Elementi rappresentati

| Elemento | Tipo | Descrizione |
|---|---|---|
| Impiegato | Attore | Conferma il modulo della finestra Nuova prenotazione con "Ripeti ogni settimana" selezionato |
| `c : NuovaPrenotazioneController` | Oggetto | Legge i campi, crea la prima fascia oraria, chiama i servizi e mostra l'esito |
| `s : Segreteria` | Oggetto | Verifica le date, genera le occorrenze della serie e salva |
| `rp : RegistroPrenotazioni` | Oggetto | Cerca i conflitti e inserisce la serie tutta o niente |
| `a : Archivio` | Oggetto | Archivio permanente (a tempo di esecuzione un `ArchivioCsv`) |
| break, loop | Frammenti combinati | Uscita per dati non validi; generazione delle occorrenze; ricerca dei conflitti; uscita per conflitti |

`FasciaOraria`, `Prenotazione` e `Dialoghi` non compaiono come linee di vita: i loro passaggi sono riassunti nei messaggi e descritti nel commento, e le finestre di `Dialoghi` sono le risposte del controller all'impiegato.

## Commento

Il diagramma realizza UC14 con la verifica delle sovrapposizioni inclusa (UC15). Il controller converte i campi di testo (gli orari con `FormatoCampi.leggiOra`), crea la `FasciaOraria` della prima occorrenza e passa tutto a `inserisciPrenotazioneRicorrente`. Il controller non controlla nulla del dominio: le verifiche avvengono nella segreteria e nelle entità.

La segreteria rifiuta per prima cosa una prima occorrenza il cui inizio non è successivo all'istante dell'orologio (A10, FI3.5: anche un inizio uguale all'istante attuale è rifiutato) e una data di termine mancante (casella "Ripeti ogni settimana" selezionata ma "Ripeti fino al" vuoto) o precedente alla prima data (FI3.6): in entrambi i casi lancia `DatiNonValidiException` con il campo da correggere ("Data" o "Ripeti fino al") e il controller lo mostra con `Dialoghi.mostraDatiNonValidi` (IU3). Se i dati sono validi genera un identificativo di serie con `UUID.randomUUID()` e, settimana per settimana, chiede a `prima` la fascia spostata con `spostaDiSettimane(i)` e crea l'occorrenza corrispondente, fino a `fineSerie` compresa (FI3.3, A5, ED4). Se `fineSerie` coincide con la prima data la serie ha una sola occorrenza.

L'intera lista viene passata in un colpo solo a `RegistroPrenotazioni.aggiungi`. Il registro cerca i conflitti di ogni occorrenza con `trovaConflitti`, che usa `confliggeCon` su ogni prenotazione esistente (stessa aula oppure stesso docente e fasce sovrapposte, FI3.7, FI3.8). Se trova anche un solo conflitto lancia `SovrapposizioneException` con tutti i conflitti e non modifica l'elenco: nessuna occorrenza viene inserita (FI3.9, A5). Il controller mostra le prenotazioni in conflitto, con le loro date, tramite `Dialoghi.mostraPrenotazioni` (IU4) e il modulo resta aperto per la correzione.

Se non ci sono conflitti il registro aggiunge tutte le occorrenze e la segreteria chiama subito `salva()`, che passa i dati all'archivio (FI4.1, A16; il dettaglio è nella sequenza 7). Se invece il salvataggio fallisce, le occorrenze sono già in memoria: il controller imposta `inserita` a `true`, mostra l'errore con `Dialoghi.mostraErrore` e chiude la finestra, così la serie non può essere inserita una seconda volta (il resto è nella sequenza 7). Nel caso normale il controller indica quante prenotazioni sono state inserite con `Dialoghi.mostraInformazione` ("Inserite N prenotazioni") e chiude la finestra; `isInserita()` restituisce `true`, così il `Navigatore` sa che la tabella delle prenotazioni va aggiornata. La prenotazione singola (UC13) segue lo stesso schema senza il ciclo di generazione: `inserisciPrenotazione` passa al registro una lista di un solo elemento.
