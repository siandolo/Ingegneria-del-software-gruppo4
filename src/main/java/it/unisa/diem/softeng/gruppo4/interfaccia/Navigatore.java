package it.unisa.diem.softeng.gruppo4.interfaccia;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import it.unisa.diem.softeng.gruppo4.servizi.GestioneAule;
import it.unisa.diem.softeng.gruppo4.servizi.GestioneDocenti;
import it.unisa.diem.softeng.gruppo4.servizi.GestionePrenotazioni;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @brief Passa da una schermata all'altra e apre la finestra di nuova prenotazione.
 *
 * Carica i file FXML con un FXMLLoader a cui imposta una controller factory:
 * ogni controller riceve nel costruttore solo le interfacce Gestione… che usa
 * e il navigatore, invece di crearsi da solo le proprie dipendenze. Riceve le
 * tre interfacce per ruolo, non la Segreteria: nessuna classe del package
 * interfaccia dipende da una classe concreta dei servizi.
 */
public class Navigatore {

    // i file FXML stanno in src/main/resources, nello stesso package di questa classe
    private static final String VISTA_HOME = "Home.fxml";
    private static final String VISTA_AULE = "Aule.fxml";
    private static final String VISTA_DOCENTI = "Docenti.fxml";
    private static final String VISTA_PRENOTAZIONI = "Prenotazioni.fxml";
    private static final String VISTA_NUOVA_PRENOTAZIONE = "NuovaPrenotazione.fxml";

    // foglio di stile comune a tutte le schermate, nella stessa cartella degli FXML
    private static final String FOGLIO_STILE = "stile.css";
    // titolo della finestra modale di inserimento
    private static final String TITOLO_NUOVA_PRENOTAZIONE = "Nuova prenotazione";

    // finestra principale, di cui si sostituisce il contenuto
    private final Stage stage;
    // servizi da passare ai controller, ognuno solo a chi lo usa
    private final GestioneAule aule;
    private final GestioneDocenti docenti;
    private final GestionePrenotazioni prenotazioni;

    /**
     * @brief Crea il navigatore per la finestra principale.
     * @param[in] stage La finestra principale dell'applicazione.
     * @param[in] aule Operazioni sulle aule.
     * @param[in] docenti Operazioni sui docenti.
     * @param[in] prenotazioni Operazioni sulle prenotazioni.
     * @pre Nessun parametro è null.
     */
    public Navigatore(Stage stage, GestioneAule aule, GestioneDocenti docenti,
            GestionePrenotazioni prenotazioni) {
        this.stage = stage;
        this.aule = aule;
        this.docenti = docenti;
        this.prenotazioni = prenotazioni;
    }

    /**
     * @brief Mostra la schermata iniziale con i pulsanti Docenti, Aule e Prenotazioni (IU1).
     * @post La finestra principale mostra Home.fxml.
     */
    public void mostraHome() {
        mostra(VISTA_HOME);
    }

    /**
     * @brief Mostra la scheda delle aule.
     * @post La finestra principale mostra Aule.fxml con l'elenco aggiornato.
     */
    public void mostraAule() {
        mostra(VISTA_AULE);
    }

    /**
     * @brief Mostra la scheda dei docenti.
     * @post La finestra principale mostra Docenti.fxml con l'elenco aggiornato.
     */
    public void mostraDocenti() {
        mostra(VISTA_DOCENTI);
    }

    /**
     * @brief Mostra la scheda delle prenotazioni.
     * @post La finestra principale mostra Prenotazioni.fxml con l'elenco aggiornato.
     */
    public void mostraPrenotazioni() {
        mostra(VISTA_PRENOTAZIONI);
    }

    /**
     * @brief Apre la finestra modale di nuova prenotazione e attende che venga chiusa.
     *
     * Se aula e fascia sono indicate, il modulo è già compilato con quei dati
     * (IU9); con valori null il modulo è vuoto.
     *
     * @param[in] aulaProposta Aula da proporre, oppure null.
     * @param[in] fasciaProposta Data e orario da proporre, oppure null.
     * @return true se è stata inserita almeno una prenotazione, false se la
     *         finestra è stata chiusa senza inserire nulla.
     */
    public boolean apriNuovaPrenotazione(Aula aulaProposta, FasciaOraria fasciaProposta) {
        FXMLLoader caricatore = creaCaricatore(VISTA_NUOVA_PRENOTAZIONE);
        Parent radice = carica(caricatore, VISTA_NUOVA_PRENOTAZIONE);
        NuovaPrenotazioneController controller = caricatore.getController();
        controller.precompila(aulaProposta, fasciaProposta);

        // finestra modale: la scheda Prenotazioni resta ferma finché non si chiude
        Stage finestra = new Stage();
        finestra.initOwner(stage);
        finestra.initModality(Modality.WINDOW_MODAL);
        finestra.setTitle(TITOLO_NUOVA_PRENOTAZIONE);
        finestra.setScene(creaScena(radice));
        finestra.showAndWait();
        return controller.isInserita();
    }

    // fabbrica passata a FXMLLoader.setControllerFactory: crea il controller
    // richiesto con le sole interfacce che usa
    private Object creaController(Class<?> tipo) {
        // ogni controller riceve solo le interfacce che usa (segregazione delle interfacce)
        if (tipo == HomeController.class) {
            return new HomeController(this);
        }
        if (tipo == AuleController.class) {
            return new AuleController(aule, prenotazioni, this);
        }
        if (tipo == DocentiController.class) {
            return new DocentiController(docenti, prenotazioni, this);
        }
        if (tipo == PrenotazioniController.class) {
            return new PrenotazioniController(prenotazioni, aule, docenti, this);
        }
        if (tipo == NuovaPrenotazioneController.class) {
            return new NuovaPrenotazioneController(prenotazioni, aule, docenti);
        }
        throw new IllegalArgumentException("Controller sconosciuto: " + tipo.getName());
    }

    // sostituisce il contenuto della finestra principale con la schermata indicata
    private void mostra(String vista) {
        Parent radice = carica(creaCaricatore(vista), vista);
        if (stage.getScene() == null) {
            stage.setScene(creaScena(radice));
        } else {
            stage.getScene().setRoot(radice);
        }
    }

    private FXMLLoader creaCaricatore(String vista) {
        FXMLLoader caricatore = new FXMLLoader(getClass().getResource(vista));
        caricatore.setControllerFactory(this::creaController);
        return caricatore;
    }

    // un file FXML mancante o sbagliato è un errore del programma, non dell'impiegato
    private Parent carica(FXMLLoader caricatore, String vista) {
        try {
            return caricatore.load();
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile caricare la schermata " + vista, e);
        }
    }

    private Scene creaScena(Parent radice) {
        Scene scena = new Scene(radice);
        scena.getStylesheets().add(getClass().getResource(FOGLIO_STILE).toExternalForm());
        return scena;
    }
}
