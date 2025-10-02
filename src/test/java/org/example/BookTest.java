package org.example;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

@DisplayName("Tests unitaires de la classe Book")
public class BookTest {

    @Test
    @DisplayName("Constructeur - Créer un livre avec titre et auteur")
    public void constructor_createsBook_withTitleAndAuthor() {
        // Given & When
        Book book = new Book("1984", "George Orwell");

        // Then
        assertNotNull(book);
        assertEquals("1984", book.getTitre());
        assertEquals("George Orwell", book.getAuteur());
        assertTrue(book.isDisponible());
    }

    @Test
    @DisplayName("emprunter() - Rend le livre indisponible")
    public void emprunter_makesBookUnavailable() {
        // Given
        Book book = new Book("Clean Code", "Robert Martin");
        assertTrue(book.isDisponible());

        // When
        book.emprunter();

        // Then
        assertFalse(book.isDisponible());
    }

    @Test
    @DisplayName("retourner() - Rend le livre disponible")
    public void retourner_makesBookAvailable() {
        // Given
        Book book = new Book("Design Patterns", "Gang of Four");
        book.emprunter(); // Emprunter d'abord
        assertFalse(book.isDisponible());

        // When
        book.retourner();

        // Then
        assertTrue(book.isDisponible());
    }

    @Test
    @DisplayName("setDisponible() - Change la disponibilité du livre")
    public void setDisponible_changesAvailability() {
        // Given
        Book book = new Book("Java pour les nuls", "John Doe");
        assertTrue(book.isDisponible());

        // When
        book.setDisponible(false);

        // Then
        assertFalse(book.isDisponible());

        // When
        book.setDisponible(true);

        // Then
        assertTrue(book.isDisponible());
    }

    @Test
    @DisplayName("Scénario complet - Emprunter et retourner un livre")
    public void completeScenario_borrowAndReturn() {
        // Given
        Book book = new Book("The Hobbit", "J.R.R. Tolkien");

        // Then - Initial state
        assertTrue(book.isDisponible());

        // When - Emprunter
        book.emprunter();

        // Then
        assertFalse(book.isDisponible());

        // When - Retourner
        book.retourner();

        // Then
        assertTrue(book.isDisponible());
    }
}
