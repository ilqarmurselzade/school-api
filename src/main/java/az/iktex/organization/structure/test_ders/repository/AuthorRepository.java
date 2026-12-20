package az.iktex.organization.structure.test_ders.repository;

import az.iktex.organization.structure.test_ders.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    // ---------- ORM (derived query) ----------
    boolean existsByNameAndSurname(String name, String surname);

    boolean existsByNameAndSurnameAndIdNot(String name, String surname, Long id);

    List<Author> findAllByCountry(String country);

    // ---------- JPQL ----------
    @Query("select a from Author a where a.authorBooks is empty")
    List<Author> findAllWithoutBooks();

    @Query("select a from Author a order by a.surname, a.name")
    List<Author> findAllOrdered();
}