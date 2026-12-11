package it.unisa.diem.softeng.gruppo4.interfaccia;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import it.unisa.diem.softeng.gruppo4.servizi.ArchivioException;
import it.unisa.diem.softeng.gruppo4.servizi.GestioneAule;
import it.unisa.diem.softeng.gruppo4.servizi.GestionePrenotazioni;
import it.unisa.diem.softeng.gruppo4.servizi.OperazioneNonConsentitaException;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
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
 * @brief Controller della scheda Aule (Aule.fxml).
 *
 * A sinistra mostra la ricerca con il selettore del criterio e la tabella delle
 * aule, a destra il dettaglio dell'aula selezionata con lo stato attuale e la
 * giornata (IU11, IU12), oppure il modulo di inserimento e modifica. Non
 * contiene regole del dominio: legge i campi, chiama i servizi e mostra i
 * risultati o gli errori.
 */
public class AuleController {

    private final GestioneAule aule;
    private final GestionePrenotazioni prenotazioni;
    private final Navigatore navigatore;

    // giorno mostrato nella vista giornaliera del dettaglio
    private LocalDate giornoMostrato;
    // aula in modifica nel modulo, null quando si sta inserendo una nuova aula
    private Aula aulaInModifica;
    // elenco mostrato in tabella: tutte le aule oppure il risultato dell'ultima ricerca
    private Supplier<List<Aula>> elencoMostrato;

    // voci del menu "Cerca per" (UC5)
    private static final String CRITERIO_NOME = "Nome";
    private static final String CRITERIO_CODICE = "Codice";
    private static final String CRITERIO_CAPIENZA = "Capienza minima";
    // nome del campo di ricerca nei messaggi d'errore
    private static final String CAMPO_RICERCA = "Cerca";
    // testi delle tabelle vuote (UC4 2a, UC5 3a)
    private static final String VUOTA_ARCHIVIO =
            "Nessuna aula in archivio. Usa Nuova aula per inserirne una.";
    private static final String VUOTA_RICERCA = "Nessuna aula trovata";
    private static final String VUOTA_GIORNATA = "Nessuna prenotazione in questo giorno";
    // stato dell'aula (IU11) e classi del foglio di stile che lo colorano
    private static final String TESTO_OCCUPATA = "● Occupata adesso";
    private static final String TESTO_LIBERA = "● Libera adesso";
    private static final String STILE_OCCUPATA = "occupata";
    private static final String STILE_LIBERA = "libera";
    private static final String NESSUNA_SELEZIONE = "Seleziona un'aula nell'elenco";
    // titoli delle finestre
    private static final String TITOLO_NON_CONSENTITA = "Cancellazione non consentita";
    private static final String TITOLO_CONFERMA = "Conferma cancellazione";

    // ricerca: criterio "Nome", "Codice" o "Capienza minima" e valore da cercare
    @FXML
    private ComboBox<String> criterioRicerca;
    @FXML
    private TextField campoRicerca;
    @FXML
    private TableView<Aula> tabellaAule;
    @FXML
    private TableColumn<Aula, String> colonnaCodice;
    @FXML
    private TableColumn<Aula, String> colonnaNome;
    @FXML
    private TableColumn<Aula, String> colonnaEdificio;
    @FXML
    private TableColumn<Aula, Integer> colonnaPiano;
    @FXML
    private TableColumn<Aula, Integer> colonnaCapienza;

    // dettaglio dell'aula selezionata
    @FXML
    private VBox pannelloDettaglio;
    @FXML
    private Label etichettaCodice;
    @FXML
    private Label etichettaNome;
    @FXML
    private Label etichettaEdificio;
    @FXML
    private Label etichettaPiano;
    @FXML
    private Label etichettaCapienza;
    @FXML
    private Label etichettaStato;
    @FXML
    private Button pulsanteModifica;
    @FXML
    private Button pulsanteElimina;
    @FXML
    private Label etichettaGiorno;
    @FXML
    private TableView<Prenotazione> tabellaGiornata;
    @FXML
    private TableColumn<Prenotazione, String> colonnaOrario;
    @FXML
    private TableColumn<Prenotazione, String> colonnaTipo;
    @FXML
    private TableColumn<Prenotazione, String> colonnaAttivita;
    @FXML
    private TableColumn<Prenotazione, String> colonnaDocente;

    // modulo di inserimento e modifica
    @FXML
    private VBox pannelloModulo;
    @FXML
    private Label titoloModulo;
    @FXML
    private TextField campoCodice;
    @FXML
    private TextField campoNome;
    @FXML
    private TextField campoEdificio;
    @FXML
    private TextField campoPiano;
    @FXML
    private TextField campoCapienza;

    /**
     * @brief Crea il controller con i servizi che gli servono.
     * @param[in] aule Operazioni sulle aule.
     * @param[in] prenotazioni Operazioni sulle prenotazioni, per lo stato e la vista giornaliera.
     * @param[in] navigatore Il navigatore usato per tornare alla schermata iniziale.
     * @pre I parametri non sono null.
     */
    public AuleController(GestioneAule aule, GestionePrenotazioni prenotazioni,
            Navigatore navigatore) {
        this.aule = aule;
        this.prenotazioni = prenotazioni;
        this.navigatore = navigatore;
    }

    /**
     * @brief Prepara la schermata dopo il caricamento dell'FXML.
     *
     * Collega le colonne ai dati delle aule (riordinabili con un clic
     * sull'intestazione, IU10), riempie il selettore "Cerca per" con Nome,
     * Codice e Capienza minima, mostra il dettaglio quando cambia la selezione e
     * riempie la tabella con tutte le aule ordinate per codice (FI1.8).
     * Imposta i testi delle tabelle vuote: "Nessuna aula in archivio. Usa
     * Nuova aula per inserirne una." per l'elenco completo (UC4 2a), "Nessuna
     * aula trovata" dopo una ricerca (UC5 3a), "Nessuna prenotazione in questo
     * giorno" per la giornata dell'aula.
     *
     * @post La tabella contiene tutte le aule, nessuna è selezionata e il
     *       dettaglio è vuoto.
     */
    public void initialize() {
        colonnaCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colonnaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colonnaEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colonnaPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colonnaCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
        // i codici sono unici senza maiuscole e minuscole e si ordinano allo stesso modo
        colonnaCodice.setComparator(String.CASE_INSENSITIVE_ORDER);
        colonnaOrario.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                FormatoCampi.formattaOrario(c.getValue().getFascia())));
        colonnaTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo().toString()));
        colonnaAttivita.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDenominazione()));
        colonnaDocente.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                FormatoCampi.formattaDocente(c.getValue().getDatiDocente())));

        criterioRicerca.setItems(FXCollections.observableArrayList(
                CRITERIO_NOME, CRITERIO_CODICE, CRITERIO_CAPIENZA));
        criterioRicerca.setValue(CRITERIO_NOME);
        tabellaGiornata.setPlaceholder(new Label(VUOTA_GIORNATA));
        tabellaAule.getSelectionModel().selectedItemProperty()
                .addListener((osservato, vecchia, nuova) -> mostraDettaglio(nuova));

        giornoMostrato = LocalDate.now();
        onMostraTutti();
        chiudiModulo();
        mostraDettaglio(null);
    }

    /**
     * @brief Cerca le aule con il criterio scelto in "Cerca per" (UC5, FI1.9–FI1.11).
     *
     * Legge il valore con FormatoCampi.leggiTesto, che segnala un campo vuoto
     * (UC5 2b). Con "Nome" chiama GestioneAule.cercaAulePerNome, con "Codice"
     * cercaAulaPerCodice, con "Capienza minima" legge il valore con
     * FormatoCampi.leggiInteroPositivo (UC5 2a) e chiama cercaAulePerCapienza.
     * Gli errori sono mostrati con Dialoghi.mostraDatiNonValidi e la tabella
     * resta com'è (IU3).
     *
     * @post Se il valore è valido la tabella mostra solo le aule trovate, oppure
     *       il testo "Nessuna aula trovata" (UC5 3a).
     */
    @FXML
    public void onCerca() {
        try {
            String valore = FormatoCampi.leggiTesto(campoRicerca.getText(), CAMPO_RICERCA);
            String criterio = criterioRicerca.getValue();
            if (CRITERIO_CODICE.equals(criterio)) {
                elencoMostrato = () -> aule.cercaAulaPerCodice(valore)
                        .map(Collections::singletonList).orElse(Collections.emptyList());
            } else if (CRITERIO_CAPIENZA.equals(criterio)) {
                int capienzaMinima = FormatoCampi.leggiInteroPositivo(valore, CRITERIO_CAPIENZA);
                elencoMostrato = () -> aule.cercaAulePerCapienza(capienzaMinima);
            } else {
                elencoMostrato = () -> aule.cercaAulePerNome(valore);
            }
            tabellaAule.setPlaceholder(new Label(VUOTA_RICERCA));
            aggiornaTabella();
        } catch (DatiNonValidiException e) {
            Dialoghi.mostraDatiNonValidi(e);
        }
    }

    /**
     * @brief Svuota il campo di ricerca e torna all'elenco completo delle aule (UC5 3b).
     * @post La tabella contiene tutte le aule ordinate per codice.
     */
    @FXML
    public void onMostraTutti() {
        campoRicerca.clear();
        elencoMostrato = aule::getAule;
        tabellaAule.setPlaceholder(new Label(VUOTA_ARCHIVIO));
        aggiornaTabella();
    }

    /**
     * @brief Mostra il modulo vuoto per inserire una nuova aula (pulsante "Nuova aula", UC1).
     * @post Il pannello di destra mostra il modulo con tutti i campi modificabili.
     */
    @FXML
    public void onNuovo() {
        aulaInModifica = null;
        titoloModulo.setText("Nuova aula");
        campoCodice.clear();
        campoNome.clear();
        campoEdificio.clear();
        campoPiano.clear();
        campoCapienza.clear();
        campoCodice.setDisable(false);
        apriModulo();
        campoCodice.requestFocus();
    }

    /**
     * @brief Mostra il modulo compilato con i dati dell'aula selezionata.
     * @post Il campo del codice non è modificabile (A7).
     */
    @FXML
    public void onModifica() {
        Aula aula = tabellaAule.getSelectionModel().getSelectedItem();
        if (aula == null) {
            return;
        }
        aulaInModifica = aula;
        titoloModulo.setText("Modifica aula");
        campoCodice.setText(aula.getCodice());
        campoNome.setText(aula.getNome());
        campoEdificio.setText(aula.getEdificio());
        campoPiano.setText(String.valueOf(aula.getPiano()));
        campoCapienza.setText(String.valueOf(aula.getCapienza()));
        // il codice si vede ma non si cambia (A7)
        campoCodice.setDisable(true);
        apriModulo();
        campoNome.requestFocus();
    }

    /**
     * @brief Inserisce o modifica l'aula con i dati del modulo (FI1.1–FI1.4).
     *
     * Legge piano e capienza con FormatoCampi.leggiIntero: la regola "capienza
     * maggiore di zero" la verifica solo Aula. Se i dati non sono validi mostra
     * il campo errato e il vincolo (IU3) e lascia il modulo aperto. Se il
     * salvataggio non riesce mostra con Dialoghi.mostraErrore che la modifica è
     * attiva ma non ancora salvata e che si riproverà al prossimo salvataggio o
     * alla chiusura (FI4.5).
     *
     * @post Se l'operazione riesce la tabella è aggiornata e il pannello torna al dettaglio.
     */
    @FXML
    public void onConferma() {
        String codice = aulaInModifica == null ? campoCodice.getText() : aulaInModifica.getCodice();
        try {
            int piano = FormatoCampi.leggiIntero(campoPiano.getText(), "Piano");
            int capienza = FormatoCampi.leggiIntero(campoCapienza.getText(), "Capienza");
            if (aulaInModifica == null) {
                aule.inserisciAula(codice, campoNome.getText(), campoEdificio.getText(), piano, capienza);
            } else {
                aule.modificaAula(aulaInModifica, campoNome.getText(), campoEdificio.getText(),
                        piano, capienza);
            }
            concludiModulo(codice);
        } catch (DatiNonValidiException e) {
            // il modulo resta aperto con i dati inseriti (UC1 4a, UC2 4a)
            Dialoghi.mostraDatiNonValidi(e);
        } catch (ArchivioException e) {
            // la modifica è già in memoria: si aggiorna la schermata e si avvisa (FI4.5)
            concludiModulo(codice);
            Dialoghi.mostraSalvataggioNonRiuscito(e.getMessage());
        }
    }

    /**
     * @brief Chiude il modulo senza salvare nulla.
     * @post Il pannello di destra torna al dettaglio dell'aula selezionata.
     */
    @FXML
    public void onAnnulla() {
        chiudiModulo();
        mostraDettaglio(tabellaAule.getSelectionModel().getSelectedItem());
    }

    /**
     * @brief Cancella l'aula selezionata dopo la conferma (pulsante "Elimina", UC3, IU5).
     *
     * Segue l'ordine di UC3: legge prima le prenotazioni future dell'aula con
     * GestionePrenotazioni.getPrenotazioniFutureAula; se ce ne sono indica con
     * Dialoghi.mostraPrenotazioni quante e quali sono e non cancella nulla
     * (FI1.6, A8). Altrimenti chiede conferma avvisando che verranno cancellate
     * anche le prenotazioni passate o in corso e, se l'impiegato conferma, chiama
     * GestioneAule.eliminaAula. Se questa lancia comunque
     * OperazioneNonConsentitaException mostra le prenotazioni contenute
     * nell'eccezione; una ArchivioException è segnalata come in onConferma.
     *
     * @post Se l'impiegato ha confermato e l'aula non aveva prenotazioni future,
     *       l'aula non è più in tabella.
     */
    @FXML
    public void onElimina() {
        Aula aula = tabellaAule.getSelectionModel().getSelectedItem();
        if (aula == null) {
            return;
        }
        // UC3 passo 2: con prenotazioni future non si chiede nemmeno conferma (A8)
        List<Prenotazione> future = prenotazioni.getPrenotazioniFutureAula(aula);
        if (!future.isEmpty()) {
            Dialoghi.mostraPrenotazioni(TITOLO_NON_CONSENTITA, "L'aula " + aula + " ha "
                    + (future.size() == 1 ? "1 prenotazione futura" : future.size() + " prenotazioni future")
                    + ": cancellale prima di eliminare l'aula.", future);
            return;
        }
        boolean conferma = Dialoghi.chiediConferma(TITOLO_CONFERMA, "Vuoi cancellare l'aula " + aula + "?\n"
                + "Verranno cancellate anche le sue prenotazioni passate o in corso.");
        if (!conferma) {
            return;
        }
        try {
            aule.eliminaAula(aula);
            aggiornaTabella();
        } catch (OperazioneNonConsentitaException e) {
            Dialoghi.mostraPrenotazioni(TITOLO_NON_CONSENTITA, e.getMessage(), e.getPrenotazioniFuture());
        } catch (ArchivioException e) {
            aggiornaTabella();
            Dialoghi.mostraSalvataggioNonRiuscito(e.getMessage());
        }
    }

    /**
     * @brief Mostra le prenotazioni dell'aula nel giorno precedente (IU12).
     */
    @FXML
    public void onGiornoPrecedente() {
        giornoMostrato = giornoMostrato.minusDays(1);
        aggiornaGiornata();
    }

    /**
     * @brief Mostra le prenotazioni dell'aula nel giorno successivo (IU12).
     */
    @FXML
    public void onGiornoSuccessivo() {
        giornoMostrato = giornoMostrato.plusDays(1);
        aggiornaGiornata();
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
        tabellaAule.setItems(FXCollections.observableArrayList(elencoMostrato.get()));
        // mantiene l'ordinamento scelto con un clic sull'intestazione (IU10)
        tabellaAule.sort();
    }

    // riempie il pannello di destra con i dati dell'aula, o lo svuota se aula è null
    private void mostraDettaglio(Aula aula) {
        boolean selezionata = aula != null;
        pulsanteModifica.setDisable(!selezionata);
        pulsanteElimina.setDisable(!selezionata);
        etichettaCodice.setText(selezionata ? aula.getCodice() : "");
        etichettaNome.setText(selezionata ? aula.getNome() : "");
        etichettaEdificio.setText(selezionata ? aula.getEdificio() : "");
        etichettaPiano.setText(selezionata ? String.valueOf(aula.getPiano()) : "");
        etichettaCapienza.setText(selezionata ? String.valueOf(aula.getCapienza()) : "");
        etichettaStato.getStyleClass().removeAll(STILE_OCCUPATA, STILE_LIBERA);
        if (!selezionata) {
            etichettaStato.setText(NESSUNA_SELEZIONE);
            etichettaGiorno.setText("");
            tabellaGiornata.getItems().clear();
            return;
        }
        boolean occupata = prenotazioni.isAulaOccupataOra(aula);
        etichettaStato.setText(occupata ? TESTO_OCCUPATA : TESTO_LIBERA);
        etichettaStato.getStyleClass().add(occupata ? STILE_OCCUPATA : STILE_LIBERA);
        aggiornaGiornata();
    }

    // aggiorna l'etichetta del giorno e la tabella delle prenotazioni di quel giorno
    private void aggiornaGiornata() {
        Aula aula = tabellaAule.getSelectionModel().getSelectedItem();
        if (aula == null) {
            return;
        }
        String nomeGiorno = giornoMostrato.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ITALIAN);
        etichettaGiorno.setText(nomeGiorno + " " + FormatoCampi.formattaData(giornoMostrato));
        tabellaGiornata.setItems(FXCollections.observableArrayList(
                prenotazioni.getPrenotazioniAulaNelGiorno(aula, giornoMostrato)));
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
    // seleziona l'aula, se compare nell'elenco mostrato
    private void concludiModulo(String codice) {
        chiudiModulo();
        aggiornaTabella();
        aule.cercaAulaPerCodice(codice).ifPresent(a -> tabellaAule.getSelectionModel().select(a));
        mostraDettaglio(tabellaAule.getSelectionModel().getSelectedItem());
    }
}
