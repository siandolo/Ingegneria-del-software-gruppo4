package it.unisa.diem.softeng.gruppo4.servizi;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

public class DatiArchivioTest {

    @Test
    public void testContenutoNonModificabile() {
        Aula aula = new Aula("A101", "Aula 101", "Edificio A", 1, 120);
        List<Aula> aule = new ArrayList<>(Arrays.asList(aula));
        DatiArchivio dati = new DatiArchivio(aule, new ArrayList<Docente>(), new ArrayList<Prenotazione>());
        // cambiare la lista passata non cambia i dati
        aule.clear();
        assertEquals(Arrays.asList(aula), dati.getAule());
        assertThrows(UnsupportedOperationException.class, () -> dati.getAule().clear());
    }

    @Test
    public void testVuoto() {
        DatiArchivio vuoto = DatiArchivio.vuoto();
        assertTrue(vuoto.getAule().isEmpty());
        assertTrue(vuoto.getDocenti().isEmpty());
        assertTrue(vuoto.getPrenotazioni().isEmpty());
    }
}
