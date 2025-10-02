package org.example;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Tests paramétrés de la classe Library")
public class LibraryParameterizedTest {

    private Library library;

    @BeforeEach
    public void setUp() {
        library = new Library();
    }

    @ParameterizedTest
    @CsvSource({
            "0, 0, 0",  // 0 livres ajoutés, 0 empruntés, 0 disponibles
            "1, 0, 1",  // 1 livre ajouté, 0 emprunté, 1 disponible
            "3, 0, 3",  // 3 livres ajoutés, 0 emprunté, 3 disponibles
            "3, 1, 2",  // 3 livres ajoutés, 1 emprunté, 2 disponibles
            "5, 3, 2",  // 5 livres ajoutés, 3 empruntés, 2 disponibles
            "4, 4, 0",  // 4 livres ajoutés, 4 empruntés, 0 disponible
            "10, 5, 5", // 10 livres ajoutés, 5 empruntés, 5 disponibles
            "7, 2, 5",  // 7 livres ajoutés, 2 empruntés, 5 disponibles
            "2, 0, 2",  // 2 livres ajoutés, 0 emprunté, 2 disponibles
            "6, 6, 0"   // 6 livres ajoutés, 6 empruntés, 0 disponible
    })
    @DisplayName("countAvailableBooks() - Différents scénarios d'ajout et d'emprunt")
    public void countAvailableBooks_returnsExpectedCount(int nbAjoutes, int nbEmpruntes, int nbDisponiblesAttendu) {
        // Given - Ajouter des livres
        for (int i = 0; i < nbAjoutes; i++) {
            Book book = new Book("Livre " + i, "Auteur " + i);
            library.addBook(book);
        }

        // When - Emprunter des livres
        for (int i = 0; i < nbEmpruntes; i++) {
            library.borrowBook("Livre " + i);
        }

        // Then
        assertEquals(nbDisponiblesAttendu, library.countAvailableBooks(),
                String.format("Avec %d livres ajoutés et %d empruntés, on devrait avoir %d disponibles",
                        nbAjoutes, nbEmpruntes, nbDisponiblesAttendu));
    }
}