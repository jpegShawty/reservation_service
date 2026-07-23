package pet.projects.reservationservice.rooms;


import jakarta.persistence.*;
import pet.projects.reservationservice.reservations.ReservationStatus;

import java.time.LocalDate;

@Table(name = "rooms")
@Entity
public class RoomEntity {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // nullable = false - не дает записать в бд null в эту колонку
    @Column(name = "number", nullable = false, unique = true)
    private String number;

    @Column(name = "type", nullable = false)
    private String type;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @Column(name = "price_one_night", nullable = false)
    private int priceOneNight;

    public RoomEntity() {}

    public RoomEntity(Long id, String number, String type, int capacity, int priceOneNight) {
        this.id = id;
        this.number = number;
        this.type = type;
        this.capacity = capacity;
        this.priceOneNight = priceOneNight;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {this.number = number;}

    public String getType() {
        return type;
    }

    public void setType(String type) {this.type = type;}

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {this.capacity = capacity;}

    public int getPriceOneNight() {
        return priceOneNight;
    }

    public void setPriceOneNight(int priceOneNight) {this.priceOneNight = priceOneNight;}
}
