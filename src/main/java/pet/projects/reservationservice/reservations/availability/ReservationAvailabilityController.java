package pet.projects.reservationservice.reservations.availability;

import jakarta.validation.Valid;
import org.slf4j.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pet.projects.reservationservice.reservations.ReservationService;

@RestController
@RequestMapping("/reservation/availability")
public class ReservationAvailabilityController {

    private static final Logger log = LoggerFactory.getLogger(ReservationAvailabilityController.class);
    private final ReservationAvailabilityService service;

    public ReservationAvailabilityController(ReservationAvailabilityService service) {
        this.service = service;
    }

    @PostMapping("/check")
    public ResponseEntity<CheckAvailabilityResponse> checkAvailability(
            @Valid CheclAvailabilityRequest request)
    {

        log.info("Check availability: request={}", request);
        boolean isAvailable = service.isReservationAvailable(request.roomId(), request.startDate(),
                request.endDate()
        );
        var message = isAvailable ? "Room available to reservation" : "Room unavailable to reservation";
        var status = isAvailable ? AvailabilityStatus.AVAILABLE : AvailabilityStatus.RESERVED;

        return ResponseEntity.status(200).body(new CheckAvailabilityResponse(message, status));
    }
}
