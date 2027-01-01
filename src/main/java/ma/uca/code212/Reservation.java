package ma.uca.code212;

import java.time.LocalDateTime;

public record Reservation(long id, String materiel, String demandeur,
                          LocalDateTime debut, LocalDateTime fin) {
    public boolean chevauche(Reservation autre) {
        throw new UnsupportedOperationException("À implémenter");
    }
}
