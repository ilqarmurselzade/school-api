package az.iktex.organization.structure.test_ders.entity;

import az.iktex.organization.structure.test_ders.entity.converter.GenderConverter;
import az.iktex.organization.structure.test_ders.enums.Gender;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "surname", nullable = false, length = 50)
    private String surname;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    // Bazada enumun adı yox, kodu (1 və ya 2) saxlanılır.
    @Convert(converter = GenderConverter.class)
    @Column(name = "gender_id", nullable = false)
    private Gender gender;

    // mappedBy = "user": əlaqəni Passport-dakı "user" sahəsi idarə edir, burada sütun yoxdur.
    // cascade = ALL: user-i saxlayanda/siləndə passport da onunla birlikdə saxlanılır/silinir.
    // orphanRemoval = true: passportu user-dən ayırsan (null etsən), bazadan silinir.
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    private Passport passport;

    // Helper: iki tərəfi eyni anda sinxron saxlayır.
    public void setPassport(Passport passport) {
        this.passport = passport;
        if (passport != null) {
            passport.setUser(this);
        }
    }
}