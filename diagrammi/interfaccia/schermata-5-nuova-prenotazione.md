# Schermata 5 – Finestra Nuova prenotazione

![Wireframe della finestra Nuova prenotazione](schermata-5-nuova-prenotazione.png)

Sorgente: [`schermata-5-nuova-prenotazione.puml`](schermata-5-nuova-prenotazione.puml)

## Elementi

| Elemento | Funzione | Requisito |
|---|---|---|
| `ComboBox` "Aula" | Scelta tra `GestioneAule.getAule()`; voce mostrata con `Aula.toString()` ("codice – nome") | IU6, FI3.2 |
| `ComboBox` "Docente" | Scelta tra `GestioneDocenti.getDocenti()`; voce "Cognome Nome (email)" | IU6, FI3.2 |
| `ComboBox` "Tipo di attività" | Le quattro costanti di `TipoAttivita`, mostrate con l'etichetta | ED5, A11 |
| Campo "Denominazione" | Testo libero obbligatorio | FI3.2, FI3.4 |
| Campo "Data" con selettore di calendario | `DatePicker` | IU7 |
| Campi "Ora inizio", "Ora fine" | Formato hh:mm, letti con `FormatoCampi.leggiOra` | IU7, FI3.4, A4 |
| Casella "Ripeti ogni settimana" | `onRicorrenteCambiata()`: abilita o disabilita "Ripeti fino al" | FI3.3 |
| Campo "Ripeti fino al" con selettore di calendario | Data di termine della serie, compresa | FI3.3, FI3.6, A5 |
| Pulsante "Conferma" | `onConferma()` → `inserisciPrenotazione` oppure `inserisciPrenotazioneRicorrente` (con "Ripeti fino al" vuoto passa `null`, rifiutato sul campo "Ripeti fino al"); se riesce, o se le prenotazioni sono in memoria ma il salvataggio è fallito, chiude la finestra e `isInserita()` restituisce true | FI3.2–FI3.9, FI4.1, FI4.5 |
| Pulsante "Annulla" | `onAnnulla()`: chiude senza modifiche | UC12 (3a) |
| Finestra "Prenotazione non inserita: sovrapposizioni" | `Dialoghi.mostraPrenotazioni` con `SovrapposizioneException.getConflitti()`: data, orario, aula, docente e attività di ogni prenotazione in conflitto | IU4, FI3.7–FI3.9 |

## Commento

La finestra è modale (`Navigatore.apriNuovaPrenotazione`), perché l'inserimento è un'operazione breve che si conclude con un esito; al ritorno la scheda Prenotazioni ricarica la tabella solo se `isInserita()` è vero. Quando viene aperta da "Prenota quest'aula", `NuovaPrenotazioneController.precompila(aula, fascia)` imposta aula, data e orari (IU9).

Aula e docente si scelgono da elenchi (IU6), quindi il controller passa ai servizi direttamente gli oggetti `Aula` e `Docente` e non deve cercarli per codice o e-mail. Data e orari diventano una `FasciaOraria` già nel controller: il costruttore verifica che l'ora di fine segua l'ora di inizio (FI3.4) e, se non è così, lancia `DatiNonValidiException` con il campo "Ora di fine", mostrata con `Dialoghi.mostraDatiNonValidi` (IU3). I controlli sul passato (A10) e sulla data di termine (FI3.6, compresa la data mancante) sono invece nella `Segreteria`, perché dipendono dall'orologio o dalla regola della serie. Una data di termine uguale alla data della prima occorrenza è ammessa e produce una serie di una sola occorrenza. Se il salvataggio fallisce dopo l'inserimento, le prenotazioni sono già in memoria: il controller mostra l'errore e chiude comunque la finestra, così non si possono inserire due volte.

Una sola finestra serve sia per la prenotazione singola sia per quella ricorrente: le due differiscono solo per la data di termine, come UC13 e UC14 differiscono solo nella parte finale di UC12. Se una o più occorrenze si sovrappongono a prenotazioni esistenti, nessuna occorrenza viene inserita (FI3.9) e la seconda finestra elenca i conflitti trovati; nell'esempio una data è in conflitto per l'aula (FI3.7) e una per il docente (FI3.8). La finestra di inserimento resta aperta con i dati, così l'impiegato può cambiare aula, orario o data di termine e riprovare.
