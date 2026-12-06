# Sequenza 2 – Ricerca delle aule disponibili

![Diagramma di sequenza 2 – Ricerca delle aule disponibili](sequenza-2-aule-disponibili.png)

Sorgente: [`sequenza-2-aule-disponibili.puml`](sequenza-2-aule-disponibili.puml)

## Elementi rappresentati

| Elemento | Tipo | Descrizione |
|---|---|---|
| Impiegato | Attore | Indica data, orari ed eventuale capienza minima e preme "Cerca" |
| `c : PrenotazioniController` | Oggetto | Legge i campi, chiama il servizio e mostra i risultati |
| `s : Segreteria` | Oggetto | Combina il filtro sulla capienza con la verifica di disponibilità |
| `ra : RegistroAule` | Oggetto | Restituisce con `cercaPerCapienzaMinima` le aule con la capienza richiesta (tutte con 0), ordinate per codice |
| `rp : RegistroPrenotazioni` | Oggetto | Verifica se un'aula è libera nella fascia |
| break, loop, alt | Frammenti combinati | Uscita per dati non validi; ciclo sulle aule candidate; risultato vuoto o no |

`FormatoCampi`, `FasciaOraria`, `Prenotazione` e `Dialoghi` non compaiono come linee di vita: i loro passaggi sono riassunti nei messaggi e descritti nel commento, e le finestre di `Dialoghi` sono le risposte del controller all'impiegato.

## Commento

Il diagramma realizza UC11 (FI3.1). Il controller legge ora di inizio e ora di fine con `FormatoCampi.leggiOra` (formato hh:mm, IU7) e, solo se il campo è compilato, la capienza minima con `leggiInteroPositivo`, che rifiuta un valore che non è un numero intero maggiore di zero ("La capienza minima deve essere un numero intero maggiore di zero", A12); un campo vuoto non viene letto e vale 0, cioè nessun filtro. Poi crea la `FasciaOraria`, il cui costruttore rifiuta un'ora di fine non successiva all'ora di inizio (A4). Qualunque `DatiNonValidiException` sollevata in questi passi viene mostrata con il nome del campo e il vincolo (IU3, flusso alternativo 3a).

Con dati validi il controller chiama `cercaAuleDisponibili(f, capienzaMinima)`. La segreteria chiede al registro delle aule quelle con capienza sufficiente (`cercaPerCapienzaMinima(capienzaMinima)`, che con 0 le restituisce tutte), già ordinate per codice, e per ciascuna chiede al registro delle prenotazioni se è libera. `isAulaLibera` scorre le prenotazioni di quell'aula e controlla con `f.siSovrapponeA(...)` la loro fascia, con l'ora di fine esclusa (A4): alla prima sovrapposizione restituisce `false` senza guardare le altre, altrimenti `true`.

La regola della sovrapposizione è la stessa usata nel controllo dei conflitti della sequenza 1: è scritta una sola volta in `FasciaOraria` (DRY). La segreteria si limita a combinare due criteri che appartengono a registri diversi, ed è per questo che il metodo sta in `Segreteria` e non in uno dei registri.

Se nessuna aula è libera il controller mostra "Nessuna aula disponibile" (flusso 4a); altrimenti riempie la tabella dei risultati. Da qui il pulsante "Prenota quest'aula" apre la finestra di nuova prenotazione già compilata con aula, data e orari (`Navigatore.apriNuovaPrenotazione(aula, f)`, IU9, flusso 4b).
