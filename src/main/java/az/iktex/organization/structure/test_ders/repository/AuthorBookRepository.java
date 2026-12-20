package az.iktex.organization.structure.test_ders.repository;

import az.iktex.organization.structure.test_ders.entity.AuthorBook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AuthorBookRepository extends JpaRepository<AuthorBook, Long> {

    // ---------- ORM (derived query) ----------
    boolean existsByAuthorIdAndBookId(Long authorId, Long bookId);

    Optional<AuthorBook> findByAuthorIdAndBookId(Long authorId, Long bookId);

    long countByBookId(Long bookId);

    // ---------- JPQL ----------
    @Query("select count(ab) from AuthorBook ab where ab.author.id = :authorId")
    long countByAuthor(@Param("authorId") Long authorId);

    @Query("select ab from AuthorBook ab join fetch ab.author join fetch ab.book where ab.id = :id")
    Optional<AuthorBook> findByIdWithDetails(@Param("id") Long id);
}