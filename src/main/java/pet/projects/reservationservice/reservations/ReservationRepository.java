package pet.projects.reservationservice.reservations;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<ReservationEntity, Long> {
// JpaRepository - интерфейс из JPA Starter, в нем много методов по работе с бд
// Из-за того, что мы просто наследуемся, в ReservationService он создастся как Bean

    // или можно с помощью аннотации @Query конкретно написать запрос на JPQL
    //@Query("select r from ReservationEntity r where r.status= :status")
    // Но можно добавить nativeQuery = true и тогда будет голый SQL
    @Query(value = "select * from reservations r where r.status= :status", nativeQuery = true)
    List<ReservationEntity> findAllByStatusIs(ReservationStatus status);

    // Spring автоматически создает под капотом метод, который ищет по конкретному статусу
    List<ReservationEntity> findAllByEndDateAndRoomId(LocalDate endDate, Long roomId);

    // Обновление полей таблицы
    // При обновлении (Modifying) всегда должно быть Transactional!
    @Transactional
    @Modifying
    @Query("""

            update ReservationEntity r
        set r.userId = :userId,
            r.roomId = :roomId,
            r.startDate = :startDate,
            r.endDate = :endDate,
            r.status = :status
        where r.id = :id
        """)
    int updateAllFields(
            @Param("id") Long id,
            @Param("userId") Long userId,
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate")  LocalDate endDate,
            @Param("status") ReservationStatus status
    );

    // Transactional для этого метода описан на уровне Сервиса
    @Modifying
    @Query("""
            update ReservationEntity r 
            set r.status = :status 
            where r.id = :id""")
    void setStatus(@Param("id") Long id,
                   @Param("status") ReservationStatus reservationStatus);

    @Query("""
           select r.id from ReservationEntity r
           where r.roomId = :roomId
           and :startDate < r.endDate
           and r.startDate < :endDate
           and r.status = :status
           """)
    List<Long> findConflictReservationsIds(@Param("roomId") Long roomId,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate,
    @Param("status") ReservationStatus status);

    @Query("""
           select r from ReservationEntity r
           where (:roomId IS NULL OR r.roomId = :roomId)
           and (:userId IS NULL OR r.userId = :userId)
           """)
    List<ReservationEntity> searchAllByFilter(@Param("userId") Long userId,
                                              @Param("roomId") Long roomId,
                                              Pageable pageable
    );

}