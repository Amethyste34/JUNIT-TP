package org.example;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

@DisplayName("Tests unitaires de la classe Library")
public class LibraryTest {

    private Library library;
    private Book book1;
    private Book book2;
    private Book book3;

    @BeforeEach
    public void setUp() {
        library = new Library();
        book1 = new Book("Java pour les nuls", "John Doe");
        book2 = new Book("Design Patterns", "Gang of Four");
        book3 = new Book("Clean Code", "Robert Martin");
    }

    // ========================================
    // TESTS DE addBook()
    // ========================================

    @Test
    @DisplayName("addBook() - Ajouter un livre et vérifier qu'il est présent")
    public void addBook_addsBookToLibrary() {
        // Given & When
        library.addBook(book1);

        // Then
        assertEquals(1, library.getLivres().size());
        assertTrue(library.getLivres().contains(book1));
    }

    @Test
    @DisplayName("addBook() - Ajouter plusieurs livres")
    public void addBook_addsMultipleBooks() {
        // Given & When
        library.addBook(book1);
        library.addBook(book2);
        library.addBook(book3);

        // Then
        assertEquals(3, library.getLivres().size());
        assertTrue(library.getLivres().contains(book1));
        assertTrue(library.getLivres().contains(book2));
        assertTrue(library.getLivres().contains(book3));
    }

    // ========================================
    // TESTS DE borrowBook()
    // ========================================

    @Test
    @DisplayName("borrowBook() - Emprunter un livre disponible réussit")
    public void borrowBook_succeeds_whenBookIsAvailable() {
        // Given
        library.addBook(book1);
        assertTrue(book1.isDisponible());

        // When
        boolean result = library.borrowBook("Java pour les nuls");

        // Then
        assertTrue(result);
        assertFalse(book1.isDisponible());
    }

    @Test
    @DisplayName("borrowBook() - Emprunter un livre non existant échoue")
    public void borrowBook_fails_whenBookDoesNotExist() {
        // Given - bibliothèque vide

        // When
        boolean result = library.borrowBook("Livre inexistant");

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("borrowBook() - Emprunter un livre déjà emprunté échoue")
    public void borrowBook_fails_whenBookAlreadyBorrowed() {
        // Given
        library.addBook(book1);
        library.borrowBook("Java pour les nuls");
        assertFalse(book1.isDisponible());

        // When
        boolean result = library.borrowBook("Java pour les nuls");

        // Then
        assertFalse(result);
        assertFalse(book1.isDisponible());
    }

    // ========================================
    // TESTS DE returnBook()
    // ========================================

    @Test
    @DisplayName("returnBook() - Retourner un livre emprunté le rend disponible")
    public void returnBook_makesBookAvailable_whenBookWasBorrowed() {
        // Given
        library.addBook(book1);
        library.borrowBook("Java pour les nuls");
        assertFalse(book1.isDisponible());

        // When
        boolean result = library.returnBook("Java pour les nuls");

        // Then
        assertTrue(result);
        assertTrue(book1.isDisponible());
    }

    @Test
    @DisplayName("returnBook() - Retourner un livre déjà disponible échoue")
    public void returnBook_fails_whenBookIsAlreadyAvailable() {
        // Given
        library.addBook(book1);
        assertTrue(book1.isDisponible());

        // When
        boolean result = library.returnBook("Java pour les nuls");

        // Then
        assertFalse(result);
        assertTrue(book1.isDisponible());
    }

    @Test
    @DisplayName("returnBook() - Retourner un livre inexistant échoue")
    public void returnBook_fails_whenBookDoesNotExist() {
        // Given - bibliothèque vide

        // When
        boolean result = library.returnBook("Livre inexistant");

        // Then
        assertFalse(result);
    }

    // ========================================
    // TESTS DE countAvailableBooks()
    // ========================================

    @Test
    @DisplayName("countAvailableBooks() - Aucun livre disponible")
    public void countAvailableBooks_returnsZero_whenNoBooks() {
        // Given - bibliothèque vide

        // When
        int count = library.countAvailableBooks();

        // Then
        assertEquals(0, count);
    }

    @Test
    @DisplayName("countAvailableBooks() - Tous les livres sont disponibles")
    public void countAvailableBooks_returnsCorrectCount_whenAllBooksAvailable() {
        // Given
        library.addBook(book1);
        library.addBook(book2);
        library.addBook(book3);

        // When
        int count = library.countAvailableBooks();

        // Then
        assertEquals(3, count);
    }

    @Test
    @DisplayName("countAvailableBooks() - Certains livres sont empruntés")
    public void countAvailableBooks_returnsCorrectCount_whenSomeBooksAreBorrowed() {
        // Given
        library.addBook(book1);
        library.addBook(book2);
        library.addBook(book3);
        library.borrowBook("Java pour les nuls");
        library.borrowBook("Design Patterns");

        // When
        int count = library.countAvailableBooks();

        // Then
        assertEquals(1, count);
    }

    @Test
    @DisplayName("countAvailableBooks() - Tous les livres sont empruntés")
    public void countAvailableBooks_returnsZero_whenAllBooksAreBorrowed() {
        // Given
        library.addBook(book1);
        library.addBook(book2);
        library.borrowBook("Java pour les nuls");
        library.borrowBook("Design Patterns");

        // When
        int count = library.countAvailableBooks();

        // Then
        assertEquals(0, count);
    }

    // ========================================
    // TESTS SUPPLÉMENTAIRES
    // ========================================

    @Test
    @DisplayName("Scénario complet - Emprunter et retourner plusieurs fois")
    public void complexScenario_borrowAndReturnMultipleTimes() {
        // Given
        library.addBook(book1);

        // When & Then - Premier cycle
        assertTrue(library.borrowBook("Java pour les nuls"));
        assertFalse(book1.isDisponible());

        assertTrue(library.returnBook("Java pour les nuls"));
        assertTrue(book1.isDisponible());

        // When & Then - Deuxième cycle
        assertTrue(library.borrowBook("Java pour les nuls"));
        assertFalse(book1.isDisponible());

        assertTrue(library.returnBook("Java pour les nuls"));
        assertTrue(book1.isDisponible());
    }

    @Test
    @DisplayName("getLivres() - Retourne la liste des livres")
    public void getLivres_returnsListOfBooks() {
        // Given
        library.addBook(book1);
        library.addBook(book2);

        // When
        var livres = library.getLivres();

        // Then
        assertNotNull(livres);
        assertEquals(2, livres.size());
    }
}