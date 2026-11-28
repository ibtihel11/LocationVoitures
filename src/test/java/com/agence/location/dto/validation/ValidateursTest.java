package com.agence.location.dto.validation;

import com.agence.location.dto.request.CreateReservationRequest;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ValidateursTest {

    private final PeriodeValideValidator periodeValidator = new PeriodeValideValidator();
    private final ImmatriculationValidator immatValidator = new ImmatriculationValidator();

    private CreateReservationRequest requete(LocalDateTime debut, LocalDateTime fin) {
        return new CreateReservationRequest(1L, 1L, 1L, 1L, debut, fin, null);
    }

    @Test
    void periodeValideSiLaFinSuitLeDebut() {
        LocalDateTime debut = LocalDateTime.of(2030, 1, 1, 10, 0);
        assertThat(periodeValidator.isValid(requete(debut, debut.plusDays(2)), null)).isTrue();
    }

    @Test
    void periodeInvalideSiLaFinPrecedeOuEgaleLeDebut() {
        LocalDateTime debut = LocalDateTime.of(2030, 1, 1, 10, 0);
        assertThat(periodeValidator.isValid(requete(debut, debut), null)).isFalse();
        assertThat(periodeValidator.isValid(requete(debut, debut.minusDays(1)), null)).isFalse();
    }

    @Test
    void periodeIncompleteLaisseLesNotNullDecider() {
        assertThat(periodeValidator.isValid(requete(null, null), null)).isTrue();
    }

    @Test
    void immatriculationsAcceptees() {
        assertThat(immatValidator.isValid("123 TUN 4567", null)).isTrue();
        assertThat(immatValidator.isValid("123TUN4567", null)).isTrue();
        assertThat(immatValidator.isValid("ab-123-cd", null)).isTrue();
        assertThat(immatValidator.isValid(null, null)).isTrue();
    }

    @Test
    void immatriculationsRefusees() {
        assertThat(immatValidator.isValid("ABC", null)).isFalse();
        assertThat(immatValidator.isValid("12345 TUN 99999", null)).isFalse();
        assertThat(immatValidator.isValid("AB-1234-CD", null)).isFalse();
    }
}
