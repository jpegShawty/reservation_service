package pet.projects.reservationservice.reservations.availability;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pet.projects.reservationservice.reservations.ReservationRepository;
import pet.projects.reservationservice.reservations.ReservationStatus;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationAvailabilityService {
    private static final Logger log = LoggerFactory.getLogger(ReservationAvailabilityController.class);
    private ReservationRepository repository;

    public ReservationAvailabilityService(ReservationAvailabilityService service, ReservationRepository repository) {
        this.repository = repository;
    }

    public boolean isReservationAvailable(Long roomId, LocalDate startDate,
                                          LocalDate endDate
    ) {
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("endDate must be after startDate");
        }

        List<Long> conflictingIds = repository.findConflictReservationsIds(
                roomId,
                startDate,
                endDate,
                ReservationStatus.APPROVED
        );

        if (conflictingIds.isEmpty()){
            return true;
        }

        log.info("Conflict with ids = {}", conflictingIds);

        return false;
    }
}
