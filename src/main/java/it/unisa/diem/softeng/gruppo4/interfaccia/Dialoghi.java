package it.unisa.diem.softeng.gruppo4.interfaccia;

import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * @brief Finestre di avviso e di conferma usate da tutte le schermate.
 *
 * Raccoglie in un solo punto la creazione degli Alert di JavaFX, così i
 * messaggi hanno lo stesso aspetto ovunque.
 */
public final class Dialoghi {

    // testo del pulsante che chiude la finestra di scelta senza scegliere
    private static final String ANNULLA = "Annulla";
    // dimensioni della tabella delle prenotazioni nelle finestre
    private static final double LARGHEZZA_TABELLA = 640;
    private static final double ALTEZZA_TABELLA = 220;
    // larghezza minima della finestra di scelta, per mostrare per intero le opzioni
    private static final double LARGHEZZA_SCELTA = 560;

    private Dialoghi() {
        // contiene solo metodi statici
    }

    /**
     * @brief Mostra un messaggio di errore e attende che l'impiegato lo chiuda.
     * @param[in] titolo Titolo della finestra.
     * @param[in] messaggio Testo dell'errore, ad esempio il messaggio di una ArchivioException.
     */
    public static void mostraErrore(String titolo, String messaggio) {
        crea(Alert.AlertType.ERROR, titolo, messaggio).showAndWait();
    }

    /**
     * @brief Mostra quale campo è errato e quale vincolo deve rispettare (IU3).
     * @param[in] e L'eccezione con il nome del campo e il vincolo.
     */
    public static void mostraDatiNonValidi(DatiNonValidiException e) {
        // titolo con il campo, testo con il vincolo da rispettare (IU3)
        crea(Alert.AlertType.ERROR, "Dato non valido: " + e.getCampo(), e.getMessage()).showAndWait();
    }

    /**
     * @brief Chiede conferma prima di un'operazione, ad esempio una cancellazione (IU5).
     * @param[in] titolo Titolo della finestra.
     * @param[in] messaggio Descrizione di cosa verrà fatto.
     * @return true se l'impiegato conferma, false se annulla o chiude la finestra.
     */
    public static boolean chiediConferma(String titolo, String messaggio) {
        Alert finestra = crea(Alert.AlertType.CONFIRMATION, titolo, messaggio);
        finestra.getButtonTypes().setAll(ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> scelta = finestra.showAndWait();
        return scelta.isPresent() && scelta.get() == ButtonType.OK;
    }

    /**
     * @brief Mostra un messaggio seguito da un elenco di prenotazioni.
     *
     * Si usa per i conflitti di un inserimento (IU4) e per le prenotazioni future
     * che impediscono la cancellazione di un'aula o di un docente (A8). Ogni
     * prenotazione è mostrata nelle colonne data, orario, aula, docente e attività.
     *
     * @param[in] titolo Titolo della finestra.
     * @param[in] messaggio Spiegazione mostrata sopra l'elenco.
     * @param[in] prenotazioni Le prenotazioni da elencare.
     */
    public static void mostraPrenotazioni(String titolo, String messaggio,
            List<Prenotazione> prenotazioni) {
        TableView<Prenotazione> tabella = new TableView<>(FXCollections.observableArrayList(prenotazioni));
        tabella.getColumns().add(colonna("Data", p -> FormatoCampi.formattaData(p.getFascia().getData())));
        tabella.getColumns().add(colonna("Orario", p -> FormatoCampi.formattaOrario(p.getFascia())));
        tabella.getColumns().add(colonna("Aula", p -> p.getAula().toString()));
        tabella.getColumns().add(colonna("Docente", p -> FormatoCampi.formattaDocente(p.getDatiDocente())));
        tabella.getColumns().add(colonna("Attività", Prenotazione::getDenominazione));
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabella.setPrefSize(LARGHEZZA_TABELLA, ALTEZZA_TABELLA);

        Alert finestra = crea(Alert.AlertType.WARNING, titolo, messaggio);
        Label testo = new Label(messaggio);
        testo.setWrapText(true);
        finestra.getDialogPane().setContent(new VBox(10, testo, tabella));
        finestra.showAndWait();
    }

    /**
     * @brief Chiede all'impiegato di scegliere una tra più opzioni.
     *
     * Si usa in UC17 per scegliere se cancellare solo l'occorrenza selezionata
     * o tutte le occorrenze future della serie.
     *
     * @param[in] titolo Titolo della finestra.
     * @param[in] messaggio Domanda mostrata sopra le opzioni.
     * @param[in] opzioni Testi dei pulsanti, nell'ordine in cui compaiono.
     * @return L'indice dell'opzione scelta in opzioni; -1 se l'impiegato annulla o
     *         chiude la finestra.
     * @pre opzioni non è null né vuota.
     */
    public static int chiediScelta(String titolo, String messaggio, List<String> opzioni) {
        Alert finestra = crea(Alert.AlertType.CONFIRMATION, titolo, messaggio);
        List<ButtonType> pulsanti = new ArrayList<>();
        for (String opzione : opzioni) {
            pulsanti.add(new ButtonType(opzione));
        }
        finestra.getButtonTypes().setAll(pulsanti);
        finestra.getButtonTypes().add(new ButtonType(ANNULLA, ButtonBar.ButtonData.CANCEL_CLOSE));
        // i testi delle opzioni sono lunghi: la finestra si allarga per non tagliarli
        finestra.getDialogPane().setMinWidth(LARGHEZZA_SCELTA);
        for (ButtonType pulsante : finestra.getButtonTypes()) {
            Node bottone = finestra.getDialogPane().lookupButton(pulsante);
            ButtonBar.setButtonUniformSize(bottone, false);
            ((Region) bottone).setMinWidth(Region.USE_PREF_SIZE);
        }
        Optional<ButtonType> scelta = finestra.showAndWait();
        // indexOf restituisce -1 per "Annulla" e per la chiusura della finestra
        return scelta.isPresent() ? pulsanti.indexOf(scelta.get()) : -1;
    }

    /**
     * @brief Mostra un messaggio informativo e attende che l'impiegato lo chiuda.
     *
     * Si usa per gli esiti positivi, ad esempio "Inserite 14 prenotazioni", e per
     * gli avvisi che non sono errori, ad esempio "La serie non ha occorrenze future".
     *
     * @param[in] titolo Titolo della finestra.
     * @param[in] messaggio Testo del messaggio.
     */
    public static void mostraInformazione(String titolo, String messaggio) {
        crea(Alert.AlertType.INFORMATION, titolo, messaggio).showAndWait();
    }

    /**
     * @brief Avvisa che una modifica è attiva ma non è stata salvata su file (FI4.5).
     *
     * La usano tutti i controller quando un servizio lancia ArchivioException:
     * la modifica resta in memoria e verrà scritta dal prossimo salvataggio o
     * alla chiusura della finestra.
     *
     * @param[in] dettaglio Il messaggio dell'ArchivioException, con la causa dell'errore.
     */
    public static void mostraSalvataggioNonRiuscito(String dettaglio) {
        mostraErrore("Salvataggio non riuscito", "La modifica è attiva ma non è stata salvata su file:\n"
                + dettaglio + "\n\nSi riproverà al prossimo salvataggio o alla chiusura dell'applicazione.");
    }

    // finestra con titolo, intestazione e testo; si allarga per mostrare tutto il testo
    private static Alert crea(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert finestra = new Alert(tipo);
        finestra.setTitle(titolo);
        finestra.setHeaderText(titolo);
        finestra.setContentText(messaggio);
        finestra.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        return finestra;
    }

    // colonna di testo per la tabella delle prenotazioni
    private static TableColumn<Prenotazione, String> colonna(String titolo,
            Function<Prenotazione, String> valore) {
        TableColumn<Prenotazione, String> colonna = new TableColumn<>(titolo);
        colonna.setCellValueFactory(c -> new ReadOnlyStringWrapper(valore.apply(c.getValue())));
        return colonna;
    }
}
