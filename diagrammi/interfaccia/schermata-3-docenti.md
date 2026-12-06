# Schermata 3 – Scheda Docenti

![Wireframe della scheda Docenti](schermata-3-docenti.png)

Sorgente: [`schermata-3-docenti.puml`](schermata-3-docenti.puml)

## Elementi

| Elemento | Funzione | Requisito |
|---|---|---|
| Pulsante "indietro" (freccia) | `DocentiController.onIndietro()` → `Navigatore.mostraHome()` | IU1 |
| Menu "Cerca per" e campo del valore | `ComboBox` `criterioRicerca` con le voci Cognome ed E-mail, `campoRicerca` per il valore | UC10 passo 1 |
| Pulsante "Cerca" | `DocentiController.onCerca()` → `GestioneDocenti.cercaDocentiPerCognome(testo)` oppure `cercaDocentePerEmail(email)`, senza distinguere maiuscole e minuscole; il valore è letto con `FormatoCampi.leggiTesto` e, se vuoto, l'errore è mostrato con `Dialoghi.mostraDatiNonValidi` | FI2.9, FI2.10, UC10 2a, A2, A3 |
| Pulsante "Mostra tutti" | `DocentiController.onMostraTutti()`: svuota il campo e torna all'elenco completo | UC10 3b, FI2.8 |
| Pulsante "Nuovo docente" | `DocentiController.onNuovo()`: il pannello di destra diventa il modulo vuoto | FI2.1 |
| Tabella dei docenti | Colonne cognome, nome, e-mail; ordinata per cognome e nome, riordinabile dall'intestazione. Tabella vuota: "Nessun docente in archivio. Usa Nuovo docente per inserirne uno." (UC9 2a) oppure, dopo una ricerca, "Nessun docente trovato" (UC10 3a) | FI2.8, IU2, IU10 |
| Dati del docente selezionato | Cognome, nome, e-mail del docente scelto | ED2 |
| Pulsante "Modifica" | `DocentiController.onModifica()`: modulo con i dati attuali, tutti modificabili | FI2.4, A7 |
| Pulsante "Elimina" | `DocentiController.onElimina()`: prima `GestionePrenotazioni.getPrenotazioniFutureDocente(docente)`; se non è vuota rifiuta, altrimenti conferma e poi `GestioneDocenti.eliminaDocente` | FI2.5–FI2.7, IU5, A8 |
| Tabella "Prenotazioni da svolgere" | `GestionePrenotazioni.getPrenotazioniDaSvolgere(docente)`: prenotazioni non concluse, ordinate per data e ora, nelle colonne data, orario, aula, tipo, attività e serie (simbolo ↻ per le occorrenze di una serie) | IU13, IU2, IU8 |
| Modulo (E-mail, Nome, Cognome) con "Conferma" / "Annulla" | `onConferma()` → `inserisciDocente` o `modificaDocente`; `onAnnulla()` torna al dettaglio | FI2.1–FI2.4, FI2.11, IU3 |
| Finestra "Cancellazione non consentita" (1) | `Dialoghi.mostraPrenotazioni` con le prenotazioni restituite da `getPrenotazioniFutureDocente`: indica quante sono e le elenca nelle colonne data, orario, aula, docente e attività, le stesse di ogni elenco di `Dialoghi.mostraPrenotazioni`; mostrata prima di qualsiasi conferma | FI2.6, A8 |
| Finestra "Conferma cancellazione" (2) | `Dialoghi.chiediConferma`, solo se il docente non ha prenotazioni future: indica il docente e avvisa che verranno cancellate anche le prenotazioni passate o in corso | IU5, FI2.7, A9 |

## Commento

La schermata segue la bozza "scheda docenti": barra di ricerca e "Aggiungi" (qui "Nuovo docente") in alto a sinistra, elenco sotto, dettaglio a destra con Modifica, Elimina e l'elenco delle prenotazioni attive e future del docente. La bozza prevedeva una barra di ricerca anche per nome; la ricerca segue invece UC10 e i requisiti FI2.9 e FI2.10: menu "Cerca per" con Cognome (testo contenuto) ed E-mail (indirizzo completo), campo del valore, "Cerca" e "Mostra tutti". Ogni criterio corrisponde a un metodo di `GestioneDocenti`.

La tabella "Prenotazioni da svolgere" realizza il requisito IU13: contiene le prenotazioni non ancora concluse, quindi anche quella eventualmente già iniziata, e corrisponde alla "lista di prenotazioni attive e future" della bozza. Nell'esempio il docente Rossi ha 14 prenotazioni future: le 13 occorrenze della serie di Analisi I (dal 03/03/2027 al 26/05/2027, le stesse della schermata 4) e l'esame del 12/03/2027. L'elenco completo, passate comprese, resta consultabile nella scheda Prenotazioni con il filtro per docente (FI3.12).

La modifica dell'e-mail è ammessa (A7); il controllo di unicità e il congelamento dei dati nelle prenotazioni passate avvengono in `Segreteria.modificaDocente`, non nel controller, che passa solo i tre testi letti dai campi.

La cancellazione segue l'ordine di UC8. Alla pressione di "Elimina" il controller legge le prenotazioni future del docente: se ce ne sono, la prima finestra indica quante sono e quali, così l'impiegato sa cosa cancellare prima, e l'operazione si ferma senza chiedere conferma (flusso 2a, A8). Solo se non ce ne sono compare la seconda finestra, una sola conferma esplicita con il riepilogo di ciò che verrà cancellato (IU5), invece della doppia conferma annotata nella bozza. Dopo la conferma `Segreteria.eliminaDocente` ripete il controllo (design.md, §3.2) e un eventuale rifiuto arriva con `OperazioneNonConsentitaException` e la stessa prima finestra. Le stesse due finestre, nello stesso ordine, sono usate dalla scheda Aule.
