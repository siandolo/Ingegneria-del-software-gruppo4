# Sequenza 4 – Cancellazione di un'aula

![Diagramma di sequenza 4 – Cancellazione di un'aula](sequenza-4-elimina-aula.png)

Sorgente: [`sequenza-4-elimina-aula.puml`](sequenza-4-elimina-aula.puml)

## Elementi rappresentati

| Elemento | Tipo | Descrizione |
|---|---|---|
| Impiegato | Attore | Seleziona un'aula, preme "Elimina" e risponde alla richiesta di conferma |
| `c : AuleController` | Oggetto | Verifica le prenotazioni future, chiede conferma, chiama il servizio e mostra l'esito |
| `s : Segreteria` | Oggetto | Restituisce le prenotazioni future dell'aula, ricontrolla la regola A8 al momento della cancellazione e salva |
| `rp : RegistroPrenotazioni` | Oggetto | Restituisce e rimuove le prenotazioni dell'aula |
| `ra : RegistroAule` | Oggetto | Rimuove l'aula dall'elenco |
| `a : Archivio` | Oggetto | Archivio permanente |
| break | Frammento combinato | Uscita se l'aula ha prenotazioni future; uscita se l'impiegato annulla |

Le singole prenotazioni e `Dialoghi` non compaiono come linee di vita: il confronto con l'orologio è riassunto nei messaggi e le finestre di `Dialoghi` sono le risposte del controller all'impiegato.

## Commento

Il diagramma realizza UC3 (FI1.5–FI1.7) seguendo l'ordine dei passi del caso d'uso: verifica, eventuale rifiuto, conferma, cancellazione. Alla pressione di "Elimina" il controller chiede alla segreteria le prenotazioni future dell'aula con `getPrenotazioniFutureAula(aula)`; la segreteria le ricava da `perAula` confrontando ogni prenotazione con l'orologio (`isFutura(adesso)`).

Se la lista non è vuota la cancellazione non è consentita (A8, FI1.6, flusso 2a): il controller indica con `Dialoghi.mostraPrenotazioni` quante e quali sono le prenotazioni future, così l'impiegato sa quali cancellare prima, e si ferma senza chiedere conferma. Se la lista è vuota il controller chiede conferma con `Dialoghi.chiediConferma`, avvisando che insieme all'aula saranno cancellate anche le sue prenotazioni passate o in corso (passo 3, IU5): una prenotazione in corso non è futura (A9). Se l'impiegato annulla non succede nulla (flusso 4a).

Dopo la conferma il controller chiama `eliminaAula(aula)`, che ripete il controllo (il motivo è in design.md, §3.2). Nel diagramma il ricontrollo è un solo messaggio: nel flusso normale non trova prenotazioni future; se ne trovasse, la segreteria lancerebbe `OperazioneNonConsentitaException` e il controller mostrerebbe le prenotazioni contenute nell'eccezione con lo stesso `Dialoghi.mostraPrenotazioni`.

Senza prenotazioni future la segreteria rimuove prima le prenotazioni passate con `rimuoviTutte` (FI1.7) e poi l'aula dal registro: in quest'ordine l'archivio non contiene mai prenotazioni che riferiscono un'aula inesistente. Infine salva (FI4.1) e il controller aggiorna la tabella.

La cancellazione di un docente (UC8) segue lo stesso schema con `getPrenotazioniFutureDocente`, `perDocente`, `RegistroDocenti.rimuovi` ed `eliminaDocente`.
