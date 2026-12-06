# Sequenza 5 – Cancellazione di una prenotazione ricorrente

![Diagramma di sequenza 5 – Cancellazione di una prenotazione ricorrente](sequenza-5-elimina-serie.png)

Sorgente: [`sequenza-5-elimina-serie.puml`](sequenza-5-elimina-serie.puml)

## Elementi rappresentati

| Elemento | Tipo | Descrizione |
|---|---|---|
| Impiegato | Attore | Seleziona un'occorrenza di una serie, preme "Elimina", sceglie cosa cancellare e conferma |
| `c : PrenotazioniController` | Oggetto | Chiede la scelta, legge le occorrenze future, chiede conferma e chiama il servizio |
| `s : Segreteria` | Oggetto | Individua le occorrenze future della serie, le cancella (o cancella solo quella selezionata) e salva |
| `rp : RegistroPrenotazioni` | Oggetto | Rimuove l'occorrenza selezionata o le occorrenze future |
| `a : Archivio` | Oggetto | Archivio permanente |
| opt, break, alt | Frammenti combinati | Lettura delle occorrenze future; uscita se la serie non ne ha; uscita se l'impiegato annulla; solo questa occorrenza o tutte le future |

La prenotazione selezionata, le singole occorrenze e `Dialoghi` non compaiono come linee di vita: i loro passaggi sono riassunti nei messaggi e descritti nel commento, e le finestre di `Dialoghi` sono le risposte del controller all'impiegato.

## Commento

Il diagramma realizza UC17 nel caso di una prenotazione ricorrente (flusso 2a) e la sua estensione UC18 (FI3.13, FI3.14). La scheda Prenotazioni ha un solo pulsante "Elimina", gestito da `onElimina()`. Se la prenotazione selezionata è singola il controller chiede conferma mostrandone i dati (IU5) e chiama `eliminaPrenotazione`, esattamente come nel ramo "Solo questa occorrenza"; il diagramma mostra il caso più ricco, in cui `isRicorrente()` restituisce `true`.

Per una prenotazione ricorrente il controller chiede con `Dialoghi.chiediScelta` se cancellare "Solo questa occorrenza" o "Tutte le occorrenze future"; il metodo restituisce l'indice dell'opzione scelta oppure -1 se l'impiegato annulla (flusso 3a, nessuna modifica). Con la prima opzione si prosegue come in UC17: conferma con i dati della prenotazione, poi `eliminaPrenotazione`, che rimuove solo l'occorrenza selezionata lasciando invariate le altre occorrenze della serie (FI3.13).

Con la seconda opzione si esegue UC18. Prima di chiedere conferma il controller chiama `getOccorrenzeFuture(sel)` (il motivo è in design.md, §3.2), che prende le occorrenze della serie con `occorrenzeDellaSerie` e restituisce, ordinate per data, quelle future rispetto all'orologio (passo 1, A9). Se la lista è vuota il controller lo segnala con `Dialoghi.mostraInformazione` ("La serie non ha occorrenze future") e termina senza modifiche (flusso 1a): non è un errore, è un'informazione per l'impiegato. Altrimenti chiede conferma con il riepilogo ricavato dalla lista, con le date scritte da `FormatoCampi.formattaData` (passo 2, IU5). Poiché la lista arriva solo per occorrenze di una serie, la precondizione di `eliminaOccorrenzeFuture` (`occorrenza.isRicorrente()`) è garantita dall'interfaccia.

Dopo la conferma, `eliminaOccorrenzeFuture` ripete la selezione partendo da `sel.getIdSerie()`: occorrenze della serie, filtro con `isFutura(adesso)` (A9: sono future quelle che iniziano dopo il momento della cancellazione), rimozione con `rimuoviTutte` e salvataggio (FI4.1). Le occorrenze già iniziate o svolte restano in archivio (ED6). Ripetere la selezione invece di passare l'elenco dal controller tiene la regola tutta nella segreteria; il costo è trascurabile con le dimensioni previste (NF1).
