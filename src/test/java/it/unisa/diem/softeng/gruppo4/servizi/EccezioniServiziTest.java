package it.unisa.diem.softeng.gruppo4.servizi;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import it.unisa.diem.softeng.gruppo4.modello.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

public class EccezioniServiziTest {

    private final Prenotazione p = new Prenotazione(new Aula("A101", "Aula 101", "Edificio A", 1, 120),
            new Docente("m.rossi@unisa.it", "Mario", "Rossi"), TipoAttivita.LEZIONE, "Analisi I",
            new FasciaOraria(LocalDate.of(2027, 3, 3), LocalTime.of(9, 0), LocalTime.of(11, 0)));

    @Test
    public void testSovrapposizioneException() {
        SovrapposizioneException e = new SovrapposizioneException(Arrays.asList(p));
        assertEquals(Arrays.asList(p), e.getConflitti());
    }

    @Test
    public void testOperazioneNonConsentitaException() {
        OperazioneNonConsentitaException e = new OperazioneNonConsentitaException("Ha prenotazioni future",
                Arrays.asList(p));
        assertEquals("Ha prenotazioni future", e.getMessage());
        assertEquals(Arrays.asList(p), e.getPrenotazioniFuture());
    }
}
