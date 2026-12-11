package it.unisa.diem.softeng.gruppo4.servizi;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import it.unisa.diem.softeng.gruppo4.modello.TipoAttivita;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SegreteriaTest {

    // orologio fermo a lunedì 1 marzo 2027 alle 10:00
    private static final LocalDate OGGI = LocalDate.of(2027, 3, 1);
    private static final Clock OROLOGIO =
            Clock.fixed(OGGI.atTime(10, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    private ArchivioFinto archivio;
    private Segreteria segreteria;
    private Aula a101;
    private Aula b001;
    private Docente rossi;
    private Docente bianchi;

    @BeforeEach
    public void setUp() throws ArchivioException {
        archivio = new ArchivioFinto();
        segreteria = new Segreteria(archivio, OROLOGIO);
        a101 = segreteria.inserisciAula("A101", "Aula 101", "Edificio A", 1, 120);
        b001 = segreteria.inserisciAula("B001", "Aula Magna", "Edificio B", 0, 300);
        rossi = segreteria.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
        bianchi = segreteria.inserisciDocente("a.bianchi@unisa.it", "Anna", "Bianchi");
        archivio.salvataggi = 0;
    }

    private FasciaOraria fascia(LocalDate giorno, String inizio, String fine) {
        return new FasciaOraria(giorno, LocalTime.parse(inizio), LocalTime.parse(fine));
    }

    // le prenotazioni passate non si possono inserire, quindi si caricano da un archivio finto
    private Segreteria segreteriaCon(Aula aula, Docente docente, Prenotazione... prenotazioni)
            throws ArchivioException {
        ArchivioFinto finto = new ArchivioFinto();
        finto.daCaricare = new DatiArchivio(Arrays.asList(aula), Arrays.asList(docente),
                Arrays.asList(prenotazioni));
        Segreteria s = new Segreteria(finto, OROLOGIO);
        s.carica();
        return s;
    }

    private Prenotazione lezione(Aula aula, Docente docente, FasciaOraria f) {
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi I", f);
    }

    @Test
    public void testCaricaConSovrapposizioni() {
        ArchivioFinto finto = new ArchivioFinto();
        finto.daCaricare = new DatiArchivio(Arrays.asList(a101), Arrays.asList(rossi), Arrays.asList(
                lezione(a101, rossi, fascia(OGGI, "09:00", "11:00")),
                lezione(a101, rossi, fascia(OGGI, "10:00", "12:00"))));
        Segreteria s = new Segreteria(finto, OROLOGIO);
        assertThrows(ArchivioException.class, s::carica);
        assertTrue(s.getAule().isEmpty());
    }

    @Test
    public void testInserisciAula() throws ArchivioException {
        Aula aula = segreteria.inserisciAula("LAB2", "Laboratorio 2", "Edificio C", -1, 60);
        assertTrue(segreteria.getAule().contains(aula));
        // ogni modifica viene salvata subito
        assertEquals(1, archivio.salvataggi);
    }

    @Test
    public void testInserisciAulaCodiceGiaPresente() {
        assertThrows(DatiNonValidiException.class,
                () -> segreteria.inserisciAula("a101", "Doppione", "Edificio A", 1, 10));
        assertEquals(2, segreteria.getAule().size());
        assertEquals(0, archivio.salvataggi);
    }

    @Test
    public void testSalvataggioFallito() throws ArchivioException {
        archivio.salvataggioFallisce = true;
        assertThrows(ArchivioException.class,
                () -> segreteria.inserisciAula("C1", "Aula C1", "Edificio C", 1, 40));
        // l'aula resta in memoria e verrà salvata dopo
        assertTrue(segreteria.cercaAulaPerCodice("C1").isPresent());
        assertTrue(segreteria.haModificheNonSalvate());
        archivio.salvataggioFallisce = false;
        segreteria.salva();
        assertFalse(segreteria.haModificheNonSalvate());
    }

    @Test
    public void testModificaAula() throws Exception {
        Prenotazione p = segreteria.inserisciPrenotazione(a101, rossi, TipoAttivita.ESAME, "Fisica II",
                fascia(OGGI.plusDays(1), "09:00", "12:00"));
        segreteria.modificaAula(a101, "Aula 101 nuova", "Edificio A", 1, 90);
        // la prenotazione vede i dati nuovi dell'aula
        assertEquals("Aula 101 nuova", p.getAula().getNome());
    }

    @Test
    public void testEliminaAulaConPrenotazioniFuture() throws Exception {
        segreteria.inserisciPrenotazione(a101, rossi, TipoAttivita.LEZIONE, "Analisi I",
                fascia(OGGI.plusDays(7), "09:00", "11:00"));
        OperazioneNonConsentitaException e = assertThrows(OperazioneNonConsentitaException.class,
                () -> segreteria.eliminaAula(a101));
        assertEquals(1, e.getPrenotazioniFuture().size());
        assertTrue(segreteria.getAule().contains(a101));
    }

    @Test
    public void testEliminaAulaConPrenotazioniPassate() throws Exception {
        Aula aula = new Aula("C1", "Aula C1", "Edificio C", 2, 40);
        Docente docente = new Docente("l.verdi@unisa.it", "Luca", "Verdi");
        Prenotazione passata = lezione(aula, docente, fascia(OGGI.minusDays(7), "09:00", "11:00"));
        Segreteria s = segreteriaCon(aula, docente, passata);
        s.eliminaAula(aula);
        // va via anche la prenotazione passata
        assertTrue(s.getAule().isEmpty());
        assertTrue(s.getPrenotazioni().isEmpty());
    }

    @Test
    public void testRicerche() {
        assertEquals(Arrays.asList(b001), segreteria.cercaAulePerNome("magna"));
        assertEquals(Arrays.asList(b001), segreteria.cercaAulePerCapienza(200));
        assertEquals(Arrays.asList(rossi), segreteria.cercaDocentiPerCognome("ross"));
        assertSame(bianchi, segreteria.cercaDocentePerEmail("a.bianchi@unisa.it").get());
    }

    @Test
    public void testPrenotazioniDiAulaEDocente() throws Exception {
        Prenotazione p = segreteria.inserisciPrenotazione(a101, rossi, TipoAttivita.ESAME, "Fisica II",
                fascia(OGGI.plusDays(1), "09:00", "12:00"));
        assertEquals(Arrays.asList(p), segreteria.getPrenotazioniAula(a101));
        assertTrue(segreteria.getPrenotazioniAula(b001).isEmpty());
        assertEquals(Arrays.asList(p), segreteria.getPrenotazioniDocente(rossi));
        assertEquals(Arrays.asList(p), segreteria.getPrenotazioniFutureAula(a101));
        assertEquals(Arrays.asList(p), segreteria.getPrenotazioniFutureDocente(rossi));
    }

    @Test
    public void testInserisciDocenteEmailGiaUsata() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> segreteria.inserisciDocente("M.Rossi@unisa.it", "Marco", "Rossi"));
        assertEquals("E-mail", e.getCampo());
    }

    @Test
    public void testModificaDocenteConservaIDatiPassati() throws Exception {
        Aula aula = new Aula("C1", "Aula C1", "Edificio C", 2, 40);
        Docente docente = new Docente("l.verdi@unisa.it", "Luca", "Verdi");
        Prenotazione passata = lezione(aula, docente, fascia(OGGI.minusDays(7), "09:00", "11:00"));
        Prenotazione futura = lezione(aula, docente, fascia(OGGI.plusDays(7), "09:00", "11:00"));
        Segreteria s = segreteriaCon(aula, docente, passata, futura);
        s.modificaDocente(docente, "luca.verdi@unisa.it", "Luca", "Verdi");
        assertEquals("l.verdi@unisa.it", passata.getDatiDocente().getEmail());
        assertEquals("luca.verdi@unisa.it", futura.getDatiDocente().getEmail());
    }

    @Test
    public void testModificaDocenteEmailDiUnAltro() {
        assertThrows(DatiNonValidiException.class,
                () -> segreteria.modificaDocente(rossi, "a.bianchi@unisa.it", "Mario", "Rossi"));
        assertEquals("m.rossi@unisa.it", rossi.getEmail());
    }

    @Test
    public void testEliminaDocente() throws Exception {
        segreteria.inserisciPrenotazione(a101, rossi, TipoAttivita.LEZIONE, "Analisi I",
                fascia(OGGI.plusDays(2), "09:00", "11:00"));
        assertThrows(OperazioneNonConsentitaException.class, () -> segreteria.eliminaDocente(rossi));
        segreteria.eliminaDocente(bianchi);
        assertEquals(Arrays.asList(rossi), segreteria.getDocenti());
    }

    @Test
    public void testCercaAuleDisponibili() throws Exception {
        LocalDate giorno = OGGI.plusDays(2);
        segreteria.inserisciPrenotazione(a101, rossi, TipoAttivita.LEZIONE, "Analisi I",
                fascia(giorno, "09:00", "11:00"));
        assertEquals(Arrays.asList(b001), segreteria.cercaAuleDisponibili(fascia(giorno, "10:00", "12:00"), 0));
        FasciaOraria dopo = fascia(giorno, "11:00", "12:00");
        assertEquals(Arrays.asList(a101, b001), segreteria.cercaAuleDisponibili(dopo, 0));
        assertEquals(Arrays.asList(b001), segreteria.cercaAuleDisponibili(dopo, 200));
    }

    @Test
    public void testInserisciPrenotazione() throws Exception {
        Prenotazione p = segreteria.inserisciPrenotazione(a101, rossi, TipoAttivita.ESAME, "Fisica II",
                fascia(OGGI.plusDays(1), "09:00", "12:00"));
        assertEquals(Arrays.asList(p), segreteria.getPrenotazioni());
        assertEquals(1, archivio.salvataggi);
    }

    @Test
    public void testPrenotazioneNelPassato() {
        // alle 10:00 non si può prenotare dalle 10:00 né prima
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> segreteria.inserisciPrenotazione(a101, rossi, TipoAttivita.ESAME, "Fisica II",
                        fascia(OGGI, "10:00", "12:00")));
        assertEquals("Data", e.getCampo());
        assertTrue(segreteria.getPrenotazioni().isEmpty());
    }

    @Test
    public void testPrenotazioneInConflitto() throws Exception {
        segreteria.inserisciPrenotazione(a101, rossi, TipoAttivita.LEZIONE, "Analisi I",
                fascia(OGGI.plusDays(1), "09:00", "11:00"));
        assertThrows(SovrapposizioneException.class, () -> segreteria.inserisciPrenotazione(b001, rossi,
                TipoAttivita.ESAME, "Fisica II", fascia(OGGI.plusDays(1), "10:00", "12:00")));
        assertEquals(1, segreteria.getPrenotazioni().size());
    }

    @Test
    public void testPrenotazioneRicorrente() throws Exception {
        // dall'8 marzo al 3 maggio sono 9 lunedì
        List<Prenotazione> serie = segreteria.inserisciPrenotazioneRicorrente(a101, rossi, TipoAttivita.LEZIONE,
                "Analisi I", fascia(LocalDate.of(2027, 3, 8), "08:30", "10:30"), LocalDate.of(2027, 5, 3));
        assertEquals(9, serie.size());
        assertEquals(LocalDate.of(2027, 3, 15), serie.get(1).getFascia().getData());
        assertEquals(serie.get(0).getIdSerie(), serie.get(8).getIdSerie());
        assertEquals(1, archivio.salvataggi);
    }

    @Test
    public void testPrenotazioneRicorrenteSenzaDataDiTermine() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> segreteria.inserisciPrenotazioneRicorrente(a101, rossi, TipoAttivita.LEZIONE, "Analisi I",
                        fascia(LocalDate.of(2027, 3, 8), "08:30", "10:30"), null));
        assertEquals("Ripeti fino al", e.getCampo());
    }

    @Test
    public void testPrenotazioneRicorrenteConUnConflitto() throws Exception {
        segreteria.inserisciPrenotazione(b001, rossi, TipoAttivita.ESAME, "Fisica II",
                fascia(LocalDate.of(2027, 3, 22), "10:00", "12:00"));
        assertThrows(SovrapposizioneException.class,
                () -> segreteria.inserisciPrenotazioneRicorrente(a101, rossi, TipoAttivita.LEZIONE, "Analisi I",
                        fascia(LocalDate.of(2027, 3, 8), "09:00", "11:00"), LocalDate.of(2027, 4, 26)));
        // non entra nessuna occorrenza
        assertEquals(1, segreteria.getPrenotazioni().size());
    }

    @Test
    public void testSerieDiUnAnnoInMenoDiUnSecondo() {
        // NF1: una serie di 52 settimane
        List<Prenotazione> serie = assertTimeout(Duration.ofSeconds(1),
                () -> segreteria.inserisciPrenotazioneRicorrente(a101, rossi, TipoAttivita.LEZIONE, "Analisi I",
                        fascia(LocalDate.of(2027, 3, 8), "08:30", "10:30"), LocalDate.of(2028, 2, 28)));
        assertEquals(52, serie.size());
    }

    @Test
    public void testDaSvolgereEOccupata() throws Exception {
        Aula aula = new Aula("C1", "Aula C1", "Edificio C", 2, 40);
        Docente docente = new Docente("l.verdi@unisa.it", "Luca", "Verdi");
        Prenotazione finita = lezione(aula, docente, fascia(OGGI, "08:00", "10:00"));
        Prenotazione inCorso = lezione(aula, docente, fascia(OGGI, "10:00", "11:00"));
        Segreteria s = segreteriaCon(aula, docente, finita, inCorso);
        assertEquals(Arrays.asList(inCorso), s.getPrenotazioniDaSvolgere(docente));
        assertTrue(s.isAulaOccupataOra(aula));
        assertEquals(2, s.getPrenotazioniAulaNelGiorno(aula, OGGI).size());
    }

    @Test
    public void testEliminaUnaOccorrenza() throws Exception {
        List<Prenotazione> serie = segreteria.inserisciPrenotazioneRicorrente(a101, rossi, TipoAttivita.LEZIONE,
                "Analisi I", fascia(OGGI.plusDays(7), "09:00", "11:00"), OGGI.plusDays(21));
        segreteria.eliminaPrenotazione(serie.get(1));
        assertEquals(Arrays.asList(serie.get(0), serie.get(2)), segreteria.getPrenotazioni());
    }

    @Test
    public void testEliminaOccorrenzeFuture() throws Exception {
        Aula aula = new Aula("C1", "Aula C1", "Edificio C", 2, 40);
        Docente docente = new Docente("l.verdi@unisa.it", "Luca", "Verdi");
        LocalDate fine = OGGI.plusWeeks(2);
        Prenotazione passata = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Corso",
                fascia(OGGI.minusWeeks(1), "09:00", "11:00"), "s1", fine);
        Prenotazione futura1 = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Corso",
                fascia(OGGI.plusWeeks(1), "09:00", "11:00"), "s1", fine);
        Prenotazione futura2 = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Corso",
                fascia(OGGI.plusWeeks(2), "09:00", "11:00"), "s1", fine);
        Segreteria s = segreteriaCon(aula, docente, passata, futura1, futura2);
        assertEquals(Arrays.asList(futura1, futura2), s.getOccorrenzeFuture(passata));
        s.eliminaOccorrenzeFuture(passata);
        // resta solo quella già svolta
        assertEquals(Arrays.asList(passata), s.getPrenotazioni());
    }
}
