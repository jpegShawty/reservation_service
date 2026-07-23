package pet.projects.reservationservice.users;

import jakarta.persistence.*;
import pet.projects.reservationservice.reservations.ReservationStatus;

import java.time.LocalDate;

@Table(name = "users")
@Entity
public class UserEntity {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // nullable = false - не дает записать в бд null в эту колонку
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "phone", nullable = false, unique = true)
    private String phone;

    @Column(name = "created_at", nullable = false)
    private LocalDate createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDate updatedAt;

    @Enumerated(EnumType.STRING) // в БД будет вместо enum - строка
    @Column(name = "role", nullable = false)
    private UserRole role;

    public UserEntity() {}

    public UserEntity(Long id, String email, String firstName, String lastName, String phone, LocalDate createdAt, LocalDate updatedAt, UserRole role) {
        this.id = id;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.role = role;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public  void setEmail(String email) {this.email = email;}

    public String getEmail() {return email;}

    public void setFirstName(String firstName) {this.firstName = firstName;}

    public String getFirstName() {return firstName;}

    public void setLastName(String lastName) {this.lastName = lastName;}

    public String getLastName() {return lastName;}

    public void setPhone(String phone) {this.phone = phone;}

    public String getPhone() {return phone;}

    public void setCreatedAt(LocalDate createdAt) {this.createdAt = createdAt;}

    public LocalDate getCreatedAt() {return createdAt;}

    public void setUpdatedAt(LocalDate updatedAt) {this.updatedAt = updatedAt;}

    public LocalDate getUpdatedAt() {return updatedAt;}

    public void setRole(UserRole role) {this.role = role;}

    public UserRole getRole() {return role;}

}