package ma.uca.code212;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RapportReservationsTest {
    private final LocalDateTime debut = LocalDateTime.of(2026, 12, 15, 9, 0);

    private Reservation reservation(long id, String materiel, int heure, int minutes) {
        var depart = debut.plusHours(heure);
        return new Reservation(id, materiel, "Equipe A", depart, depart.plusMinutes(minutes));
    }

    @Test
    void additionneLesDureesParMateriel() {
        var rapport = new RapportReservations(List.of(
            reservation(1, "CAM-01", 0, 60),
            reservation(2, "CAM-01", 2, 30),
            reservation(3, "VR-01", 0, 45)));
        assertEquals(Map.of("CAM-01", 90L, "VR-01", 45L), rapport.minutesParMateriel());
    }

    @Test
    void trouveLeMaterielLePlusUtilise() {
        var rapport = new RapportReservations(List.of(
            reservation(1, "CAM-01", 0, 60),
            reservation(2, "VR-01", 0, 90)));
        assertEquals("VR-01", rapport.materielLePlusUtilise());
    }

    @Test
    void choisitLePremierParOrdreAlphabetiqueEnCasDEgalite() {
        var rapport = new RapportReservations(List.of(
            reservation(1, "VR-01", 0, 60),
            reservation(2, "CAM-01", 0, 60)));
        assertEquals("CAM-01", rapport.materielLePlusUtilise());
    }

    @Test
    void refuseDeClasserUneListeVide() {
        var rapport = new RapportReservations(List.of());
        assertThrows(IllegalStateException.class, rapport::materielLePlusUtilise);
    }

    @Test
    void resumeChaqueMateriel() {
        var rapport = new RapportReservations(List.of(
            reservation(1, "CAM-01", 0, 60),
            reservation(2, "VR-01", 0, 90)));
        assertEquals("CAM-01 : 60 min\nVR-01 : 90 min\nLe plus utilisé : VR-01", rapport.resume());
    }

    @Test
    void resumeUneListeVide() {
        assertEquals("Aucune réservation", new RapportReservations(List.of()).resume());
    }
}
