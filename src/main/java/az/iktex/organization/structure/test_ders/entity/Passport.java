package az.iktex.organization.structure.test_ders.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "passports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Passport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "serial_number", nullable = false, unique = true, length = 20)
    private String serialNumber;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(nullable = false, length = 50)
    private String country;

    // Owner tərəf: user_id sütunu məhz bu cədvəldə (passports) saxlanılır.
    // LAZY: passportu oxuyanda user avtomatik yüklənmir, yalnız lazım olanda yüklənir.
    // unique = true: bir user-in yalnız bir passportu ola bilər.
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", unique = true,
            foreignKey = @ForeignKey(name = "fk_passport_user"))
    private User user;
}