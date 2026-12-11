package it.unisa.diem.softeng.gruppo4;

import it.unisa.diem.softeng.gruppo4.interfaccia.Dialoghi;
import it.unisa.diem.softeng.gruppo4.interfaccia.Navigatore;
import it.unisa.diem.softeng.gruppo4.persistenza.ArchivioCsv;
import it.unisa.diem.softeng.gruppo4.servizi.ArchivioException;
import it.unisa.diem.softeng.gruppo4.servizi.Segreteria;
import java.nio.file.Paths;
import java.time.Clock;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

/**
 * @brief Applicazione JavaFX per la prenotazione delle aule.
 *
 * È il punto di composizione: l'unica classe che conosce le implementazioni
 * concrete. Crea l'archivio su file, la segreteria e il navigatore, li collega
 * e mostra la schermata iniziale.
 */
public class App extends Application {

    /**
     * @brief Titolo mostrato nella barra della finestra principale.
     */
    public static final String TITOLO = "Prenotazione Aule";

    /**
     * @brief Larghezza iniziale della finestra principale, in pixel.
     */
    public static final double LARGHEZZA = 1000;

    /**
     * @brief Altezza iniziale della finestra principale, in pixel.
     */
    public static final double ALTEZZA = 650;

    /**
     * @brief Nome della cartella dell'archivio, nella home dell'utente (NF11).
     */
    public static final String CARTELLA_ARCHIVIO = "PrenotazioneAule";

    // serve alla richiesta di chiusura per salvare le modifiche rimaste in memoria
    private Segreteria segreteria;

    /**
     * @brief Compone gli oggetti dell'applicazione e mostra la schermata iniziale.
     *
     * Crea ArchivioCsv sulla cartella CARTELLA_ARCHIVIO della home dell'utente e
     * Segreteria con Clock.systemDefaultZone(), poi chiama Segreteria.carica()
     * (FI4.2, FI4.3). Se il caricamento lancia ArchivioException chiede con
     * Dialoghi.chiediConferma se proseguire con un archivio vuoto, avvisando che
     * i file attuali verranno sovrascritti alla prima modifica; se l'impiegato
     * rifiuta chiude l'applicazione (FI4.4). Crea poi il Navigatore con le tre
     * interfacce della segreteria, imposta la richiesta di chiusura della
     * finestra e mostra la schermata iniziale.
     *
     * @param[in] stage La finestra fornita da JavaFX all'avvio.
     * @post La finestra principale mostra la schermata iniziale, con titolo
     *       TITOLO e dimensioni LARGHEZZA x ALTEZZA, oppure l'applicazione è
     *       chiusa perché l'impiegato non ha voluto proseguire.
     */
    @Override
    public void start(Stage stage) {
        ArchivioCsv archivio = new ArchivioCsv(Paths.get(System.getProperty("user.home"), CARTELLA_ARCHIVIO));
        segreteria = new Segreteria(archivio, Clock.systemDefaultZone());
        try {
            segreteria.carica();
        } catch (ArchivioException e) {
            // archivio danneggiato: i file non si toccano senza il consenso dell'impiegato (FI4.4)
            boolean prosegui = Dialoghi.chiediConferma("Archivio non leggibile",
                    "Non è stato possibile leggere l'archivio:\n" + e.getMessage()
                    + "\n\nPremi OK per proseguire con un archivio vuoto: i file attuali verranno "
                    + "sovrascritti alla prima modifica.\nPremi Annulla per chiudere l'applicazione "
                    + "senza modificare i file.");
            if (!prosegui) {
                Platform.exit();
                return;
            }
        }
        Navigatore navigatore = new Navigatore(stage, segreteria, segreteria, segreteria);
        stage.setTitle(TITOLO);
        stage.setWidth(LARGHEZZA);
        stage.setHeight(ALTEZZA);
        stage.setOnCloseRequest(this::onRichiestaChiusura);
        navigatore.mostraHome();
        stage.show();
    }

    /**
     * @brief Avvia l'applicazione JavaFX.
     * @param[in] args Argomenti da riga di comando (non utilizzati).
     */
    public static void main(String[] args) {
        launch(args);
    }

    // alla chiusura: se ci sono modifiche non salvate prova Segreteria.salva();
    // se fallisce chiede se chiudere comunque, altrimenti consuma l'evento
    private void onRichiestaChiusura(WindowEvent evento) {
        if (!segreteria.haModificheNonSalvate()) {
            return;
        }
        try {
            segreteria.salva();
        } catch (ArchivioException e) {
            boolean chiudi = Dialoghi.chiediConferma("Modifiche non salvate",
                    "Le ultime modifiche non sono state salvate su file:\n" + e.getMessage()
                    + "\n\nVuoi chiudere comunque? Le modifiche non salvate andranno perse.");
            if (!chiudi) {
                // la finestra resta aperta
                evento.consume();
            }
        }
    }
}
