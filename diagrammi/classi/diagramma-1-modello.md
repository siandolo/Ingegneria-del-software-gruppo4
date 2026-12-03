# Diagramma 1 – Package modello

![Diagramma delle classi del package modello](diagramma-1-modello.png)

Sorgente: [`diagramma-1-modello.puml`](diagramma-1-modello.puml)

## Elementi rappresentati

| Elemento | Tipo | Descrizione |
|---|---|---|
| `Aula` | Classe | Aula con codice (non modificabile), nome, edificio, piano e capienza; verifica le proprie invarianti (ED1, A12) |
| `Docente` | Classe | Docente con e-mail, nome e cognome; offre la copia per i dati storici e l'ordinamento alfabetico (ED2, A13) |
| `FasciaOraria` | Classe (valore immutabile) | Data, ora di inizio e ora di fine; contiene la regola della sovrapposizione con fine esclusa (A4) |
| `Prenotazione` | Classe | Collega aula, docente, tipo, denominazione e fascia; per le serie conserva id e data di termine (ED3, ED4) |
| `TipoAttivita` | Enumerazione | Lezione, Esame, Seminario, Altro, con l'etichetta mostrata nell'interfaccia (ED5, A11) |
| `DatiNonValidiException` | Eccezione non controllata | Indica il campo errato e il vincolo da rispettare (IU3) |
| `java.lang.Comparable<FasciaOraria>`, `java.lang.RuntimeException` | Elementi della libreria Java | Mostrati in grigio con il nome qualificato, fuori dal package |
| `-aula`, `-docente`, `-datiDocenteStorici`, `-fascia`, `-tipo` | Associazioni | Attributi privati di `Prenotazione` rappresentati come associazioni, con molteplicità e nome di ruolo; `-fascia` e `-datiDocenteStorici` sono composizioni |
| «throws» | Dipendenza | Costruttori e metodi `modifica` lanciano `DatiNonValidiException` |

## Commento

Gli attributi di tipo primitivo o `String` sono scritti dentro le classi; quelli che riferiscono altre classi del modello sono rappresentati solo come associazioni, con il nome dell'attributo come ruolo, per non ripeterli due volte. `{readOnly}` indica un attributo `final`, gli elementi sottolineati sono statici.

**Responsabilità e coesione.** Ogni classe custodisce i propri dati e le proprie regole di validità: i costruttori e i metodi `modifica` controllano tutti i campi prima di cambiare qualcosa, quindi un oggetto non è mai in uno stato non valido (robustezza). La coesione di tutte le classi del package è **funzionale** (tabella in design.md, §7.1): `Aula` e `Docente` gestiscono solo i propri dati, `FasciaOraria` solo il confronto tra intervalli di tempo, `Prenotazione` solo il legame tra gli altri elementi e le domande sul tempo (`isFutura`, `isConclusa`, `confliggeCon`). La regola della sovrapposizione è scritta una sola volta in `FasciaOraria.siSovrapponeA` e viene usata sia nella ricerca delle aule libere sia nel controllo dei conflitti (DRY).

**Associazioni.** Ogni prenotazione ha esattamente un'aula, un docente responsabile, una fascia e un tipo. La fascia è legata da composizione perché è un valore immutabile che appartiene alla prenotazione. Aula e docente sono invece oggetti condivisi: la prenotazione tiene un riferimento allo stesso oggetto presente in elenco. In questo modo una modifica all'aula si vede subito in tutte le sue prenotazioni (FI1.12) senza codice aggiuntivo. Per il docente la regola è diversa (A7): le prenotazioni già svolte devono conservare i dati di allora. Per questo esiste la seconda associazione, `0..1 datiDocenteStorici`, che la segreteria riempie con `congelaDatiDocente()` (che usa `Docente.copia()`) alla prima modifica del docente successiva all'inizio della prenotazione; `getDatiDocente()` restituisce i dati storici se ci sono, altrimenti quelli attuali. La copia storica appartiene a una sola prenotazione e non è condivisa con l'elenco dei docenti: per questo è una composizione con molteplicità 1 dal lato di `Prenotazione`. Il docente responsabile resta sempre quello in elenco, così i filtri per docente e il controllo dei conflitti funzionano anche dopo una modifica.

**Scelte di semplicità.** `Aula` e `Docente` non ridefiniscono `equals` e `hashCode`: l'identità è quella dell'oggetto (l'e-mail del docente può cambiare e non può fare da chiave), e l'unicità di codice ed e-mail è controllata dai registri. `FasciaOraria` invece è un valore e si confronta per contenuto. `Prenotazione` non ha metodi per cambiare aula, docente, tipo o fascia, perché una prenotazione si cancella e si reinserisce (A6): meno metodi da scrivere e da collaudare (YAGNI). L'eccezione `DatiNonValidiException` è non controllata perché segnala dati di ingresso sbagliati, non un problema dell'ambiente; l'interfaccia la cattura comunque in modo esplicito per mostrare il campo e il messaggio.

**Accoppiamento.** Il package non dipende da nessun altro. Le classi si scambiano oggetti del modello e tipi di `java.time` (accoppiamento **per dati** e **per timbro**, ad esempio `confliggeCon(Prenotazione)`), senza flag di controllo né dati globali.
