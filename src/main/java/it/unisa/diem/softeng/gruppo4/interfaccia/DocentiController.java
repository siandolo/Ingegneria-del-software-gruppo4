package it.unisa.diem.softeng.gruppo4.interfaccia;

import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import it.unisa.diem.softeng.gruppo4.servizi.ArchivioException;
import it.unisa.diem.softeng.gruppo4.servizi.GestioneDocenti;
import it.unisa.diem.softeng.gruppo4.servizi.GestionePrenotazioni;
import it.unisa.diem.softeng.gruppo4.servizi.OperazioneNonConsentitaException;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

/**
 * @brief Controller della scheda Docenti (Docenti.fxml).
 *
 * A sinistra mostra la ricerca con il selettore del criterio (cognome o e-mail)
 * e la tabella dei docenti, a destra il dettaglio del docente selezionato con
 * le prenotazioni da svolgere (IU13), oppure il modulo di inserimento e modifica. Non contiene regole
 * del dominio.
 */
public class DocentiController {

    private final GestioneDocenti docenti;
    private final GestionePrenotazioni prenotazioni;
    private final Navigatore navigatore;

    // docente in modifica nel modulo, null quando si sta inserendo un nuovo docente
    private Docente docenteInModifica;
    // elenco mostrato in tabella: tutti i docenti oppure il risultato dell'ultima ricerca
    private Supplier<List<Docente>> elencoMostrato;

    // voci del menu "Cerca per" (UC10)
    private static final String CRITERIO_COGNOME = "Cognome";
    private static final String CRITERIO_EMAIL = "E-mail";
    // nome del campo di ricerca nei messaggi d'errore
    private static final String CAMPO_RICERCA = "Cerca";
    // testi delle tabelle vuote (UC9 2a, UC10 3a)
    private static final String VUOTA_ARCHIVIO =
            "Nessun docente in archivio. Usa Nuovo docente per inserirne uno.";
    private static final String VUOTA_RICERCA = "Nessun docente trovato";
    private static final String VUOTA_DA_SVOLGERE = "Nessuna prenotazione da svolgere";
    // simbolo delle occorrenze di una serie (IU8)
    private static final String SIMBOLO_SERIE = "↻";
    // titoli delle finestre
    private static final String TITOLO_NON_CONSENTITA = "Cancellazione non consentita";
    private static final String TITOLO_CONFERMA = "Conferma cancellazione";

    // ricerca: criterio "Cognome" o "E-mail" e valore da cercare
    @FXML
    private ComboBox<String> criterioRicerca;
    @FXML
    private TextField campoRicerca;
    @FXML
    private TableView<Docente> tabellaDocenti;
    @FXML
    private TableColumn<Docente, String> colonnaCognome;
    @FXML
    private TableColumn<Docente, String> colonnaNome;
    @FXML
    private TableColumn<Docente, String> colonnaEmail;

    // dettaglio del docente selezionato
    @FXML
    private VBox pannelloDettaglio;
    @FXML
    private Label etichettaCognome;
    @FXML
    private Label etichettaNome;
    @FXML
    private Label etichettaEmail;
    @FXML
    private Button pulsanteModifica;
    @FXML
    private Button pulsanteElimina;
    @FXML
    private TableView<Prenotazione> tabellaDaSvolgere;
    @FXML
    private TableColumn<Prenotazione, String> colonnaData;
    @FXML
    private TableColumn<Prenotazione, String> colonnaOrario;
    @FXML
    private TableColumn<Prenotazione, String> colonnaAula;
    @FXML
    private TableColumn<Prenotazione, String> colonnaTipo;
    @FXML
    private TableColumn<Prenotazione, String> colonnaAttivita;
    // ↻ per le occorrenze di una serie (IU8)
    @FXML
    private TableColumn<Prenotazione, String> colonnaSerie;

    // modulo di inserimento e modifica
    @FXML
    private VBox pannelloModulo;
    @FXML
    private Label titoloModulo;
    @FXML
    private TextField campoEmail;
    @FXML
    private TextField campoNome;
    @FXML
    private TextField campoCognome;

    /**
     * @brief Crea il controller con i servizi che gli servono.
     * @param[in] docenti Operazioni sui docenti.
     * @param[in] prenotazioni Operazioni sulle prenotazioni, per le prenotazioni da svolgere.
     * @param[in] navigatore Il navigatore usato per tornare alla schermata iniziale.
     * @pre I parametri non sono null.
     */
    public DocentiController(GestioneDocenti docenti, GestionePrenotazioni prenotazioni,
            Navigatore navigatore) {
        this.docenti = docenti;
        this.prenotazioni = prenotazioni;
        this.navigatore = navigatore;
    }

    /**
     * @brief Prepara la schermata dopo il caricamento dell'FXML.
     *
     * Collega le colonne ai dati dei docenti (IU10), riempie il selettore "Cerca
     * per" con Cognome ed E-mail, mostra il dettaglio quando cambia la selezione
     * e riempie la tabella con tutti i docenti in ordine alfabetico (FI2.8).
     * Imposta i testi delle tabelle vuote: "Nessun docente in archivio. Usa
     * Nuovo docente per inserirne uno." per l'elenco completo (UC9 2a),
     * "Nessun docente trovato" dopo una ricerca (UC10 3a), "Nessuna prenotazione
     * da svolgere" per il dettaglio.
     *
     * @post La tabella contiene tutti i docenti e il dettaglio è vuoto.
     */
    public void initialize() {
        colonnaCognome.setCellValueFactory(new PropertyValueFactory<>("cognome"));
        colonnaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colonnaEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        // l'ordine alfabetico non distingue maiuscole e minuscole anche quando si riordina (FI2.8)
        colonnaCognome.setComparator(String.CASE_INSENSITIVE_ORDER);
        colonnaNome.setComparator(String.CASE_INSENSITIVE_ORDER);

        colonnaData.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                FormatoCampi.formattaData(c.getValue().getFascia().getData())));
        colonnaData.setComparator(Comparator.comparing(testo -> FormatoCampi.leggiData(testo, "Data")));
        colonnaOrario.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                FormatoCampi.formattaOrario(c.getValue().getFascia())));
        colonnaAula.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getAula().toString()));
        colonnaTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo().toString()));
        colonnaAttivita.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDenominazione()));
        colonnaSerie.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().isRicorrente() ? SIMBOLO_SERIE : ""));

        criterioRicerca.setItems(FXCollections.observableArrayList(CRITERIO_COGNOME, CRITERIO_EMAIL));
        criterioRicerca.setValue(CRITERIO_COGNOME);
        tabellaDaSvolgere.setPlaceholder(new Label(VUOTA_DA_SVOLGERE));
        tabellaDocenti.getSelectionModel().selectedItemProperty()
                .addListener((osservato, vecchio, nuovo) -> mostraDettaglio(nuovo));

        onMostraTutti();
        chiudiModulo();
        mostraDettaglio(null);
    }

    /**
     * @brief Cerca i docenti con il criterio scelto in "Cerca per" (UC10, FI2.9, FI2.10).
     *
     * Legge il valore con FormatoCampi.leggiTesto, che segnala un campo vuoto
     * con Dialoghi.mostraDatiNonValidi lasciando la tabella com'è (UC10 2a, IU3).
     * Con "Cognome" chiama GestioneDocenti.cercaDocentiPerCognome, con "E-mail"
     * cercaDocentePerEmail.
     *
     * @post Se il valore non è vuoto la tabella mostra solo i docenti trovati,
     *       oppure il testo "Nessun docente trovato" (UC10 3a).
     */
    @FXML
    public void onCerca() {
        try {
            String valore = FormatoCampi.leggiTesto(campoRicerca.getText(), CAMPO_RICERCA);
            if (CRITERIO_EMAIL.equals(criterioRicerca.getValue())) {
                elencoMostrato = () -> docenti.cercaDocentePerEmail(valore)
                        .map(Collections::singletonList).orElse(Collections.emptyList());
            } else {
                elencoMostrato = () -> docenti.cercaDocentiPerCognome(valore);
            }
            tabellaDocenti.setPlaceholder(new Label(VUOTA_RICERCA));
            aggiornaTabella();
        } catch (DatiNonValidiException e) {
            Dialoghi.mostraDatiNonValidi(e);
        }
    }

    /**
     * @brief Svuota il campo di ricerca e torna all'elenco completo dei docenti (UC10 3b).
     * @post La tabella contiene tutti i docenti in ordine alfabetico.
     */
    @FXML
    public void onMostraTutti() {
        campoRicerca.clear();
        elencoMostrato = docenti::getDocenti;
        tabellaDocenti.setPlaceholder(new Label(VUOTA_ARCHIVIO));
        aggiornaTabella();
    }

    /**
     * @brief Mostra il modulo vuoto per inserire un nuovo docente (pulsante "Nuovo docente", UC6).
     * @post Il pannello di destra mostra il modulo con i campi vuoti.
     */
    @FXML
    public void onNuovo() {
        docenteInModifica = null;
        titoloModulo.setText("Nuovo docente");
        campoEmail.clear();
        campoNome.clear();
        campoCognome.clear();
        apriModulo();
        campoEmail.requestFocus();
    }

    /**
     * @brief Mostra il modulo compilato con i dati del docente selezionato.
     * @post Tutti i campi, compresa l'e-mail, sono modificabili (A7).
     */
    @FXML
    public void onModifica() {
        Docente docente = tabellaDocenti.getSelectionModel().getSelectedItem();
        if (docente == null) {
            return;
        }
        docenteInModifica = docente;
        titoloModulo.setText("Modifica docente");
        campoEmail.setText(docente.getEmail());
        campoNome.setText(docente.getNome());
        campoCognome.setText(docente.getCognome());
        apriModulo();
        campoEmail.requestFocus();
    }

    /**
     * @brief Inserisce o modifica il docente con i dati del modulo (FI2.1–FI2.4).
     *
     * Se i dati non sono validi mostra il campo errato e il vincolo (IU3) e
     * lascia il modulo aperto. Se il salvataggio non riesce mostra con
     * Dialoghi.mostraErrore che la modifica è attiva ma non ancora salvata e che
     * si riproverà al prossimo salvataggio o alla chiusura (FI4.5).
     *
     * @post Se l'operazione riesce la tabella è aggiornata e il pannello torna al dettaglio.
     */
    @FXML
    public void onConferma() {
        // dopo l'operazione il docente si ritrova con l'e-mail inserita, che è unica
        String email = campoEmail.getText();
        try {
            if (docenteInModifica == null) {
                docenti.inserisciDocente(email, campoNome.getText(), campoCognome.getText());
            } else {
                docenti.modificaDocente(docenteInModifica, email, campoNome.getText(),
                        campoCognome.getText());
            }
            concludiModulo(email);
        } catch (DatiNonValidiException e) {
            // il modulo resta aperto con i dati inseriti (UC6 4a, UC7 4a)
            Dialoghi.mostraDatiNonValidi(e);
        } catch (ArchivioException e) {
            // la modifica è già in memoria: si aggiorna la schermata e si avvisa (FI4.5)
            concludiModulo(email);
            Dialoghi.mostraSalvataggioNonRiuscito(e.getMessage());
        }
    }

    /**
     * @brief Chiude il modulo senza salvare nulla.
     * @post Il pannello di destra torna al dettaglio del docente selezionato.
     */
    @FXML
    public void onAnnulla() {
        chiudiModulo();
        mostraDettaglio(tabellaDocenti.getSelectionModel().getSelectedItem());
    }

    /**
     * @brief Cancella il docente selezionato dopo la conferma (pulsante "Elimina", UC8, IU5).
     *
     * Segue l'ordine di UC8: legge prima le prenotazioni future del docente con
     * GestionePrenotazioni.getPrenotazioniFutureDocente; se ce ne sono indica con
     * Dialoghi.mostraPrenotazioni quante e quali sono e non cancella nulla
     * (FI2.6, A8). Altrimenti chiede conferma avvisando che verranno cancellate
     * anche le prenotazioni passate o in corso e, se l'impiegato conferma, chiama
     * GestioneDocenti.eliminaDocente. Se questa lancia comunque
     * OperazioneNonConsentitaException mostra le prenotazioni contenute
     * nell'eccezione; una ArchivioException è segnalata come in onConferma.
     *
     * @post Se l'impiegato ha confermato e il docente non aveva prenotazioni future,
     *       il docente non è più in tabella.
     */
    @FXML
    public void onElimina() {
        Docente docente = tabellaDocenti.getSelectionModel().getSelectedItem();
        if (docente == null) {
            return;
        }
        // UC8 passo 2: con prenotazioni future non si chiede nemmeno conferma (A8)
        List<Prenotazione> future = prenotazioni.getPrenotazioniFutureDocente(docente);
        String nome = FormatoCampi.formattaDocente(docente);
        if (!future.isEmpty()) {
            Dialoghi.mostraPrenotazioni(TITOLO_NON_CONSENTITA, "Il docente " + nome + " ha "
                    + (future.size() == 1 ? "1 prenotazione futura" : future.size() + " prenotazioni future")
                    + ": cancellale prima di eliminare il docente.", future);
            return;
        }
        boolean conferma = Dialoghi.chiediConferma(TITOLO_CONFERMA, "Vuoi cancellare il docente " + nome
                + " (" + docente.getEmail() + ")?\n"
                + "Verranno cancellate anche le sue prenotazioni passate o in corso.");
        if (!conferma) {
            return;
        }
        try {
            docenti.eliminaDocente(docente);
            aggiornaTabella();
        } catch (OperazioneNonConsentitaException e) {
            Dialoghi.mostraPrenotazioni(TITOLO_NON_CONSENTITA, e.getMessage(), e.getPrenotazioniFuture());
        } catch (ArchivioException e) {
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

    // ricarica la tabella: elenco completo o ultima ricerca fatta
    private void aggiornaTabella() {
        tabellaDocenti.setItems(FXCollections.observableArrayList(elencoMostrato.get()));
        // mantiene l'ordinamento scelto con un clic sull'intestazione (IU10)
        tabellaDocenti.sort();
    }

    // riempie il pannello di destra con i dati del docente, o lo svuota se docente è null
    private void mostraDettaglio(Docente docente) {
        boolean selezionato = docente != null;
        pulsanteModifica.setDisable(!selezionato);
        pulsanteElimina.setDisable(!selezionato);
        etichettaCognome.setText(selezionato ? docente.getCognome() : "");
        etichettaNome.setText(selezionato ? docente.getNome() : "");
        etichettaEmail.setText(selezionato ? docente.getEmail() : "");
        if (selezionato) {
            tabellaDaSvolgere.setItems(FXCollections.observableArrayList(
                    prenotazioni.getPrenotazioniDaSvolgere(docente)));
        } else {
            tabellaDaSvolgere.getItems().clear();
        }
    }

    // nasconde il dettaglio e mostra il modulo
    private void apriModulo() {
        pannelloDettaglio.setVisible(false);
        pannelloDettaglio.setManaged(false);
        pannelloModulo.setVisible(true);
        pannelloModulo.setManaged(true);
    }

    // nasconde il modulo e torna al dettaglio
    private void chiudiModulo() {
        pannelloModulo.setVisible(false);
        pannelloModulo.setManaged(false);
        pannelloDettaglio.setVisible(true);
        pannelloDettaglio.setManaged(true);
    }

    // dopo un inserimento o una modifica: chiude il modulo, ricarica la tabella e
    // seleziona il docente, se compare nell'elenco mostrato
    private void concludiModulo(String email) {
        chiudiModulo();
        aggiornaTabella();
        docenti.cercaDocentePerEmail(email).ifPresent(d -> tabellaDocenti.getSelectionModel().select(d));
        mostraDettaglio(tabellaDocenti.getSelectionModel().getSelectedItem());
    }
}
