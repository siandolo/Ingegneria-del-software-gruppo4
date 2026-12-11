package it.unisa.diem.softeng.gruppo4.persistenza;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import it.unisa.diem.softeng.gruppo4.modello.TipoAttivita;
import it.unisa.diem.softeng.gruppo4.servizi.ArchivioException;
import it.unisa.diem.softeng.gruppo4.servizi.DatiArchivio;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class ArchivioCsvTest {

    private static final String INTESTAZIONE_AULE = "codice;nome;edificio;piano;capienza";
    private static final String INTESTAZIONE_DOCENTI = "email;nome;cognome";
    private static final String INTESTAZIONE_PRENOTAZIONI = "codiceAula;emailDocente;tipo;denominazione;data;"
            + "oraInizio;oraFine;idSerie;fineSerie;nomeStorico;cognomeStorico;emailStorica";

    @TempDir
    Path cartellaTemporanea;

    private Path cartella;
    private ArchivioCsv archivio;

    @BeforeEach
    public void setUp() {
        cartella = cartellaTemporanea.resolve("PrenotazioneAule");
        archivio = new ArchivioCsv(cartella);
    }

    private void scrivi(String nomeFile, String... righe) throws IOException {
        Files.createDirectories(cartella);
        Files.write(cartella.resolve(nomeFile), Arrays.asList(righe), StandardCharsets.UTF_8);
    }

    // un'aula, un docente e la riga di prenotazione indicata
    private void scriviArchivio(String rigaPrenotazione) throws IOException {
        scrivi("aule.csv", INTESTAZIONE_AULE, "A101;Aula 101;Edificio A;1;120");
        scrivi("docenti.csv", INTESTAZIONE_DOCENTI, "m.rossi@unisa.it;Mario;Rossi");
        scrivi("prenotazioni.csv", INTESTAZIONE_PRENOTAZIONI, rigaPrenotazione);
    }

    private DatiArchivio datiDiProva() {
        Aula aula = new Aula("A101", "Aula 101", "Edificio A", 1, 120);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Prenotazione serie = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi I",
                new FasciaOraria(LocalDate.of(2027, 3, 3), LocalTime.of(8, 30), LocalTime.of(10, 30)),
                "serie1", LocalDate.of(2027, 5, 26));
        Prenotazione esame = new Prenotazione(aula, docente, TipoAttivita.ESAME, "Fisica II; scritto",
                new FasciaOraria(LocalDate.of(2026, 1, 20), LocalTime.of(9, 0), LocalTime.of(12, 0)));
        // esame passato con l'e-mail che il docente aveva allora
        esame.ripristinaDatiDocenteStorici(new Docente("mario.rossi@unisa.it", "Mario", "Rossi"));
        return new DatiArchivio(Arrays.asList(aula), Arrays.asList(docente), Arrays.asList(esame, serie));
    }

    @Test
    public void testPrimoAvvio() throws ArchivioException {
        // la cartella non c'è ancora: archivio vuoto
        DatiArchivio dati = archivio.carica();
        assertTrue(dati.getAule().isEmpty());
        assertTrue(dati.getPrenotazioni().isEmpty());
    }

    @Test
    public void testSalvaECarica() throws ArchivioException {
        archivio.salva(datiDiProva());
        DatiArchivio letti = archivio.carica();
        assertEquals(1, letti.getAule().size());
        assertEquals(120, letti.getAule().get(0).getCapienza());
        assertEquals("m.rossi@unisa.it", letti.getDocenti().get(0).getEmail());

        Prenotazione esame = letti.getPrenotazioni().get(0);
        assertEquals("Fisica II; scritto", esame.getDenominazione());
        assertEquals("mario.rossi@unisa.it", esame.getDatiDocente().getEmail());
        Prenotazione serie = letti.getPrenotazioni().get(1);
        assertEquals("serie1", serie.getIdSerie());
        assertEquals(LocalDate.of(2027, 5, 26), serie.getFineSerie());
        // la prenotazione punta alla stessa aula dell'elenco
        assertSame(letti.getAule().get(0), serie.getAula());
    }

    @Test
    public void testFormatoDelFile() throws Exception {
        archivio.salva(datiDiProva());
        assertEquals(Arrays.asList(INTESTAZIONE_AULE, "A101;Aula 101;Edificio A;1;120"),
                Files.readAllLines(cartella.resolve("aule.csv"), StandardCharsets.UTF_8));
    }

    @Test
    public void testFileMancante() throws Exception {
        scrivi("aule.csv", INTESTAZIONE_AULE);
        scrivi("docenti.csv", INTESTAZIONE_DOCENTI);
        ArchivioException e = assertThrows(ArchivioException.class, archivio::carica);
        assertTrue(e.getMessage().contains("prenotazioni.csv"));
    }

    @Test
    public void testIntestazioneSbagliata() throws Exception {
        scriviArchivio("A101;m.rossi@unisa.it;LEZIONE;Analisi I;2027-03-03;08:30;10:30;;;;;");
        scrivi("aule.csv", "codice;nome;capienza", "A101;Aula 101;120");
        ArchivioException e = assertThrows(ArchivioException.class, archivio::carica);
        assertTrue(e.getMessage().startsWith("aule.csv, riga 1"));
    }

    @Test
    public void testValoreNonValido() throws Exception {
        scriviArchivio("A101;m.rossi@unisa.it;LEZIONE;Analisi I;03/03/2027;08:30;10:30;;;;;");
        ArchivioException e = assertThrows(ArchivioException.class, archivio::carica);
        // il messaggio dice file e riga
        assertTrue(e.getMessage().startsWith("prenotazioni.csv, riga 2"));
    }

    @Test
    public void testAulaInesistente() throws Exception {
        scriviArchivio("B007;m.rossi@unisa.it;LEZIONE;Analisi I;2027-03-03;08:30;10:30;;;;;");
        ArchivioException e = assertThrows(ArchivioException.class, archivio::carica);
        assertTrue(e.getMessage().contains("B007"));
    }

    @Test
    public void testCodiceDuplicato() throws Exception {
        scriviArchivio("A101;m.rossi@unisa.it;LEZIONE;Analisi I;2027-03-03;08:30;10:30;;;;;");
        scrivi("aule.csv", INTESTAZIONE_AULE, "A101;Aula 101;Edificio A;1;120", "A101;Copia;Edificio A;1;10");
        ArchivioException e = assertThrows(ArchivioException.class, archivio::carica);
        assertTrue(e.getMessage().startsWith("aule.csv, riga 3"));
    }

    @Test
    public void testSalvataggioInterrotto() throws Exception {
        archivio.salva(datiDiProva());
        // file temporanei completi e marcatore: il salvataggio va portato a termine
        scrivi("aule.csv.tmp", INTESTAZIONE_AULE, "C1;Aula C1;Edificio C;2;40");
        scrivi("docenti.csv.tmp", INTESTAZIONE_DOCENTI);
        scrivi("prenotazioni.csv.tmp", INTESTAZIONE_PRENOTAZIONI);
        scrivi("salvataggio.pronto");
        DatiArchivio letti = archivio.carica();
        assertEquals("C1", letti.getAule().get(0).getCodice());
        assertFalse(Files.exists(cartella.resolve("salvataggio.pronto")));
    }

    @Test
    public void testTemporaneoSenzaMarcatore() throws Exception {
        archivio.salva(datiDiProva());
        // temporaneo a metà: si tiene l'archivio di prima
        scrivi("aule.csv.tmp", INTESTAZIONE_AULE, "C1;Aula");
        assertEquals("A101", archivio.carica().getAule().get(0).getCodice());
        assertFalse(Files.exists(cartella.resolve("aule.csv.tmp")));
    }

    @Test
    public void testErroreDiScrittura() throws Exception {
        // al posto della cartella c'è un file
        Files.write(cartella, new byte[0]);
        assertThrows(ArchivioException.class, () -> archivio.salva(datiDiProva()));
    }
}
