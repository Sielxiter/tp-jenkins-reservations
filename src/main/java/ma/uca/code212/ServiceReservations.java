package ma.uca.code212;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class ServiceReservations {
    public Map<String, String> catalogue() {
        throw new UnsupportedOperationException("À implémenter");
    }

    public Reservation reserver(String code, String demandeur, LocalDateTime debut, LocalDateTime fin) {
        throw new UnsupportedOperationException("À implémenter");
    }

    public boolean annuler(long id) {
        throw new UnsupportedOperationException("À implémenter");
    }

    public List<Reservation> lister() {
        throw new UnsupportedOperationException("À implémenter");
    }

    public List<Reservation> listerParMateriel(String code) {
        throw new UnsupportedOperationException("À implémenter");
    }
}
