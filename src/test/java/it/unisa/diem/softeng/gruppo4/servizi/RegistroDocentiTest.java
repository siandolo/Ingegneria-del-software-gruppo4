package it.unisa.diem.softeng.gruppo4.servizi;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RegistroDocentiTest {

    private RegistroDocenti registro;
    private Docente rossi;
    private Docente bianchi;

    @BeforeEach
    public void setUp() {
        registro = new RegistroDocenti();
        rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("a.bianchi@unisa.it", "Anna", "Bianchi");
        registro.aggiungi(rossi);
        registro.aggiungi(bianchi);
    }

    @Test
    public void testElencoInOrdineAlfabetico() {
        assertEquals(Arrays.asList(bianchi, rossi), registro.getDocenti());
    }

    @Test
    public void testEmailDuplicata() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> registro.aggiungi(new Docente("M.ROSSI@unisa.it", "Marco", "Rossi")));
        assertEquals("E-mail", e.getCampo());
    }

    @Test
    public void testVerificaEmailDisponibile() {
        // in modifica il docente può tenere la sua e-mail
        registro.verificaEmailDisponibile("m.rossi@unisa.it", rossi);
        assertThrows(DatiNonValidiException.class,
                () -> registro.verificaEmailDisponibile("a.bianchi@unisa.it", rossi));
    }

    @Test
    public void testCercaPerCognome() {
        assertEquals(Arrays.asList(rossi), registro.cercaPerCognome("ross"));
        assertTrue(registro.cercaPerCognome("verdi").isEmpty());
    }

    @Test
    public void testCercaPerEmail() {
        assertSame(bianchi, registro.cercaPerEmail("A.Bianchi@unisa.it").get());
        assertFalse(registro.cercaPerEmail("bianchi@unisa.it").isPresent());
    }
}
