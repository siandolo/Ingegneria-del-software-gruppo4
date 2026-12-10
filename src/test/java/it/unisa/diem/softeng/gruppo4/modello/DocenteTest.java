package it.unisa.diem.softeng.gruppo4.modello;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DocenteTest {

    private Docente rossi;

    @BeforeEach
    public void setUp() {
        rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
    }

    @Test
    public void testCreazione() {
        assertEquals("m.rossi@unisa.it", rossi.getEmail());
        assertEquals("Mario", rossi.getNome());
        assertEquals("Rossi", rossi.getCognome());
        Docente d = new Docente(" a.bianchi@unisa.it ", " Anna", "Bianchi ");
        assertEquals("a.bianchi@unisa.it", d.getEmail());
        assertEquals("Anna", d.getNome());
    }

    @Test
    public void testEmailValide() {
        assertTrue(Docente.isEmailValida("m.rossi@unisa.it"));
        assertTrue(Docente.isEmailValida("a@b.it"));
    }

    @Test
    public void testEmailNonValide() {
        assertFalse(Docente.isEmailValida(""));
        assertFalse(Docente.isEmailValida("m.rossi.unisa.it"));
        assertFalse(Docente.isEmailValida("m@rossi@unisa.it"));
        assertFalse(Docente.isEmailValida("@unisa.it"));
        assertFalse(Docente.isEmailValida("m.rossi@unisa"));
        assertFalse(Docente.isEmailValida("m rossi@unisa.it"));
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> new Docente("m.rossi", "Mario", "Rossi"));
        assertEquals("E-mail", e.getCampo());
    }

    @Test
    public void testNomeECognomeObbligatori() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> new Docente("m.rossi@unisa.it", "", "Rossi"));
        assertEquals("Nome", e.getCampo());
        e = assertThrows(DatiNonValidiException.class, () -> new Docente("m.rossi@unisa.it", "Mario", " "));
        assertEquals("Cognome", e.getCampo());
    }

    @Test
    public void testModifica() {
        rossi.modifica("mario.rossi@unisa.it", "Mario", "Rossi");
        assertEquals("mario.rossi@unisa.it", rossi.getEmail());
    }

    @Test
    public void testModificaNonValida() {
        assertThrows(DatiNonValidiException.class, () -> rossi.modifica("nuova@unisa.it", "Marco", ""));
        assertEquals("m.rossi@unisa.it", rossi.getEmail());
        assertEquals("Mario", rossi.getNome());
    }

    @Test
    public void testCopia() {
        Docente copia = rossi.copia();
        rossi.modifica("mario.rossi@unisa.it", "Mario", "Rossi");
        // la copia resta con i dati di prima
        assertEquals("m.rossi@unisa.it", copia.getEmail());
    }

    @Test
    public void testHaEmail() {
        assertTrue(rossi.haEmail("M.Rossi@UNISA.it"));
        assertFalse(rossi.haEmail("rossi@unisa.it"));
    }

    @Test
    public void testCognomeContiene() {
        assertTrue(rossi.cognomeContiene("ross"));
        assertTrue(new Docente("p.rossini@unisa.it", "Paolo", "Rossini").cognomeContiene("ROSS"));
        assertFalse(rossi.cognomeContiene("bianchi"));
    }

    @Test
    public void testOrdineAlfabetico() {
        Docente bianchi = new Docente("a.bianchi@unisa.it", "Anna", "Bianchi");
        Docente rossiAnna = new Docente("a.rossi@unisa.it", "Anna", "rossi");
        List<Docente> elenco = new ArrayList<>(Arrays.asList(rossi, bianchi, rossiAnna));
        elenco.sort(Docente.ORDINE_ALFABETICO);
        assertEquals(Arrays.asList(bianchi, rossiAnna, rossi), elenco);
    }

    @Test
    public void testToString() {
        assertEquals("Rossi Mario (m.rossi@unisa.it)", rossi.toString());
    }
}
