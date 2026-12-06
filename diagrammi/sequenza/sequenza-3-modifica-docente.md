# Sequenza 3 – Modifica di un docente

![Diagramma di sequenza 3 – Modifica di un docente](sequenza-3-modifica-docente.png)

Sorgente: [`sequenza-3-modifica-docente.puml`](sequenza-3-modifica-docente.puml)

## Elementi rappresentati

| Elemento | Tipo | Descrizione |
|---|---|---|
| Impiegato | Attore | Conferma il modulo di modifica del docente selezionato |
| `c : DocentiController` | Oggetto | Passa i nuovi dati alla segreteria e aggiorna la scheda |
| `s : Segreteria` | Oggetto | Verifica i nuovi dati, applica la regola sui dati storici (A7) e salva |
| `rd : RegistroDocenti` | Oggetto | Verifica che l'e-mail ripulita non sia usata da un altro docente |
| `rp : RegistroPrenotazioni` | Oggetto | Restituisce le prenotazioni del docente |
| `a : Archivio` | Oggetto | Archivio permanente |
| break, loop | Frammenti combinati | Uscita per dati non validi; uscita per e-mail già usata; ciclo sulle prenotazioni già iniziate o svolte |

Il docente temporaneo con i nuovi dati, le prenotazioni, il docente modificato, la sua copia storica e `Dialoghi` non compaiono come linee di vita: i loro passaggi sono riassunti nei messaggi e descritti nel commento.

## Commento

Il diagramma realizza UC7 e in particolare FI2.11: le prenotazioni future devono mostrare i nuovi dati del docente, quelle già svolte i dati che il docente aveva allora (A7). Poiché ogni prenotazione riferisce lo stesso oggetto `Docente` presente in elenco, basterebbe modificarlo per aggiornare tutte le prenotazioni; per proteggere quelle passate la segreteria deve quindi agire **prima** della modifica.

I passi seguono l'ordine del caso d'uso. (a) La segreteria crea un `Docente` temporaneo con i nuovi dati: il costruttore li verifica e toglie gli spazi iniziali e finali (FI2.3, passo 4); se un dato non è valido l'eccezione arriva al controller, che la mostra (flusso 4a), e nulla è cambiato. (b) Con l'e-mail ripulita chiama `verificaEmailDisponibile(nuovi.getEmail(), d)`: se un altro docente la usa già, il registro lancia `DatiNonValidiException` sul campo "E-mail" (FI2.2, passo 5 e flusso 5a), e anche qui nulla è cambiato.

(c) Solo con dati validi e un'e-mail libera la segreteria prende le prenotazioni del docente e, per ognuna che non è futura rispetto all'orologio (`isFutura(adesso)` falso, cioè già iniziata o svolta), chiama `congelaDatiDocente()`. Se la prenotazione non ha ancora dati storici ne salva una copia ottenuta con `Docente.copia()`; se li ha già (il docente era stato modificato in passato) non fa nulla, così restano i dati del momento in cui si è svolta. (d) Infine chiama `d.modifica(...)` con i dati già verificati, che a questo punto non può fallire; le prenotazioni future mostrano subito i nuovi dati (FI2.11). La segreteria salva l'archivio (FI4.1) e il controller aggiorna tabella e dettaglio.

Con questo ordine il congelamento avviene solo quando la modifica è sicura: l'impiegato non vede mai effetti parziali. Abbiamo preferito questa soluzione a un `Docente` immutabile da sostituire a ogni modifica (design.md, §7.4). L'orologio iniettato nella segreteria permette di collaudare la regola con istanti fissi.
