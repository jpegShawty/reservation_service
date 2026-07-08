package pet.projects.reservationservice.reservations;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

// Валидация полей в соответствии с правилами
// Reservation - domain-сущность, то есть бизнесовая
// @Valid - аннотация, надо поставить @RequestBody, которые
// требуется провалидировать
public record Reservation(
        @Null
        Long id,
        @NotNull
        Long userId,
        @NotNull
        Long roomId,
        @NotNull
        @FutureOrPresent
        LocalDate startDate,
        @NotNull
        @FutureOrPresent
        LocalDate endDate,
        ReservationStatus status
) {}
