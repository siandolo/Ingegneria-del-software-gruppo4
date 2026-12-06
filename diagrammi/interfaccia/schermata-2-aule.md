# Schermata 2 – Scheda Aule

![Wireframe della scheda Aule](schermata-2-aule.png)

Sorgente: [`schermata-2-aule.puml`](schermata-2-aule.puml)

## Elementi

| Elemento | Funzione | Requisito |
|---|---|---|
| Pulsante "indietro" (freccia) | `AuleController.onIndietro()` → `Navigatore.mostraHome()` | IU1 |
| Menu "Cerca per" | `ComboBox` `criterioRicerca` con le voci Nome, Codice, Capienza minima | UC5 passo 1 |
| Campo del valore | `campoRicerca`: testo contenuto nel nome, codice completo o capienza minima, secondo il criterio | FI1.9–FI1.11, A3 |
| Pulsante "Cerca" | `AuleController.onCerca()` → `GestioneAule.cercaAulePerNome(testo)`, `cercaAulaPerCodice(codice)` oppure `cercaAulePerCapienza(capienzaMinima)`, con il valore letto da `FormatoCampi.leggiTesto` (vuoto → errore, UC5 2b) e la capienza da `FormatoCampi.leggiInteroPositivo` (UC5 2a); gli errori sono mostrati con `Dialoghi.mostraDatiNonValidi` | FI1.9–FI1.11, UC5 2a, UC5 2b, IU3 |
| Pulsante "Mostra tutte" | `AuleController.onMostraTutti()`: svuota il campo e torna all'elenco completo | UC5 3b, FI1.8 |
| Pulsante "Nuova aula" | `AuleController.onNuovo()`: il pannello di destra diventa il modulo vuoto | FI1.1 |
| Tabella delle aule | Colonne codice, nome, edificio, piano, capienza; ordinata per codice, riordinabile dall'intestazione; la selezione aggiorna il dettaglio. Tabella vuota: "Nessuna aula in archivio. Usa Nuova aula per inserirne una." (UC4 2a) oppure, dopo una ricerca, "Nessuna aula trovata" (UC5 3a) | FI1.8, IU2, IU10, A15 |
| Dati dell'aula selezionata | Codice, nome, edificio, piano, capienza dell'aula scelta nella tabella | ED1 |
| Pulsante "Modifica" | `AuleController.onModifica()`: modulo con i dati attuali, codice non modificabile | FI1.4, A7 |
| Pulsante "Elimina" | `AuleController.onElimina()`: prima `GestionePrenotazioni.getPrenotazioniFutureAula(aula)`; se ci sono prenotazioni future indica quante e quali con `Dialoghi.mostraPrenotazioni` e non cancella; altrimenti conferma (`Dialoghi.chiediConferma`) e poi `GestioneAule.eliminaAula` | FI1.5–FI1.7, IU5, A8 |
| Indicatore "Libera/Occupata adesso" | `GestionePrenotazioni.isAulaOccupataOra(aula)` | IU11 |
| Riquadro "Giornata dell'aula" con frecce < > | `onGiornoPrecedente()`, `onGiornoSuccessivo()`; elenco da `GestionePrenotazioni.getPrenotazioniAulaNelGiorno(aula, giorno)` nelle colonne orario, tipo, attività e docente | IU12, IU2 |
| Modulo (Codice, Nome, Edificio, Piano, Capienza) | Dati della nuova aula o dell'aula da modificare; piano e capienza letti con `FormatoCampi.leggiIntero` (design.md, §3.4) | FI1.1, FI1.3, FI1.4, IU3 |
| Pulsanti "Conferma" / "Annulla" del modulo | `onConferma()` → `GestioneAule.inserisciAula` o `modificaAula`; `onAnnulla()` torna al dettaglio senza modifiche | FI1.1–FI1.4, FI4.1 |

## Commento

La struttura è quella della bozza "scheda aule": elenco a sinistra, dettaglio a destra, intestazione con pulsante "indietro" e titolo. L'elenco puntato della bozza diventa una tabella con una colonna per dato, come chiede IU2. La barra di ricerca della bozza diventa un menu "Cerca per" con il campo del valore, come in UC5: l'impiegato sceglie il criterio (nome, codice o capienza minima), inserisce il valore e preme "Cerca"; ogni criterio corrisponde a un metodo di `GestioneAule`. Nel wireframe la ricerca per capienza minima 60 mostra le quattro aule che hanno almeno 60 posti. "Mostra tutte" riporta l'elenco completo (UC5 3b).

L'indicatore e il riquadro della giornata realizzano i requisiti IU11 e IU12. Il riquadro mostra le prenotazioni dell'aula nel giorno scelto, ordinate per orario; rispetto alla bozza, che elencava anche le ore libere, si mostrano solo le prenotazioni, perché le fasce non sono a ore intere (A4). L'indicatore "Occupata adesso" usa `FasciaOraria.contiene` sull'istante dell'orologio della `Segreteria`.

"Nuova aula" e "Modifica" non aprono una nuova finestra: il pannello di destra diventa il modulo mostrato in basso nel wireframe, come annotato nella bozza dei docenti. Nella modifica il campo Codice è visibile ma disabilitato (A7). Se un dato non è valido, l'eccezione `DatiNonValidiException` arriva al controller, che la mostra con `Dialoghi.mostraDatiNonValidi` indicando campo e vincolo (IU3); il modulo resta aperto con i dati inseriti.

Per la cancellazione la bozza prevedeva la rimozione dell'aula insieme alle sue prenotazioni; manteniamo invece l'assunzione A8 e l'ordine di UC3: prima si verifica se l'aula ha prenotazioni future e, se ce ne sono, la cancellazione viene rifiutata indicando quante sono ed elencandole, senza chiedere conferma; solo in caso contrario compare la conferma, che avvisa che verranno cancellate anche le prenotazioni passate o in corso (FI1.7, A9). Le finestre sono le stesse della scheda Docenti, nello stesso ordine (schermata 3).
