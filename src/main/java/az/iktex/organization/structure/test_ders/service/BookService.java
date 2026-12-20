package az.iktex.organization.structure.test_ders.service;

import az.iktex.organization.structure.test_ders.entity.Author;
import az.iktex.organization.structure.test_ders.entity.AuthorBook;
import az.iktex.organization.structure.test_ders.entity.Book;
import az.iktex.organization.structure.test_ders.mapper.BookMapper;
import az.iktex.organization.structure.test_ders.repository.AuthorBookRepository;
import az.iktex.organization.structure.test_ders.repository.AuthorRepository;
import az.iktex.organization.structure.test_ders.repository.BookRepository;
import az.iktex.organization.structure.test_ders.request.BookRequest;
import az.iktex.organization.structure.test_ders.response.BookResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final AuthorBookRepository authorBookRepository;
    private final BookMapper bookMapper;

    @Transactional
    public BookResponse create(BookRequest request) {
        if (bookRepository.existsByTitle(request.title())) {
            throw new IllegalStateException("Book already exists: " + request.title());
        }
        Book book = bookMapper.toEntity(request);
        return bookMapper.toResponse(bookRepository.save(book));
    }

    public BookResponse getById(Long id) {
        Book book = bookRepository.findByIdWithAuthors(id)
                .orElseThrow(() -> new EntityNotFoundException("Book not found: " + id));
        return bookMapper.toDetailResponse(book);
    }

    public List<BookResponse> getAll(String title) {
        List<Book> books = (title == null || title.isBlank())
                ? bookRepository.findAll()
                : bookRepository.findAllByTitleContainingIgnoreCase(title);
        return bookMapper.toResponseList(books);
    }

    public List<BookResponse> getCheaperThan(BigDecimal price) {
        return bookMapper.toResponseList(bookRepository.findAllByPriceLessThanEqualOrderByPriceAsc(price));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        Book book = findBook(id);
        if (bookRepository.existsByTitleAndIdNot(request.title(), id)) {
            throw new IllegalStateException("Book title already used: " + request.title());
        }
        bookMapper.updateEntity(request, book);
        return bookMapper.toResponse(book);
    }

    @Transactional
    public void delete(Long id) {
        Book book = findBook(id);
        // authorBooks cascade ALL: author_book sətirləri silinir, müəlliflər qalır
        bookRepository.delete(book);
    }

    @Transactional
    public BookResponse addAuthor(Long bookId, Long authorId) {
        Book book = findBook(bookId);
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new EntityNotFoundException("Author not found: " + authorId));
        if (authorBookRepository.existsByAuthorIdAndBookId(authorId, bookId)) {
            throw new IllegalStateException("Author is already linked to this book");
        }
        AuthorBook authorBook = new AuthorBook();
        authorBook.setAuthor(author);
        authorBook.setBook(book);
        authorBookRepository.save(authorBook);
        return getById(bookId);
    }

    @Transactional
    public void removeAuthor(Long bookId, Long authorId) {
        AuthorBook authorBook = authorBookRepository.findByAuthorIdAndBookId(authorId, bookId)
                .orElseThrow(() -> new EntityNotFoundException("Author is not linked to this book"));
        authorBookRepository.delete(authorBook);
    }

    private Book findBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book not found: " + id));
    }
}