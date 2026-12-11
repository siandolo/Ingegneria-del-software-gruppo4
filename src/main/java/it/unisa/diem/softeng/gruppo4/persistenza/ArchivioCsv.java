package it.unisa.diem.softeng.gruppo4.persistenza;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import it.unisa.diem.softeng.gruppo4.modello.TipoAttivita;
import it.unisa.diem.softeng.gruppo4.servizi.Archivio;
import it.unisa.diem.softeng.gruppo4.servizi.ArchivioException;
import it.unisa.diem.softeng.gruppo4.servizi.DatiArchivio;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * @brief Archivio salvato in tre file CSV di testo (UTF-8) dentro una cartella.
 *
 * I file sono aule.csv, docenti.csv e prenotazioni.csv, ognuno con una riga
 * di intestazione. Le prenotazioni si collegano ad aule e docenti tramite il
 * codice e l'e-mail attuali al momento del salvataggio. Il salvataggio passa
 * da tre file temporanei e da un file marcatore, così dopo un'interruzione
 * l'archivio torna sempre a uno stato completo e coerente: quello precedente
 * o quello nuovo (NF3, NF4).
 */
public class ArchivioCsv implements Archivio {

    /**
     * @brief Nome del file delle aule.
     */
    public static final String FILE_AULE = "aule.csv";

    /**
     * @brief Nome del file dei docenti.
     */
    public static final String FILE_DOCENTI = "docenti.csv";

    /**
     * @brief Nome del file delle prenotazioni.
     */
    public static final String FILE_PRENOTAZIONI = "prenotazioni.csv";

    // righe di intestazione dei tre file
    private static final String INTESTAZIONE_AULE = "codice;nome;edificio;piano;capienza";
    private static final String INTESTAZIONE_DOCENTI = "email;nome;cognome";
    private static final String INTESTAZIONE_PRENOTAZIONI =
            "codiceAula;emailDocente;tipo;denominazione;data;oraInizio;oraFine;"
                    + "idSerie;fineSerie;nomeStorico;cognomeStorico;emailStorica";

    // estensione dei file scritti durante il salvataggio
    private static final String ESTENSIONE_TEMPORANEO = ".tmp";
    // file vuoto che indica che i tre temporanei sono completi
    private static final String FILE_MARCATORE = "salvataggio.pronto";

    // i tre file, nell'ordine in cui si leggono e si scrivono
    private static final List<String> FILE_ARCHIVIO =
            Arrays.asList(FILE_AULE, FILE_DOCENTI, FILE_PRENOTAZIONI);
    // numero di colonne di ciascun file
    private static final int COLONNE_AULE = 5;
    private static final int COLONNE_DOCENTI = 3;
    private static final int COLONNE_PRENOTAZIONI = 12;
    // orari hh:mm; le date usano il formato ISO aaaa-mm-gg di LocalDate
    private static final DateTimeFormatter FORMATO_ORA =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);
    // segno che alcuni editor mettono all'inizio dei file UTF-8
    private static final String BOM = "﻿";

    // cartella che contiene i tre file
    private final Path cartella;

    /**
     * @brief Crea un archivio che usa i file nella cartella indicata.
     *
     * La cartella non viene letta né creata qui: se manca viene creata al primo salvataggio.
     *
     * @param[in] cartella La cartella dei file dell'archivio.
     * @pre cartella non è null.
     */
    public ArchivioCsv(Path cartella) {
        this.cartella = cartella;
    }

    /**
     * @brief Legge i tre file e ricostruisce aule, docenti e prenotazioni (FI4.2).
     *
     * Prima di leggere chiama completaSalvataggioInterrotto: se trova il
     * marcatore completa gli spostamenti rimasti, se trova solo temporanei li
     * cancella. Le entità sono create con i loro costruttori, quindi ne vengono
     * verificate le invarianti; le sovrapposizioni tra prenotazioni non vengono
     * ricontrollate.
     *
     * @return I dati letti; dati vuoti se nessuno dei tre file esiste (FI4.3).
     * @throws ArchivioException Se un file non si può leggere; se manca uno dei tre
     *         file mentre gli altri esistono; se l'intestazione di un file è diversa
     *         da quella attesa; se una riga ha un numero di campi sbagliato o
     *         virgolette non bilanciate; se un numero, una data o un orario non si
     *         leggono; se un codice d'aula o un'e-mail sono duplicati; se una
     *         prenotazione fa riferimento a un'aula o a un docente che non esiste; se
     *         un dato viola le invarianti delle entità. Il messaggio indica il nome
     *         del file e, se c'è, il numero di riga (FI4.4).
     * @post I file definitivi cambiano solo per completare un salvataggio
     *       interrotto; un archivio danneggiato non viene mai riscritto.
     */
    @Override
    public DatiArchivio carica() throws ArchivioException {
        completaSalvataggioInterrotto();
        int presenti = 0;
        for (String nome : FILE_ARCHIVIO) {
            if (Files.exists(cartella.resolve(nome))) {
                presenti++;
            }
        }
        // primo avvio: l'archivio verrà creato al primo salvataggio (FI4.3)
        if (presenti == 0) {
            return DatiArchivio.vuoto();
        }
        for (String nome : FILE_ARCHIVIO) {
            if (!Files.exists(cartella.resolve(nome))) {
                throw new ArchivioException("L'archivio è incompleto: manca il file " + nome
                        + " nella cartella " + cartella);
            }
        }
        List<Aula> aule = leggiAule(cartella.resolve(FILE_AULE));
        List<Docente> docenti = leggiDocenti(cartella.resolve(FILE_DOCENTI));
        List<Prenotazione> prenotazioni =
                leggiPrenotazioni(cartella.resolve(FILE_PRENOTAZIONI), aule, docenti);
        return new DatiArchivio(aule, docenti, prenotazioni);
    }

    /**
     * @brief Salva i dati nei tre file senza lasciarli a metà (FI4.1, NF3, NF4).
     *
     * Come primo passo chiama completaSalvataggioInterrotto, così un marcatore o
     * dei temporanei rimasti da un salvataggio precedente fallito non bloccano
     * questo salvataggio e non vengono mai promossi temporanei parziali. Poi crea
     * la cartella se manca e scrive i tre file temporanei (*.csv.tmp).
     * Quando sono tutti completi crea il file marcatore vuoto salvataggio.pronto,
     * sposta i tre temporanei sui definitivi con Files.move e ATOMIC_MOVE (se il
     * file system non lo supporta, con REPLACE_EXISTING) e infine cancella il
     * marcatore. Se l'applicazione si interrompe prima del marcatore restano i
     * file precedenti; se si interrompe dopo, carica() completa gli spostamenti.
     *
     * @param[in] dati I dati da salvare.
     * @throws ArchivioException Se la cartella o un file non si possono scrivere (FI4.5).
     * @pre dati non è null.
     * @post Se non viene lanciata l'eccezione i tre file contengono i dati salvati.
     * @post Se l'errore avviene prima della creazione del marcatore, i file
     *       definitivi precedenti restano intatti.
     */
    @Override
    public void salva(DatiArchivio dati) throws ArchivioException {
        completaSalvataggioInterrotto();
        try {
            Files.createDirectories(cartella);
        } catch (IOException e) {
            throw erroreScrittura(e);
        }
        // 1. i tre temporanei: se qualcosa va storto qui, i definitivi restano quelli di prima
        Path temporaneoAule = scriviTemporaneo(FILE_AULE, INTESTAZIONE_AULE, righeAule(dati.getAule()));
        Path temporaneoDocenti = scriviTemporaneo(FILE_DOCENTI, INTESTAZIONE_DOCENTI,
                righeDocenti(dati.getDocenti()));
        Path temporaneoPrenotazioni = scriviTemporaneo(FILE_PRENOTAZIONI, INTESTAZIONE_PRENOTAZIONI,
                righePrenotazioni(dati.getPrenotazioni()));
        // 2. il marcatore dice che i temporanei sono completi: da qui in poi il salvataggio
        //    si può sempre portare a termine, anche dopo un'interruzione
        Path marcatore = cartella.resolve(FILE_MARCATORE);
        try {
            Files.write(marcatore, new byte[0]);
        } catch (IOException e) {
            throw erroreScrittura(e);
        }
        // 3. spostamenti sui definitivi e cancellazione del marcatore
        sostituisci(temporaneoAule, FILE_AULE);
        sostituisci(temporaneoDocenti, FILE_DOCENTI);
        sostituisci(temporaneoPrenotazioni, FILE_PRENOTAZIONI);
        try {
            Files.delete(marcatore);
        } catch (IOException e) {
            throw erroreScrittura(e);
        }
    }

    // usato all'inizio di carica() e di salva(): con il marcatore completa gli
    // spostamenti; poi cancella i temporanei orfani e il marcatore
    private void completaSalvataggioInterrotto() throws ArchivioException {
        if (!Files.isDirectory(cartella)) {
            return;
        }
        Path marcatore = cartella.resolve(FILE_MARCATORE);
        // con il marcatore i temporanei sono completi e si possono promuovere
        if (Files.exists(marcatore)) {
            for (String nome : FILE_ARCHIVIO) {
                Path temporaneo = temporaneo(nome);
                if (Files.exists(temporaneo)) {
                    sostituisci(temporaneo, nome);
                }
            }
        }
        // senza marcatore i temporanei sono a metà e si buttano
        try {
            for (String nome : FILE_ARCHIVIO) {
                Files.deleteIfExists(temporaneo(nome));
            }
            Files.deleteIfExists(marcatore);
        } catch (IOException e) {
            throw new ArchivioException("Impossibile completare il salvataggio interrotto nella cartella "
                    + cartella + ": " + descrizione(e), e);
        }
    }

    // legge aule.csv, controllando intestazione, campi e codici duplicati
    private List<Aula> leggiAule(Path file) throws ArchivioException {
        List<Aula> aule = new ArrayList<>();
        Map<String, Aula> perCodice = new HashMap<>();
        for (RigaCsv riga : leggiRighe(file, INTESTAZIONE_AULE, COLONNE_AULE)) {
            Aula aula;
            try {
                aula = new Aula(riga.campo(0), riga.campo(1), riga.campo(2),
                        riga.intero(3, "piano"), riga.intero(4, "capienza"));
            } catch (DatiNonValidiException e) {
                throw riga.errore(e.getMessage());
            }
            if (perCodice.put(chiave(aula.getCodice()), aula) != null) {
                throw riga.errore("il codice " + aula.getCodice() + " è già usato da un'altra aula");
            }
            aule.add(aula);
        }
        return aule;
    }

    // legge docenti.csv, controllando intestazione, campi ed e-mail duplicate
    private List<Docente> leggiDocenti(Path file) throws ArchivioException {
        List<Docente> docenti = new ArrayList<>();
        Map<String, Docente> perEmail = new HashMap<>();
        for (RigaCsv riga : leggiRighe(file, INTESTAZIONE_DOCENTI, COLONNE_DOCENTI)) {
            Docente docente;
            try {
                docente = new Docente(riga.campo(0), riga.campo(1), riga.campo(2));
            } catch (DatiNonValidiException e) {
                throw riga.errore(e.getMessage());
            }
            if (perEmail.put(chiave(docente.getEmail()), docente) != null) {
                throw riga.errore("l'e-mail " + docente.getEmail() + " è già usata da un altro docente");
            }
            docenti.add(docente);
        }
        return docenti;
    }

    // legge prenotazioni.csv collegando ogni riga all'aula e al docente già letti
    private List<Prenotazione> leggiPrenotazioni(Path file, List<Aula> aule, List<Docente> docenti)
            throws ArchivioException {
        // le prenotazioni si ricollegano agli stessi oggetti appena letti (3.1)
        Map<String, Aula> perCodice = new HashMap<>();
        for (Aula aula : aule) {
            perCodice.put(chiave(aula.getCodice()), aula);
        }
        Map<String, Docente> perEmail = new HashMap<>();
        for (Docente docente : docenti) {
            perEmail.put(chiave(docente.getEmail()), docente);
        }
        List<Prenotazione> prenotazioni = new ArrayList<>();
        for (RigaCsv riga : leggiRighe(file, INTESTAZIONE_PRENOTAZIONI, COLONNE_PRENOTAZIONI)) {
            Aula aula = perCodice.get(chiave(riga.campo(0)));
            if (aula == null) {
                throw riga.errore("l'aula " + riga.campo(0) + " non esiste");
            }
            Docente docente = perEmail.get(chiave(riga.campo(1)));
            if (docente == null) {
                throw riga.errore("il docente con e-mail " + riga.campo(1) + " non esiste");
            }
            TipoAttivita tipo = riga.tipo(2);
            LocalDate data = riga.data(4, "data");
            LocalTime inizio = riga.ora(5, "oraInizio");
            LocalTime fine = riga.ora(6, "oraFine");
            String idSerie = riga.campo(7).isEmpty() ? null : riga.campo(7);
            LocalDate fineSerie = riga.campo(8).isEmpty() ? null : riga.data(8, "fineSerie");
            try {
                Prenotazione p = new Prenotazione(aula, docente, tipo, riga.campo(3),
                        new FasciaOraria(data, inizio, fine), idSerie, fineSerie);
                Docente storico = riga.datiStorici(9);
                if (storico != null) {
                    p.ripristinaDatiDocenteStorici(storico);
                }
                prenotazioni.add(p);
            } catch (DatiNonValidiException e) {
                throw riga.errore(e.getMessage());
            }
        }
        return prenotazioni;
    }

    // scrive intestazione e righe nel file temporaneo accanto a quello definitivo
    // e ne restituisce il percorso
    private Path scriviTemporaneo(String nomeFile, String intestazione, List<List<String>> righe)
            throws ArchivioException {
        Path temporaneo = temporaneo(nomeFile);
        try (BufferedWriter scrittore = Files.newBufferedWriter(temporaneo, StandardCharsets.UTF_8)) {
            scrittore.write(intestazione);
            scrittore.newLine();
            for (List<String> riga : righe) {
                scrittore.write(CodificaCsv.componiRiga(riga));
                scrittore.newLine();
            }
        } catch (IOException e) {
            throw erroreScrittura(e);
        }
        return temporaneo;
    }

    // sposta il temporaneo sul definitivo con ATOMIC_MOVE, oppure con REPLACE_EXISTING
    // se il file system non supporta lo spostamento atomico
    private void sostituisci(Path temporaneo, String nomeFile) throws ArchivioException {
        Path definitivo = cartella.resolve(nomeFile);
        try {
            try {
                Files.move(temporaneo, definitivo, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                // alcuni file system (ad esempio certe cartelle di rete) non lo permettono
                Files.move(temporaneo, definitivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw erroreScrittura(e);
        }
    }

    // percorso del file temporaneo che sta accanto a quello definitivo
    private Path temporaneo(String nomeFile) {
        return cartella.resolve(nomeFile + ESTENSIONE_TEMPORANEO);
    }

    // codici ed e-mail si confrontano senza spazi e senza maiuscole (A3)
    private static String chiave(String valore) {
        return valore.trim().toLowerCase(Locale.ROOT);
    }

    // legge un file, controlla l'intestazione e restituisce le righe di dati già scomposte
    private List<RigaCsv> leggiRighe(Path file, String intestazione, int colonne)
            throws ArchivioException {
        String nome = file.getFileName().toString();
        List<String> testo;
        try {
            testo = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (CharacterCodingException e) {
            throw new ArchivioException(nome + ": il file non è un testo UTF-8", e);
        } catch (IOException e) {
            throw new ArchivioException("Impossibile leggere il file " + nome + ": " + descrizione(e), e);
        }
        if (testo.isEmpty() || !testo.get(0).replace(BOM, "").equals(intestazione)) {
            throw new ArchivioException(nome + ", riga 1: l'intestazione è diversa da quella attesa ("
                    + intestazione + ")");
        }
        List<RigaCsv> righe = new ArrayList<>();
        int i = 1;
        while (i < testo.size()) {
            int numero = i + 1;
            StringBuilder record = new StringBuilder(testo.get(i));
            i++;
            // un campo tra virgolette può contenere un a capo: si uniscono le righe
            // finché le virgolette non si chiudono
            while (virgoletteAperte(record) && i < testo.size()) {
                record.append('\n').append(testo.get(i));
                i++;
            }
            // le righe vuote, ad esempio in fondo al file, non sono dati
            if (record.length() == 0) {
                continue;
            }
            List<String> campi;
            try {
                campi = CodificaCsv.scomponiRiga(record.toString());
            } catch (IllegalArgumentException e) {
                throw new ArchivioException(nome + ", riga " + numero + ": " + e.getMessage());
            }
            RigaCsv riga = new RigaCsv(nome, numero, campi);
            if (campi.size() != colonne) {
                throw riga.errore("ci sono " + campi.size() + " campi invece di " + colonne);
            }
            righe.add(riga);
        }
        return righe;
    }

    // un numero dispari di virgolette vuol dire che un campo non è ancora chiuso
    private static boolean virgoletteAperte(CharSequence testo) {
        int virgolette = 0;
        for (int i = 0; i < testo.length(); i++) {
            if (testo.charAt(i) == '"') {
                virgolette++;
            }
        }
        return virgolette % 2 != 0;
    }

    private static List<List<String>> righeAule(List<Aula> aule) {
        List<List<String>> righe = new ArrayList<>();
        for (Aula a : aule) {
            righe.add(Arrays.asList(a.getCodice(), a.getNome(), a.getEdificio(),
                    String.valueOf(a.getPiano()), String.valueOf(a.getCapienza())));
        }
        return righe;
    }

    private static List<List<String>> righeDocenti(List<Docente> docenti) {
        List<List<String>> righe = new ArrayList<>();
        for (Docente d : docenti) {
            righe.add(Arrays.asList(d.getEmail(), d.getNome(), d.getCognome()));
        }
        return righe;
    }

    private static List<List<String>> righePrenotazioni(List<Prenotazione> prenotazioni) {
        List<List<String>> righe = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            FasciaOraria fascia = p.getFascia();
            List<String> riga = new ArrayList<>(Arrays.asList(
                    p.getAula().getCodice(), p.getDocente().getEmail(), p.getTipo().name(),
                    p.getDenominazione(), fascia.getData().toString(),
                    fascia.getInizio().format(FORMATO_ORA), fascia.getFine().format(FORMATO_ORA),
                    p.isRicorrente() ? p.getIdSerie() : "",
                    p.isRicorrente() ? p.getFineSerie().toString() : ""));
            // i dati storici sono una copia diversa dal docente in elenco (A7)
            Docente dati = p.getDatiDocente();
            if (dati != p.getDocente()) {
                riga.addAll(Arrays.asList(dati.getNome(), dati.getCognome(), dati.getEmail()));
            } else {
                riga.addAll(Arrays.asList("", "", ""));
            }
            righe.add(riga);
        }
        return righe;
    }

    // errore di scrittura con un messaggio comprensibile per l'impiegato (FI4.5)
    private ArchivioException erroreScrittura(IOException e) {
        return new ArchivioException("Impossibile salvare l'archivio nella cartella " + cartella
                + ": " + descrizione(e), e);
    }

    // descrizione breve di un errore del file system
    private static String descrizione(IOException e) {
        if (e instanceof AccessDeniedException) {
            return "accesso negato a " + ((AccessDeniedException) e).getFile();
        }
        if (e instanceof FileAlreadyExistsException) {
            return "esiste già un file con il nome " + ((FileAlreadyExistsException) e).getFile();
        }
        if (e instanceof NoSuchFileException) {
            return "percorso inesistente " + ((NoSuchFileException) e).getFile();
        }
        if (e instanceof FileSystemException && ((FileSystemException) e).getReason() != null) {
            return ((FileSystemException) e).getReason();
        }
        return e.getMessage();
    }

    // una riga di dati di un file, con il numero di riga per i messaggi d'errore (FI4.4)
    private static final class RigaCsv {

        private final String file;
        private final int numero;
        private final List<String> campi;

        RigaCsv(String file, int numero, List<String> campi) {
            this.file = file;
            this.numero = numero;
            this.campi = campi;
        }

        String campo(int indice) {
            return campi.get(indice);
        }

        ArchivioException errore(String motivo) {
            return new ArchivioException(file + ", riga " + numero + ": " + motivo);
        }

        int intero(int indice, String colonna) throws ArchivioException {
            try {
                return Integer.parseInt(campo(indice).trim());
            } catch (NumberFormatException e) {
                throw errore("il valore \"" + campo(indice) + "\" della colonna " + colonna
                        + " non è un numero intero");
            }
        }

        LocalDate data(int indice, String colonna) throws ArchivioException {
            try {
                return LocalDate.parse(campo(indice).trim());
            } catch (DateTimeParseException e) {
                throw errore("il valore \"" + campo(indice) + "\" della colonna " + colonna
                        + " non è una data nel formato aaaa-mm-gg");
            }
        }

        LocalTime ora(int indice, String colonna) throws ArchivioException {
            try {
                return LocalTime.parse(campo(indice).trim(), FORMATO_ORA);
            } catch (DateTimeParseException e) {
                throw errore("il valore \"" + campo(indice) + "\" della colonna " + colonna
                        + " non è un orario nel formato hh:mm");
            }
        }

        TipoAttivita tipo(int indice) throws ArchivioException {
            try {
                return TipoAttivita.valueOf(campo(indice).trim());
            } catch (IllegalArgumentException e) {
                throw errore("il tipo di attività \"" + campo(indice) + "\" non esiste");
            }
        }

        // i tre campi storici a partire da indice: tutti presenti o tutti vuoti
        Docente datiStorici(int indice) throws ArchivioException {
            String nome = campo(indice);
            String cognome = campo(indice + 1);
            String email = campo(indice + 2);
            if (nome.isEmpty() && cognome.isEmpty() && email.isEmpty()) {
                return null;
            }
            if (nome.isEmpty() || cognome.isEmpty() || email.isEmpty()) {
                throw errore("i dati storici del docente devono essere tutti presenti o tutti vuoti");
            }
            return new Docente(email, nome, cognome);
        }
    }
}
