package ma.uca.code212;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Statistiques d'utilisation calculées à partir d'une liste de réservations. */
public final class RapportReservations {
    private final List<Reservation> reservations;

    public RapportReservations(List<Reservation> reservations) {
        this.reservations = List.copyOf(reservations);
    }

    public Map<String, Long> minutesParMateriel() {
        Map<String, Long> minutes = new TreeMap<>();
        for (Reservation reservation : reservations) {
            long duree = Duration.between(reservation.debut(), reservation.fin()).toMinutes();
            minutes.merge(reservation.materiel(), duree, Long::sum);
        }
        return minutes;
    }

    /** Le matériel le plus réservé en durée ; le premier par ordre alphabétique en cas d'égalité. */
    public String materielLePlusUtilise() {
        String meilleur = null;
        long maximum = 0;
        for (var entree : minutesParMateriel().entrySet()) {
            if (entree.getValue() > maximum) {
                meilleur = entree.getKey();
                maximum = entree.getValue();
            }
        }
        if (meilleur == null) {
            throw new IllegalStateException("Aucune réservation");
        }
        return meilleur;
    }

    public String resume() {
        if (reservations.isEmpty()) {
            return "Aucune réservation";
        }
        var texte = new StringBuilder();
        for (var entree : minutesParMateriel().entrySet()) {
            texte.append(entree.getKey());
            texte.append(" : ");
            texte.append(entree.getValue());
            texte.append(" min\n");
        }
        texte.append("Le plus utilisé : ");
        texte.append(materielLePlusUtilise());
        return texte.toString();
    }
}
