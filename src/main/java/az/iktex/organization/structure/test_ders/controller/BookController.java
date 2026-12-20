package az.iktex.organization.structure.test_ders.controller;

import az.iktex.organization.structure.test_ders.request.BookRequest;
import az.iktex.organization.structure.test_ders.response.BookResponse;
import az.iktex.organization.structure.test_ders.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Book", description = "Kitabların idarə olunması və müəlliflərlə əlaqəsi")
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @Operation(
            summary = "Yeni kitab yarat",
            description = "Yeni kitab yaradır və 201 qaytarır. "
                    + "Validasiya xətasında 400 (ERR-1000); "
                    + "kitab artıq mövcuddursa 409 (ERR-2501)."
    )
    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.create(request));
    }

    @Operation(
            summary = "Kitabı ID ilə tap",
            description = "Tapılmasa 404 (ERR-2500). ID rəqəm deyilsə 400 (ERR-1003)."
    )
    @GetMapping("/{id}")
    public BookResponse getById(@PathVariable Long id) {
        return bookService.getById(id);
    }

    @Operation(
            summary = "Kitabları siyahıla",
            description = "Bütün kitabları qaytarır. İstəyə bağlı title parametri ilə adına görə süzgəcdən keçirir."
    )
    @GetMapping
    public List<BookResponse> getAll(@RequestParam(required = false) String title) {
        return bookService.getAll(title);
    }

    @Operation(
            summary = "Verilmiş qiymətdən ucuz kitablar",
            description = "Qiyməti price-dan az olan kitabları qaytarır. "
                    + "Parametr çatışmırsa 400 (ERR-1004), düzgün rəqəm deyilsə 400 (ERR-1003)."
    )
    @GetMapping("/cheaper-than")
    public List<BookResponse> getCheaperThan(@RequestParam BigDecimal price) {
        return bookService.getCheaperThan(price);
    }

    @Operation(
            summary = "Kitabı yenilə",
            description = "Kitab tapılmasa 404 (ERR-2500); "
                    + "validasiya xətasında 400 (ERR-1000); "
                    + "məlumat artıq başqa kitabda varsa 409 (ERR-2501)."
    )
    @PutMapping("/{id}")
    public BookResponse update(@PathVariable Long id,
                               @Valid @RequestBody BookRequest request) {
        return bookService.update(id, request);
    }

    @Operation(
            summary = "Kitabı sil",
            description = "Uğurlu silmədə 204 qaytarır. Tapılmasa 404 (ERR-2500)."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Kitaba müəllif əlavə et",
            description = "Müəllifi kitaba bağlayır və 201 qaytarır. "
                    + "Kitab tapılmasa 404 (ERR-2500); müəllif tapılmasa 404 (ERR-2400); "
                    + "müəllif artıq bu kitaba bağlıdırsa 409 (ERR-2502)."
    )
    @PostMapping("/{bookId}/authors/{authorId}")
    public ResponseEntity<BookResponse> addAuthor(@PathVariable Long bookId,
                                                  @PathVariable Long authorId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.addAuthor(bookId, authorId));
    }

    @Operation(
            summary = "Kitabdan müəllifi çıxar",
            description = "Müəllifin kitabla əlaqəsini silir və 204 qaytarır. "
                    + "Kitab tapılmasa 404 (ERR-2500); müəllif tapılmasa 404 (ERR-2400); "
                    + "müəllif bu kitaba bağlı deyilsə 404 (ERR-2503)."
    )
    @DeleteMapping("/{bookId}/authors/{authorId}")
    public ResponseEntity<Void> removeAuthor(@PathVariable Long bookId,
                                             @PathVariable Long authorId) {
        bookService.removeAuthor(bookId, authorId);
        return ResponseEntity.noContent().build();
    }
}