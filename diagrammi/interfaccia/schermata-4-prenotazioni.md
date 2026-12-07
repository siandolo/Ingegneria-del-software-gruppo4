# Schermata 4 – Scheda Prenotazioni

![Wireframe della scheda Prenotazioni](schermata-4-prenotazioni.png)

Sorgente: [`schermata-4-prenotazioni.puml`](schermata-4-prenotazioni.puml)

## Elementi

| Elemento | Funzione | Requisito |
|---|---|---|
| Pulsante "indietro" (freccia) | `PrenotazioniController.onIndietro()` → `Navigatore.mostraHome()` | IU1 |
| Campo "Data" con selettore di calendario | `DatePicker` per la data della ricerca | IU7 |
| Campi "Ora inizio", "Ora fine" | Testo hh:mm letto con `FormatoCampi.leggiOra` | IU7, IU3 |
| Campo "Capienza minima" | Filtro facoltativo: se compilato è letto con `FormatoCampi.leggiInteroPositivo` (intero maggiore di zero, UC11 3a); vuoto = nessun filtro (vale 0, il campo non viene letto) | FI3.1, IU3 |
| Pulsante "Cerca" | `onCercaDisponibili()`: crea la `FasciaOraria` e chiama `GestionePrenotazioni.cercaAuleDisponibili(fascia, capienzaMinima)` | FI3.1, FI3.4, A4 |
| Tabella delle aule disponibili | Codice, nome, edificio, piano, capienza delle aule libere nella fascia; vuota: "Nessuna aula disponibile" (UC11 4a) | FI3.1, IU2 |
| Pulsante "Prenota quest'aula" | `onPrenotaAulaDisponibile()` → `Navigatore.apriNuovaPrenotazione(aula, fascia)`: finestra già compilata | IU9 |
| Filtri "Aula" e "Docente" | `ComboBox` con voce "Tutte"/"Tutti"; `onFiltro()` → `getPrenotazioni()`, `getPrenotazioniAula(aula)` o `getPrenotazioniDocente(docente)`; scegliere un'aula riporta il docente su "Tutti" e viceversa | FI3.10–FI3.12 |
| Tabella delle prenotazioni | Colonne data, orario, aula, docente, tipo, attività, serie; ordinata per data e ora; vuota: "Nessuna prenotazione" (UC16 4a) | FI3.10, IU2, IU10, ED3 |
| Colonna "Serie" (↻) | Simbolo per le prenotazioni con `isRicorrente()` vero | IU8, ED4 |
| Pulsante "Nuova prenotazione" | `onNuovaPrenotazione()` → `Navigatore.apriNuovaPrenotazione(null, null)` | FI3.2, FI3.3 |
| Pulsante "Elimina" | Attivo quando è selezionata una prenotazione; `onElimina()`: per una prenotazione singola conferma con i dati (`Dialoghi.chiediConferma`), poi `eliminaPrenotazione`; per una ricorrente apre prima la finestra di scelta | FI3.13, FI3.14, IU5 |
| Finestra "Elimina prenotazione" (1) | `Dialoghi.chiediScelta` con le opzioni "Solo questa occorrenza" (indice 0), "Tutte le occorrenze future" (indice 1); "Annulla" restituisce -1. Con la prima segue la conferma con i dati e `eliminaPrenotazione` | UC17 2a, FI3.13 |
| Finestra "Elimina occorrenze future" (2) | Dopo la seconda opzione: `getOccorrenzeFuture(selezionata)`; se la lista è vuota `Dialoghi.mostraInformazione` ("La serie non ha occorrenze future"), altrimenti `Dialoghi.chiediConferma` con il riepilogo delle occorrenze, poi `eliminaOccorrenzeFuture` | UC18, FI3.14, IU5, A9 |

## Commento

Questa scheda non ha una bozza di partenza ed è stata progettata con la stessa intestazione delle altre. Le funzioni sono disposte nell'ordine del lavoro dell'impiegato descritto nei business flow BF2 e BF4: prima si cercano le aule libere, poi si prenota, poi si consulta l'elenco.

Il riquadro "Cerca aule disponibili" realizza UC11. Il risultato è una tabella di aule, non di prenotazioni, e dal risultato "Prenota quest'aula" apre la finestra di inserimento con aula, data e orari già compilati (IU9): il controller passa al `Navigatore` l'aula selezionata e la stessa `FasciaOraria` usata per la ricerca.

I filtri "Aula" e "Docente" sono due `ComboBox` popolate con `GestioneAule.getAule()` e `GestioneDocenti.getDocenti()`; scegliere una voce in uno azzera l'altro, perché FI3.11 e FI3.12 chiedono il filtro per aula oppure per docente. Le liste restituite dai servizi sono già ordinate per fascia (FI3.10); il riordino per colonna (IU10) è quello predefinito della `TableView`.

La cancellazione segue UC17 con un solo pulsante "Elimina". Per una prenotazione singola si chiede subito conferma mostrandone i dati (IU5). Per una prenotazione che appartiene a una serie, come quella selezionata nel wireframe, compare prima la finestra di scelta (1) con "Solo questa occorrenza" e "Tutte le occorrenze future" (flusso 2a): la domanda arriva solo quando serve, e l'impiegato non deve sapere in anticipo quale comando usare. Con la seconda opzione si esegue UC18: il controller chiede a `getOccorrenzeFuture` le occorrenze future della serie, ordinate per data; se non ce ne sono lo segnala con una finestra informativa (flusso 1a), altrimenti mostra la conferma (2) del passo 2 di UC18 (design.md, §3.2). Nell'esempio le occorrenze future sono 13, una a settimana dal 03/03/2027 al 26/05/2027, data di termine della serie. Dopo ogni operazione il controller ricarica la tabella con il filtro corrente.
