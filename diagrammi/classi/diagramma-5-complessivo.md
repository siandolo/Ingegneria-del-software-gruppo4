# Diagramma 5 – Vista complessiva

![Diagramma delle classi complessivo](diagramma-5-complessivo.png)

Sorgente: [`diagramma-5-complessivo.puml`](diagramma-5-complessivo.puml)

## Elementi rappresentati

| Elemento | Tipo | Descrizione |
|---|---|---|
| `interfaccia` | Package | `Navigatore`, i cinque controller, `Dialoghi`, `FormatoCampi` |
| `servizi` | Package | Tre interfacce per ruolo, `Segreteria`, tre registri, `Archivio`, `DatiArchivio`, tre eccezioni |
| `persistenza` | Package | `ArchivioCsv`, `CodificaCsv` |
| `modello` | Package | `Aula`, `Docente`, `Prenotazione`, `FasciaOraria`, `TipoAttivita`, `DatiNonValidiException` |
| `App` | Classe (radice) | Crea `ArchivioCsv`, `Segreteria` e `Navigatore`; non usa classi del `modello` |
| Relazioni principali | Associazioni, composizioni, aggregazioni, realizzazioni, dipendenze | Collegano gli strati come descritto nei diagrammi 1–4 |

## Commento

Questo diagramma mostra tutte le classi del progetto insieme, senza attributi né metodi, per far vedere come gli strati si collegano. I dettagli di ogni package sono nei diagrammi da 1 a 4. Abbiamo disegnato solo le relazioni principali: per ogni controller le associazioni verso tutte le interfacce che usa, come nel diagramma 4 e nella tabella della segregazione delle interfacce (design.md, §7.3), e nessuna dipendenza verso le eccezioni (tranne `SovrapposizioneException`, legata al registro che la lancia) né verso le classi di utilità dell'interfaccia. Le dipendenze «create» del `Navigatore` verso i controller delle schede sono nel diagramma 4; qui resta quella verso la finestra modale.

Seguendo le frecce dall'alto verso il basso si ritrova il percorso di ogni operazione: l'impiegato agisce su un controller, il controller chiama un'interfaccia `Gestione…`, la `Segreteria` lavora sui registri, che contengono gli oggetti del modello, e alla fine salva tramite `Archivio`. L'unica relazione tra `persistenza` e `servizi` è la realizzazione di `Archivio` da parte di `ArchivioCsv`: va dalla persistenza verso i servizi, al contrario del percorso dei dati. È il punto in cui la dipendenza è invertita, e la persistenza si può sostituire senza toccare la logica.

I registri aggregano gli oggetti del modello (rombo vuoto): li contengono, ma gli stessi oggetti sono riferiti anche dalle prenotazioni e passano per `DatiArchivio`, quindi la loro vita non dipende dal registro. La segreteria invece compone i registri (rombo pieno), perché li crea nel costruttore e nessun altro li conosce. Nel modello è riportata solo l'associazione verso il docente responsabile; quella verso i dati storici del docente è nel diagramma 1.

Il disegno complessivo conferma le scelte discusse negli altri diagrammi: nessun ciclo tra package, un solo punto di composizione (`App`, collegato a interfaccia, servizi e persistenza), relazioni dell'interfaccia solo verso le astrazioni dei servizi (sulla `Segreteria` convergono solo le tre realizzazioni, le composizioni dei registri, l'associazione con l'archivio e la creazione da parte di `App`), e un modello che non conosce nessun altro strato.
