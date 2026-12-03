# Diagramma 0 – Package e dipendenze

![Diagramma dei package](diagramma-0-package.png)

Sorgente: [`diagramma-0-package.puml`](diagramma-0-package.puml)

## Elementi rappresentati

| Elemento | Tipo | Descrizione |
|---|---|---|
| `it.unisa.diem.softeng.gruppo4` | Package radice | Contiene i quattro package dell'applicazione e la classe `App` |
| `App` | Classe | Punto di avvio: crea l'archivio su file, la segreteria e il navigatore, carica i dati e mostra la schermata iniziale; dipende da `interfaccia`, `servizi` e `persistenza`, non da `modello` |
| `interfaccia` | Package | Controller JavaFX delle schermate, navigazione tra le schermate, finestre di dialogo |
| `servizi` | Package | Logica applicativa: registri in memoria, regole che coinvolgono più entità, salvataggio automatico; definisce l'interfaccia `Archivio` |
| `persistenza` | Package | Implementazione dell'archivio su file CSV |
| `modello` | Package | Entità del dominio (aula, docente, prenotazione, fascia oraria, tipo di attività) e loro regole di validità |
| Dipendenza «use» | Relazione | Il package di partenza usa elementi del package di arrivo; l'etichetta indica, dove serve, quali elementi |

## Commento

L'applicazione è divisa in strati. Le dipendenze vanno sempre dall'alto verso il basso: `interfaccia` e `persistenza` dipendono da `servizi`, tutti e tre dipendono da `modello`, e `modello` non dipende da nessuno. Non ci sono cicli, quindi ogni package si può compilare e collaudare partendo dal basso: i test di `modello` non avranno bisogno di nient'altro, quelli di `servizi` solo di `modello`.

La dipendenza tra `persistenza` e `servizi` è quella che caratterizza l'architettura. Di solito la logica applicativa chiama lo strato di persistenza; qui invece è `servizi` a definire l'interfaccia `Archivio` (con `DatiArchivio` e `ArchivioException`) e `persistenza` a realizzarla. È l'**inversione della dipendenza**: la logica dipende da un'astrazione che possiede, non dal formato dei file. Passare dal CSV a un altro formato significa scrivere una nuova classe in `persistenza` senza toccare `servizi`, e la segreteria si potrà testare con un archivio finto in memoria.

Anche `interfaccia` usa di `servizi` solo le tre interfacce per ruolo (`GestioneAule`, `GestioneDocenti`, `GestionePrenotazioni`) e le eccezioni, nient'altro: il `Navigatore` riceve da `App` le tre interfacce e le passa ai controller, quindi nessuna classe del package conosce la `Segreteria` concreta. I controller non contengono regole del dominio: leggono i campi, chiamano i servizi e mostrano risultati ed errori (separazione delle preoccupazioni).

`App` è l'unico punto che conosce le classi concrete: sceglie `ArchivioCsv`, crea la `Segreteria` e il `Navigatore` e li collega. Non usa classi del `modello`, per questo non c'è una freccia verso quel package. Tenere la composizione in un solo punto evita che le altre classi creino da sole le proprie dipendenze, e rende chiaro dove intervenire se cambia un'implementazione.
