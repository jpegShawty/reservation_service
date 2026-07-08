package pet.projects.reservationservice.reservations;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pet.projects.reservationservice.reservations.availability.ReservationAvailabilityService;

import java.time.LocalDate;
import java.util.*;

@Service
public class ReservationService { ;

    private final ReservationAvailabilityService reservationAvailabilityService;
    private final ReservationMapper mapper;
    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);
    private final ReservationRepository repository;

    // Создание Bean'ов Spring автоматическм
    public ReservationService(ReservationRepository repository,
                              ReservationMapper mapper,
                              ReservationAvailabilityService reservationAvailabilityService) {
        this.repository = repository;
        this.mapper = mapper;
        this.reservationAvailabilityService = reservationAvailabilityService;
    }

    public Reservation getReservationById(Long id) {
        // мы можем и не найти, Optional - может быть пустым
        // Если бронирования нет с помощью Optional .orElseThrow - выкидываем исключение
        ReservationEntity reservationEntity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(
                "Not found reservation by id = " + id
                ));

        return  mapper.toDomain(reservationEntity);
    }

    public List<Reservation> searchAllByFilter(
            ReservationSearchFilter filter
    ) {
        int pageSize = filter.pageSize() != null ? filter.pageSize() : 10;
        int pageNumber = filter.pageNumber() != null ? filter.pageNumber() : 0;

        var pageable = PageRequest.
                ofSize(pageSize).
                withPage(pageNumber);
        // Достали все сущности из БД
        List<ReservationEntity> allEntities = repository.searchAllByFilter(
                filter.userId(), filter.roomId(), pageable
        );
        // Сделали маппинг через StreamAPI каждой сущности в Reservation (бизнесовой сущности)

        return allEntities.stream()
                .map(mapper::toDomain)
                .toList();
    }

    public Reservation createReservation(Reservation reservationToCreate) {
        if (reservationToCreate.status() != null){
            throw new IllegalArgumentException(("reservation status should be empty"));
        }

        if (!reservationToCreate.endDate().isAfter(reservationToCreate.startDate())){
            throw new IllegalArgumentException(("reservation start date should be after end date"));
        }

        var entityToSave = mapper.toEntity(reservationToCreate);
        entityToSave.setStatus(ReservationStatus.PENDING);


        // Уже с проставленным id
        var savedEntity = repository.save(entityToSave);
        return mapper.toDomain(savedEntity);
    }

    public Reservation updateReservation(Long id, Reservation reservationToUpdate) {

        var reservationEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Reservation with id " + id + " not found"));

        if(reservationEntity.getStatus() != ReservationStatus.PENDING){
            throw new IllegalArgumentException(("Cannot modify reservation status=" + reservationEntity.getStatus()));
        }

        if (!reservationToUpdate.endDate().isAfter(reservationToUpdate.startDate())){
            throw new IllegalArgumentException(("reservation start date should be after end date"));
        }

        var reservationToSave = mapper.toEntity(reservationToUpdate);
        reservationToSave.setStatus(ReservationStatus.PENDING);
        reservationToSave.setId(reservationEntity.getId());

        var savedEntity = repository.save(reservationToSave);
        return mapper.toDomain(savedEntity);
    }

    @Transactional
    public void cancelReservation(Long id) {
        if (!repository.existsById(id)){
            throw new EntityNotFoundException("Reservation with id " + id + " not found");
        }

        var reservation = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Reservation with id " + id + " not found"));

        if (reservation.getStatus().equals(ReservationStatus.APPROVED)){
            throw new IllegalStateException("Cannot cancel approved reservation");
        }

        if (reservation.getStatus().equals(ReservationStatus.CANCELLED)){
            throw new IllegalStateException("Cannot cancel already cancelled reservation");
        }

        repository.setStatus(id, ReservationStatus.CANCELLED);
        log.info("Reservation with id={} has been successfully cancelled", id);
    }

    public Reservation approveReservation(Long id) {
        var reservationEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Reservation with id " + id + " not found"));

        if (reservationEntity.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalArgumentException(("Cannot Approve Reservation: status=" + reservationEntity.getStatus()));
        }

        var isAvailableToApprove = reservationAvailabilityService.isReservationAvailable(
                reservationEntity.getRoomId(),
                reservationEntity.getStartDate(),
                reservationEntity.getEndDate()
        );

        if (!isAvailableToApprove){
            throw new IllegalStateException(("Cannot Approve Reservation"));
        }

        reservationEntity.setStatus(ReservationStatus.APPROVED);

        var savedEntity = repository.save(reservationEntity);
        return mapper.toDomain(savedEntity);
    }
}
