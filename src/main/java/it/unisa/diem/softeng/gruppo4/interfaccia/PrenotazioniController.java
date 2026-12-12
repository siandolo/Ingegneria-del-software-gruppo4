package it.unisa.diem.softeng.gruppo4.interfaccia;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import it.unisa.diem.softeng.gruppo4.servizi.ArchivioException;
import it.unisa.diem.softeng.gruppo4.servizi.GestioneAule;
import it.unisa.diem.softeng.gruppo4.servizi.GestioneDocenti;
import it.unisa.diem.softeng.gruppo4.servizi.GestionePrenotazioni;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * @brief Controller della scheda Prenotazioni (Prenotazioni.fxml).
 *
 * In alto offre la ricerca delle aule disponibili in una fascia oraria, da cui
 * si può avviare direttamente una prenotazione (IU9); sotto mostra l'elenco
 * delle prenotazioni, filtrabile per aula o per docente, con i comandi di
 * inserimento e cancellazione. Non contiene regole del dominio.
 */
public class PrenotazioniController {

    private final GestionePrenotazioni prenotazioni;
    private final GestioneAule aule;
    private final GestioneDocenti docenti;
    private final Navigatore navigatore;

    // fascia dell'ultima ricerca, usata per precompilare il modulo di prenotazione
    private FasciaOraria fasciaCercata;

    // nomi dei campi nei messaggi d'errore
    private static final String CAMPO_INIZIO = "Ora di inizio";
    private static final String CAMPO_FINE = "Ora di fine";
    private static final String CAMPO_CAPIENZA = "Capienza minima";
    // voci "nessun filtro" dei due menu
    private static final String TUTTE = "Tutte";
    private static final String TUTTI = "Tutti";
    // testi delle tabelle vuote (UC16 4a, UC11 4a)
    private static final String VUOTA_PRENOTAZIONI = "Nessuna prenotazione";
    private static final String VUOTA_DISPONIBILI = "Nessuna aula disponibile";
    // simbolo delle occorrenze di una serie (IU8)
    private static final String SIMBOLO_SERIE = "↻";
    // finestre della cancellazione (UC17, UC18)
    private static final String TITOLO_ELIMINA = "Elimina prenotazione";
    private static final String TITOLO_ELIMINA_FUTURE = "Elimina occorrenze future";
    private static final String SOLO_QUESTA = "Solo questa occorrenza";
    private static final String TUTTE_FUTURE = "Tutte le occorrenze future";
    // posizione delle due opzioni nella finestra di scelta
    private static final int SCELTA_SOLO_QUESTA = 0;
    private static final int SCELTA_TUTTE_FUTURE = 1;

    // ricerca delle aule disponibili
    @FXML
    private DatePicker campoData;
    @FXML
    private TextField campoInizio;
    @FXML
    private TextField campoFine;
    @FXML
    private TextField campoCapienzaMinima;
    @FXML
    private TableView<Aula> tabellaDisponibili;
    @FXML
    private TableColumn<Aula, String> colonnaCodiceDisponibile;
    @FXML
    private TableColumn<Aula, String> colonnaNomeDisponibile;
    @FXML
    private TableColumn<Aula, String> colonnaEdificioDisponibile;
    @FXML
    private TableColumn<Aula, Integer> colonnaPianoDisponibile;
    @FXML
    private TableColumn<Aula, Integer> colonnaCapienzaDisponibile;
    @FXML
    private Button pulsantePrenotaAula;

    // filtri: la voce null della ComboBox è mostrata come "Tutte" o "Tutti"
    @FXML
    private ComboBox<Aula> filtroAula;
    @FXML
    private ComboBox<Docente> filtroDocente;

    // elenco delle prenotazioni
    @FXML
    private TableView<Prenotazione> tabellaPrenotazioni;
    @FXML
    private TableColumn<Prenotazione, String> colonnaData;
    @FXML
    private TableColumn<Prenotazione, String> colonnaOrario;
    @FXML
    private TableColumn<Prenotazione, String> colonnaAula;
    @FXML
    private TableColumn<Prenotazione, String> colonnaDocente;
    @FXML
    private TableColumn<Prenotazione, String> colonnaTipo;
    @FXML
    private TableColumn<Prenotazione, String> colonnaAttivita;
    @FXML
    private TableColumn<Prenotazione, String> colonnaSerie;
    @FXML
    private Button pulsanteElimina;

    /**
     * @brief Crea il controller con i servizi che gli servono.
     * @param[in] prenotazioni Operazioni sulle prenotazioni.
     * @param[in] aule Operazioni sulle aule, per il filtro per aula.
     * @param[in] docenti Operazioni sui docenti, per il filtro per docente.
     * @param[in] navigatore Il navigatore, per tornare indietro e aprire la nuova prenotazione.
     * @pre I parametri non sono null.
     */
    public PrenotazioniController(GestionePrenotazioni prenotazioni, GestioneAule aule,
            GestioneDocenti docenti, Navigatore navigatore) {
        this.prenotazioni = prenotazioni;
        this.aule = aule;
        this.docenti = docenti;
        this.navigatore = navigatore;
    }

    /**
     * @brief Prepara la schermata dopo il caricamento dell'FXML.
     *
     * Collega le colonne ai dati (la colonna serie mostra ↻ per le occorrenze
     * ricorrenti, IU8), riempie i filtri con le voci "Tutte"/"Tutti" più aule e
     * docenti in elenco, e abilita il pulsante "Elimina" solo quando è
     * selezionata una prenotazione. Imposta i testi delle tabelle vuote:
     * "Nessuna prenotazione" per l'elenco (UC16 4a) e "Nessuna aula disponibile"
     * per i risultati della ricerca (UC11 4a).
     *
     * @post La tabella contiene tutte le prenotazioni ordinate per data e ora (FI3.10).
     */
    public void initialize() {
        colonnaCodiceDisponibile.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colonnaNomeDisponibile.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colonnaEdificioDisponibile.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colonnaPianoDisponibile.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colonnaCapienzaDisponibile.setCellValueFactory(new PropertyValueFactory<>("capienza"));

        colonnaData.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                FormatoCampi.formattaData(c.getValue().getFascia().getData())));
        colonnaData.setComparator(Comparator.comparing(testo -> FormatoCampi.leggiData(testo, "Data")));
        colonnaOrario.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                FormatoCampi.formattaOrario(c.getValue().getFascia())));
        colonnaAula.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getAula().toString()));
        colonnaDocente.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                FormatoCampi.formattaDocente(c.getValue().getDatiDocente())));
        colonnaTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo().toString()));
        colonnaAttivita.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDenominazione()));
        colonnaSerie.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().isRicorrente() ? SIMBOLO_SERIE : ""));

        // la prima voce dei filtri è null e vale "nessun filtro"
        List<Aula> voceAule = new ArrayList<>();
        voceAule.add(null);
        voceAule.addAll(aule.getAule());
        filtroAula.setItems(FXCollections.observableArrayList(voceAule));
        filtroAula.setCellFactory(lista -> new VoceFiltro<>(TUTTE, false));
        filtroAula.setButtonCell(new VoceFiltro<>(TUTTE, true));
        List<Docente> voceDocenti = new ArrayList<>();
        voceDocenti.add(null);
        voceDocenti.addAll(docenti.getDocenti());
        filtroDocente.setItems(FXCollections.observableArrayList(voceDocenti));
        filtroDocente.setCellFactory(lista -> new VoceFiltro<>(TUTTI, false));
        filtroDocente.setButtonCell(new VoceFiltro<>(TUTTI, true));
        // i filtri non si combinano: scegliere un'aula riporta il docente su "Tutti" e viceversa
        filtroAula.valueProperty().addListener((osservato, vecchia, nuova) -> {
            if (nuova != null) {
                filtroDocente.setValue(null);
            }
        });
        filtroDocente.valueProperty().addListener((osservato, vecchio, nuovo) -> {
            if (nuovo != null) {
                filtroAula.setValue(null);
            }
        });

        tabellaPrenotazioni.setPlaceholder(new Label(VUOTA_PRENOTAZIONI));
        tabellaDisponibili.setPlaceholder(new Label(VUOTA_DISPONIBILI));
        pulsanteElimina.disableProperty().bind(
                tabellaPrenotazioni.getSelectionModel().selectedItemProperty().isNull());
        pulsantePrenotaAula.disableProperty().bind(
                tabellaDisponibili.getSelectionModel().selectedItemProperty().isNull());
        aggiornaTabella();
    }

    /**
     * @brief Cerca le aule libere nella data, nella fascia e con la capienza indicate (FI3.1).
     *
     * Legge gli orari con FormatoCampi.leggiOra; la capienza minima, se il campo
     * non è vuoto, con FormatoCampi.leggiInteroPositivo (vuoto vale 0, nessun
     * filtro). Se un campo non è valido mostra il campo errato e il vincolo
     * (IU3, UC11 3a).
     *
     * @post Se i dati sono validi la tabella dei risultati contiene le aule disponibili.
     */
    @FXML
    public void onCercaDisponibili() {
        try {
            FasciaOraria fascia = leggiFascia();
            // capienza minima facoltativa: un campo vuoto vale 0, cioè nessun filtro
            String testoCapienza = campoCapienzaMinima.getText();
            int capienzaMinima = testoCapienza == null || testoCapienza.trim().isEmpty()
                    ? 0 : FormatoCampi.leggiInteroPositivo(testoCapienza, CAMPO_CAPIENZA);
            tabellaDisponibili.setItems(FXCollections.observableArrayList(
                    prenotazioni.cercaAuleDisponibili(fascia, capienzaMinima)));
            tabellaDisponibili.sort();
            fasciaCercata = fascia;
        } catch (DatiNonValidiException e) {
            Dialoghi.mostraDatiNonValidi(e);
        }
    }

    /**
     * @brief Apre il modulo di nuova prenotazione per l'aula disponibile selezionata (IU9).
     *
     * Il modulo è già compilato con l'aula e con la fascia dell'ultima ricerca.
     *
     * @post Se è stata inserita una prenotazione, risultati ed elenco sono aggiornati.
     */
    @FXML
    public void onPrenotaAulaDisponibile() {
        Aula aula = tabellaDisponibili.getSelectionModel().getSelectedItem();
        if (aula == null || fasciaCercata == null) {
            return;
        }
        if (navigatore.apriNuovaPrenotazione(aula, fasciaCercata)) {
            aggiornaTabella();
            // l'aula appena prenotata non è più disponibile in quella fascia
            onCercaDisponibili();
        }
    }

    /**
     * @brief Applica il filtro scelto all'elenco delle prenotazioni (UC16, FI3.11, FI3.12).
     *
     * I due filtri non si combinano: scegliere un'aula riporta il filtro
     * docente su "Tutti" e viceversa. Con un'aula chiama
     * GestionePrenotazioni.getPrenotazioniAula, con un docente
     * getPrenotazioniDocente, con entrambi su "Tutte"/"Tutti" getPrenotazioni.
     *
     * @post La tabella mostra, ordinate per data e ora, solo le prenotazioni
     *       dell'aula o del docente scelto, oppure tutte.
     */
    @FXML
    public void onFiltro() {
        aggiornaTabella();
    }

    /**
     * @brief Apre il modulo vuoto di nuova prenotazione.
     * @post Se è stata inserita almeno una prenotazione l'elenco è aggiornato.
     */
    @FXML
    public void onNuovaPrenotazione() {
        if (navigatore.apriNuovaPrenotazione(null, null)) {
            aggiornaTabella();
            if (fasciaCercata != null) {
                onCercaDisponibili();
            }
        }
    }

    /**
     * @brief Cancella la prenotazione selezionata, chiedendo prima conferma (UC17, UC18, IU5).
     *
     * Se la prenotazione è singola chiede conferma mostrandone i dati e poi la
     * cancella (FI3.13). Se fa parte di una serie chiede con Dialoghi.chiediScelta
     * se cancellare "Solo questa occorrenza" o "Tutte le occorrenze future":
     * nel primo caso chiede conferma e cancella solo quella; nel secondo legge
     * le occorrenze future con GestionePrenotazioni.getOccorrenzeFuture e, se
     * non ce ne sono, segnala che la serie non ha occorrenze future; altrimenti
     * chiede conferma indicando quante sono e le date della prima e
     * dell'ultima, poi le cancella (FI3.14). Se l'impiegato annulla non cambia
     * nulla. Una ArchivioException è segnalata con Dialoghi.mostraErrore: la
     * cancellazione è attiva ma non ancora salvata e si riproverà al prossimo
     * salvataggio o alla chiusura.
     *
     * @post Se l'impiegato ha confermato, l'elenco è aggiornato.
     */
    @FXML
    public void onElimina() {
        Prenotazione selezionata = tabellaPrenotazioni.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            return;
        }
        try {
            if (!selezionata.isRicorrente()) {
                eliminaSoloQuesta(selezionata);
                return;
            }
            // UC17 2a: per una serie si chiede prima cosa cancellare
            int scelta = Dialoghi.chiediScelta(TITOLO_ELIMINA, selezionata + "\n"
                    + "La prenotazione fa parte di una serie. Cosa vuoi cancellare?",
                    Arrays.asList(SOLO_QUESTA, TUTTE_FUTURE));
            if (scelta == SCELTA_SOLO_QUESTA) {
                eliminaSoloQuesta(selezionata);
            } else if (scelta == SCELTA_TUTTE_FUTURE) {
                eliminaOccorrenzeFuture(selezionata);
            }
        } catch (ArchivioException e) {
            // la cancellazione è già in memoria (FI4.5)
            aggiornaTabella();
            Dialoghi.mostraSalvataggioNonRiuscito(e.getMessage());
        }
    }

    /**
     * @brief Torna alla schermata iniziale.
     */
    @FXML
    public void onIndietro() {
        navigatore.mostraHome();
    }

    // ricarica l'elenco delle prenotazioni con i filtri attuali
    private void aggiornaTabella() {
        Aula aula = filtroAula.getValue();
        Docente docente = filtroDocente.getValue();
        List<Prenotazione> elenco;
        if (aula != null) {
            elenco = prenotazioni.getPrenotazioniAula(aula);
        } else if (docente != null) {
            elenco = prenotazioni.getPrenotazioniDocente(docente);
        } else {
            elenco = prenotazioni.getPrenotazioni();
        }
        tabellaPrenotazioni.setItems(FXCollections.observableArrayList(elenco));
        // mantiene l'ordinamento scelto con un clic sull'intestazione (IU10)
        tabellaPrenotazioni.sort();
    }

    // legge data, ora di inizio e ora di fine dai campi di ricerca
    private FasciaOraria leggiFascia() {
        return new FasciaOraria(campoData.getValue(),
                FormatoCampi.leggiOra(campoInizio.getText(), CAMPO_INIZIO),
                FormatoCampi.leggiOra(campoFine.getText(), CAMPO_FINE));
    }

    // UC17: conferma con i dati della prenotazione, poi cancella solo quella
    private void eliminaSoloQuesta(Prenotazione prenotazione) throws ArchivioException {
        String domanda = "Vuoi cancellare questa prenotazione?\n" + prenotazione;
        if (Dialoghi.chiediConferma(TITOLO_ELIMINA, domanda)) {
            prenotazioni.eliminaPrenotazione(prenotazione);
            aggiornaTabella();
        }
    }

    // UC18: riepilogo delle occorrenze future, conferma e cancellazione
    private void eliminaOccorrenzeFuture(Prenotazione occorrenza) throws ArchivioException {
        List<Prenotazione> future = prenotazioni.getOccorrenzeFuture(occorrenza);
        if (future.isEmpty()) {
            Dialoghi.mostraInformazione(TITOLO_ELIMINA_FUTURE, "La serie non ha occorrenze future");
            return;
        }
        String prima = FormatoCampi.formattaData(future.get(0).getFascia().getData());
        String ultima = FormatoCampi.formattaData(future.get(future.size() - 1).getFascia().getData());
        String riepilogo = future.size() == 1
                ? "Sarà cancellata 1 occorrenza futura della serie \"" + occorrenza.getDenominazione()
                        + "\", quella del " + prima + "."
                : "Saranno cancellate " + future.size() + " occorrenze future della serie \""
                        + occorrenza.getDenominazione() + "\", dalla prima del " + prima
                        + " all'ultima del " + ultima + ".";
        if (Dialoghi.chiediConferma(TITOLO_ELIMINA_FUTURE, riepilogo
                + "\nLe occorrenze già iniziate o svolte restano in archivio.")) {
            prenotazioni.eliminaOccorrenzeFuture(occorrenza);
            aggiornaTabella();
        }
    }

    // voce dei menu dei filtri: la voce null si mostra come "Tutte" o "Tutti"
    private static final class VoceFiltro<T> extends ListCell<T> {

        private final String testoNessunFiltro;
        // la cella del pulsante mostra il testo anche quando non c'è una scelta
        private final boolean perPulsante;

        VoceFiltro(String testoNessunFiltro, boolean perPulsante) {
            this.testoNessunFiltro = testoNessunFiltro;
            this.perPulsante = perPulsante;
        }

        @Override
        protected void updateItem(T voce, boolean vuota) {
            super.updateItem(voce, vuota);
            if (voce != null) {
                setText(voce.toString());
            } else if (!vuota || perPulsante) {
                setText(testoNessunFiltro);
            } else {
                setText(null);
            }
        }
    }
}
