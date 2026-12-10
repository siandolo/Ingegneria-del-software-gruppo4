package it.unisa.diem.softeng.gruppo4.servizi;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import it.unisa.diem.softeng.gruppo4.modello.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RegistroPrenotazioniTest {

    private static final LocalDate LUNEDI = LocalDate.of(2027, 3, 1);

    private RegistroPrenotazioni registro;
    private Aula a101;
    private Aula b001;
    private Docente rossi;
    private Docente bianchi;

    @BeforeEach
    public void setUp() {
        registro = new RegistroPrenotazioni();
        a101 = new Aula("A101", "Aula 101", "Edificio A", 1, 120);
        b001 = new Aula("B001", "Aula Magna", "Edificio B", 0, 300);
        rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("a.bianchi@unisa.it", "Anna", "Bianchi");
    }

    private Prenotazione prenotazione(Aula aula, Docente docente, LocalDate giorno, String inizio, String fine) {
        FasciaOraria f = new FasciaOraria(giorno, LocalTime.parse(inizio), LocalTime.parse(fine));
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Lezione", f);
    }

    // serie di tre lunedì, dalle 9 alle 11
    private List<Prenotazione> serie(Aula aula, Docente docente) {
        List<Prenotazione> occorrenze = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            FasciaOraria f = new FasciaOraria(LUNEDI.plusWeeks(i), LocalTime.of(9, 0), LocalTime.of(11, 0));
            occorrenze.add(new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Corso", f, "s1",
                    LUNEDI.plusWeeks(2)));
        }
        return occorrenze;
    }

    @Test
    public void testAggiungi() throws SovrapposizioneException {
        Prenotazione p = prenotazione(a101, rossi, LUNEDI, "09:00", "11:00");
        registro.aggiungi(Arrays.asList(p));
        assertEquals(Arrays.asList(p), registro.getPrenotazioni());
    }

    @Test
    public void testConflittoPerAula() throws SovrapposizioneException {
        Prenotazione p = prenotazione(a101, rossi, LUNEDI, "09:00", "11:00");
        registro.aggiungi(Arrays.asList(p));
        SovrapposizioneException e = assertThrows(SovrapposizioneException.class,
                () -> registro.aggiungi(Arrays.asList(prenotazione(a101, bianchi, LUNEDI, "10:00", "12:00"))));
        assertEquals(Arrays.asList(p), e.getConflitti());
        assertEquals(1, registro.getPrenotazioni().size());
    }

    @Test
    public void testConflittoPerDocente() throws SovrapposizioneException {
        registro.aggiungi(Arrays.asList(prenotazione(a101, rossi, LUNEDI, "09:00", "11:00")));
        assertThrows(SovrapposizioneException.class,
                () -> registro.aggiungi(Arrays.asList(prenotazione(b001, rossi, LUNEDI, "10:00", "12:00"))));
    }

    @Test
    public void testFasceAdiacenti() throws SovrapposizioneException {
        registro.aggiungi(Arrays.asList(prenotazione(a101, rossi, LUNEDI, "09:00", "11:00")));
        registro.aggiungi(Arrays.asList(prenotazione(a101, rossi, LUNEDI, "11:00", "13:00")));
        assertEquals(2, registro.getPrenotazioni().size());
    }

    @Test
    public void testSerieConUnConflitto() throws SovrapposizioneException {
        // conflitto solo il terzo lunedì: non deve entrare nessuna occorrenza
        Prenotazione esame = prenotazione(a101, bianchi, LUNEDI.plusWeeks(2), "10:00", "12:00");
        registro.aggiungi(Arrays.asList(esame));
        SovrapposizioneException e = assertThrows(SovrapposizioneException.class,
                () -> registro.aggiungi(serie(a101, rossi)));
        assertEquals(Arrays.asList(esame), e.getConflitti());
        assertEquals(1, registro.getPrenotazioni().size());
    }

    @Test
    public void testAulaLibera() throws SovrapposizioneException {
        registro.aggiungi(Arrays.asList(prenotazione(a101, rossi, LUNEDI, "09:00", "11:00")));
        FasciaOraria dieci = new FasciaOraria(LUNEDI, LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertFalse(registro.isAulaLibera(a101, dieci));
        assertTrue(registro.isAulaLibera(b001, dieci));
    }

    @Test
    public void testRimuoviUnaOccorrenza() throws SovrapposizioneException {
        List<Prenotazione> occorrenze = serie(a101, rossi);
        registro.aggiungi(occorrenze);
        registro.rimuovi(occorrenze.get(1));
        assertEquals(Arrays.asList(occorrenze.get(0), occorrenze.get(2)), registro.occorrenzeDellaSerie("s1"));
    }

    @Test
    public void testElenchiOrdinati() throws SovrapposizioneException {
        Prenotazione tardi = prenotazione(a101, rossi, LUNEDI, "15:00", "16:00");
        Prenotazione presto = prenotazione(b001, rossi, LUNEDI, "08:00", "09:00");
        Prenotazione domani = prenotazione(a101, bianchi, LUNEDI.plusDays(1), "08:00", "09:00");
        registro.aggiungi(Arrays.asList(domani, tardi, presto));
        assertEquals(Arrays.asList(presto, tardi, domani), registro.getPrenotazioni());
        assertEquals(Arrays.asList(tardi, domani), registro.perAula(a101));
        assertEquals(Arrays.asList(presto, tardi), registro.perDocente(rossi));
    }

    @Test
    public void testRipristina() throws SovrapposizioneException {
        registro.ripristina(serie(a101, rossi));
        assertEquals(3, registro.getPrenotazioni().size());
    }

    @Test
    public void testRipristinaConSovrapposizione() {
        List<Prenotazione> dati = Arrays.asList(prenotazione(a101, rossi, LUNEDI, "09:00", "11:00"),
                prenotazione(a101, bianchi, LUNEDI, "10:00", "12:00"));
        assertThrows(SovrapposizioneException.class, () -> registro.ripristina(dati));
        assertTrue(registro.getPrenotazioni().isEmpty());
    }
}
