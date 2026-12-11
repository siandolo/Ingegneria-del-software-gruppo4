package it.unisa.diem.softeng.gruppo4;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import it.unisa.diem.softeng.gruppo4.modello.TipoAttivita;
import it.unisa.diem.softeng.gruppo4.persistenza.ArchivioCsv;
import it.unisa.diem.softeng.gruppo4.servizi.ArchivioException;
import it.unisa.diem.softeng.gruppo4.servizi.Segreteria;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Segreteria e ArchivioCsv insieme, come quando si usa l'applicazione:
// "riavviare" vuol dire creare una nuova Segreteria sugli stessi file
public class IntegrazioneTest {

    private static final Clock PRIMO_MARZO = orologio(LocalDateTime.of(2027, 3, 1, 10, 0));
    private static final Clock DIECI_MARZO = orologio(LocalDateTime.of(2027, 3, 10, 12, 0));

    @TempDir
    Path cartellaTemporanea;

    private Path cartella;

    private static Clock orologio(LocalDateTime istante) {
        return Clock.fixed(istante.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    }

    private Segreteria avvia(Clock orologio) throws ArchivioException {
        Segreteria s = new Segreteria(new ArchivioCsv(cartella), orologio);
        s.carica();
        return s;
    }

    @BeforeEach
    public void setUp() throws Exception {
        cartella = cartellaTemporanea.resolve("PrenotazioneAule");
        // archivio di partenza: un'aula, un docente e una lezione ogni lunedì per quattro settimane
        Segreteria s = avvia(PRIMO_MARZO);
        Aula aula = s.inserisciAula("A101", "Aula 101", "Edificio A", 1, 120);
        Docente docente = s.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
        FasciaOraria prima = new FasciaOraria(LocalDate.of(2027, 3, 1), LocalTime.of(11, 0), LocalTime.of(13, 0));
        s.inserisciPrenotazioneRicorrente(aula, docente, TipoAttivita.LEZIONE, "Analisi I", prima,
                LocalDate.of(2027, 3, 22));
    }

    @Test
    public void testDatiDopoIlRiavvio() throws Exception {
        Segreteria s = avvia(PRIMO_MARZO);
        assertEquals(1, s.getAule().size());
        assertEquals(1, s.getDocenti().size());
        List<Prenotazione> lezioni = s.getPrenotazioni();
        assertEquals(4, lezioni.size());
        // le quattro lezioni sono ancora la stessa serie
        assertEquals(4, s.getOccorrenzeFuture(lezioni.get(0)).size());
    }

    @Test
    public void testModificaDocenteDopoIlRiavvio() throws Exception {
        // il 10 marzo le lezioni dell'1 e dell'8 sono passate
        Segreteria s = avvia(DIECI_MARZO);
        s.modificaDocente(s.getDocenti().get(0), "mario.rossi@unisa.it", "Mario", "Rossi");

        List<Prenotazione> lezioni = avvia(DIECI_MARZO).getPrenotazioni();
        assertEquals("m.rossi@unisa.it", lezioni.get(0).getDatiDocente().getEmail());
        assertEquals("m.rossi@unisa.it", lezioni.get(1).getDatiDocente().getEmail());
        assertEquals("mario.rossi@unisa.it", lezioni.get(2).getDatiDocente().getEmail());
    }

    @Test
    public void testArchivioDanneggiato() throws Exception {
        Path aule = cartella.resolve("aule.csv");
        Files.write(aule, Arrays.asList("codice;nome;edificio;piano;capienza", "A101;Aula 101;Edificio A;1;-5"),
                StandardCharsets.UTF_8);
        byte[] prima = Files.readAllBytes(aule);
        Segreteria s = new Segreteria(new ArchivioCsv(cartella), PRIMO_MARZO);
        assertThrows(ArchivioException.class, s::carica);
        // il file non viene toccato
        assertArrayEquals(prima, Files.readAllBytes(aule));
    }

    @Test
    public void testSalvataggioFallitoERipresa() throws Exception {
        Path altraCartella = cartellaTemporanea.resolve("NonScrivibile");
        // al posto della cartella c'è un file, quindi il salvataggio fallisce
        Files.write(altraCartella, new byte[0]);
        Segreteria s = new Segreteria(new ArchivioCsv(altraCartella), PRIMO_MARZO);
        assertThrows(ArchivioException.class, () -> s.inserisciAula("B001", "Aula Magna", "Edificio B", 0, 300));
        assertTrue(s.haModificheNonSalvate());

        // tolto il file, il salvataggio riesce e l'aula si ritrova al riavvio
        Files.delete(altraCartella);
        s.salva();
        Segreteria riavviata = new Segreteria(new ArchivioCsv(altraCartella), PRIMO_MARZO);
        riavviata.carica();
        assertTrue(riavviata.cercaAulaPerCodice("B001").isPresent());
    }
}
