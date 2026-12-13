# Diagramma 4 – Package interfaccia e avvio

![Diagramma delle classi del package interfaccia](diagramma-4-interfaccia.png)

Sorgente: [`diagramma-4-interfaccia.puml`](diagramma-4-interfaccia.puml)

## Elementi rappresentati

| Elemento | Tipo | Descrizione |
|---|---|---|
| `App` | Classe (radice) | Estende `javafx.application.Application`; compone gli oggetti principali all'avvio e, alla chiusura della finestra, salva le modifiche rimaste in memoria |
| `Navigatore` | Classe | Cambia la schermata della finestra principale, apre la finestra modale di nuova prenotazione e crea tutti i controller («create»); riceve le tre interfacce `Gestione…` |
| `HomeController` | Controller | Schermata iniziale con i tre pulsanti Docenti, Aule, Prenotazioni (IU1) |
| `AuleController`, `DocentiController` | Controller | Schede con ricerca a criterio (`onCerca`, `onMostraTutti`), tabella, dettaglio e modulo di inserimento/modifica |
| `PrenotazioniController` | Controller | Ricerca delle aule disponibili, filtri, tabella delle prenotazioni e cancellazione con un solo pulsante "Elimina" (`onElimina()`, UC17 e UC18) |
| `NuovaPrenotazioneController` | Controller | Finestra modale di inserimento, singolo o ricorrente |
| `Dialoghi` | Classe di utilità | Tutte le finestre di avviso, errore, informazione, conferma e scelta tra più opzioni, compreso l'avviso di salvataggio non riuscito (`mostraSalvataggioNonRiuscito`) usato da tutti i controller |
| `FormatoCampi` | Classe di utilità | Lettura di testi obbligatori (`leggiTesto`), interi (`leggiIntero`, `leggiInteroPositivo`), orari e date dai campi di testo, formattazione di date, ore, fasce orarie e nomi dei docenti come compaiono nelle tabelle (regola d'uso in design.md, §3.4) |
| `GestioneAule`, `GestioneDocenti`, `GestionePrenotazioni`, `Segreteria` | Elementi di `servizi` | Interfacce usate dai controller e facciata che le realizza |
| `ArchivioCsv` | Elemento di `persistenza` | Archivio concreto creato da `App` |
| Associazione `-segreteria` | Relazione | Campo di `App` con la segreteria creata all'avvio, usata alla chiusura della finestra |
| Associazioni verso le interfacce `Gestione…` | Relazioni | Campi `final` dei controller, con molteplicità 1: ogni controller conosce solo le interfacce ricevute nel costruttore |

## Commento

Per leggibilità abbiamo omesso i campi `@FXML` dei controller (tabelle, colonne, campi di testo, etichette, pulsanti), che sono tutti privati, e le dipendenze dei controller delle schede e della finestra di inserimento verso `Dialoghi` e `FormatoCampi`, indicate con una nota. Dei metodi privati di supporto mostriamo i principali (`mostraDettaglio`, `aggiornaTabella`, `aggiornaGiornata`, `apriModulo`, `chiudiModulo`). I gestori degli eventi (`onCerca()`, `onConferma()`…) sono pubblici perché vengono richiamati dai file FXML. Nel disegno la schermata iniziale e le due classi di utilità stanno sopra il `Navigatore` e i controller delle schede sotto, così le associazioni verso il navigatore (molteplicità `*` lato controller e `1` lato navigatore) e le dipendenze «create» del navigatore verso i cinque controller arrivano in punti distinti.

**Separazione tra interfaccia e logica.** I controller non contengono regole del dominio: leggono i campi, li convertono con `FormatoCampi`, chiamano un metodo dei servizi e mostrano il risultato oppure l'errore con `Dialoghi`. Tutte le verifiche (unicità, sovrapposizioni, prenotazioni future) avvengono nei servizi e nel modello, che si possono collaudare senza interfaccia grafica. Anche la verifica che precede la conferma in `onElimina()` è una lettura di un elenco preparato dai servizi (design.md, §3.2).

**Inversione della dipendenza e segregazione delle interfacce.** I controller non creano le proprie dipendenze: le ricevono nel costruttore dal `Navigatore`, che carica gli FXML con `FXMLLoader.setControllerFactory` (metodo privato `creaController`). Ogni controller riceve solo le interfacce che usa: `AuleController` riceve `GestioneAule` e `GestionePrenotazioni` (per la vista della giornata e lo stato libera/occupata), `DocentiController` riceve `GestioneDocenti` e `GestionePrenotazioni` (per le prenotazioni da svolgere), i due controller delle prenotazioni ricevono tutte e tre le interfacce perché devono riempire le ComboBox di aule e docenti. Le relazioni verso le interfacce sono associazioni perché i controller le tengono in campi `final`. Anche il `Navigatore` riceve da `App` solo le tre interfacce, non la `Segreteria`: nessuna classe del package dipende da una classe concreta dei servizi.

**Responsabilità e coesione.** Ogni controller gestisce una sola schermata. `HomeController` e `NuovaPrenotazioneController` hanno coesione **funzionale**; `AuleController`, `DocentiController` e `PrenotazioniController` hanno coesione **comunicazionale**, perché i loro gestori lavorano sugli stessi campi della schermata e sullo stesso elemento selezionato (design.md, §7.1). Abbiamo scartato un controller unico per tutta l'applicazione perché avrebbe mescolato schermate diverse in una classe molto grande. `Dialoghi` raccoglie in un solo punto tutte le finestre di avviso, così lo stile dei messaggi è uniforme (DRY); `FormatoCampi` non dipende da JavaFX e produce i messaggi d'errore richiesti da IU3 (ad esempio "Il piano deve essere un numero intero"); quale metodo usare per ogni campo è spiegato in design.md, §3.4. In `Dialoghi`, oltre a errori, conferme ed elenchi di prenotazioni, `chiediScelta` restituisce l'indice dell'opzione scelta (-1 se l'impiegato annulla) e serve a UC17 per scegliere tra "Solo questa occorrenza" e "Tutte le occorrenze future"; `mostraInformazione` mostra esiti positivi e avvisi che non sono errori, come "Inserite 14 prenotazioni" o "La serie non ha occorrenze future". Le due classi di utilità hanno coesione **logica**: raggruppano operazioni dello stesso genere (finestre di dialogo da una parte, conversioni dei campi dall'altra), tutte statiche e senza stato; per classi così piccole è una scelta accettabile e ne evita la ripetizione in ogni controller.

**Accoppiamento.** Controller e servizi si scambiano testi, numeri e oggetti del modello (accoppiamento **per dati** e **per timbro**). I controller delle schede conoscono il `Navigatore` solo per cambiare schermata; il `Navigatore` crea il `NuovaPrenotazioneController`, gli passa con `precompila` l'aula e la fascia scelte dall'elenco delle aule disponibili (IU9) e legge `isInserita()` per sapere se aggiornare la tabella. `App` è l'unico punto che crea `ArchivioCsv`, `Segreteria` e `Navigatore`; tiene la segreteria in un campo (associazione `-segreteria`) per chiamare `haModificheNonSalvate()` e `salva()` alla richiesta di chiusura (`onRichiestaChiusura`).
