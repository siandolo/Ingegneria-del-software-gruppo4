# Schermata 1 – Schermata iniziale

![Wireframe della schermata iniziale](schermata-1-home.png)

Sorgente: [`schermata-1-home.puml`](schermata-1-home.puml)

## Elementi

| Elemento | Funzione | Requisito |
|---|---|---|
| Titolo "Prenotazione Aule" | Identifica l'applicazione | NF6 |
| Pulsante "Docenti" | `HomeController.onDocenti()` → `Navigatore.mostraDocenti()`: apre la scheda Docenti | IU1, NF5 |
| Pulsante "Aule" | `HomeController.onAule()` → `Navigatore.mostraAule()`: apre la scheda Aule | IU1, NF5 |
| Pulsante "Prenotazioni" | `HomeController.onPrenotazioni()` → `Navigatore.mostraPrenotazioni()`: apre la scheda Prenotazioni | IU1, NF5 |

## Commento

La schermata riprende la bozza "scheda di presentazione": tre pulsanti grandi, uno per sezione, al centro della finestra. Ogni sezione si raggiunge con un clic (IU1) e da lì ogni funzionalità richiede al massimo altri due clic (NF5): per esempio Prenotazioni → Nuova prenotazione → Conferma.

Questa schermata è la finestra principale e offre le tre sezioni, ciascuna a un clic, come chiede IU1. La navigazione segue le bozze: invece delle schede (`TabPane`), citate da IU1 solo come esempio, il `Navigatore` sostituisce il contenuto della finestra, così ogni sezione ha tutto lo spazio per l'elenco e il dettaglio affiancati. Ogni scheda ha in alto il pulsante "indietro" che riporta qui (`Navigatore.mostraHome()`).

`HomeController` dipende solo dal `Navigatore`: la schermata non mostra dati e quindi non riceve nessuna interfaccia di servizio.
