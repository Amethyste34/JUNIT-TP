package org.example;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InOrder;

@DisplayName("Tests Mockito de la classe Library avec service externe")
public class LibraryMockitoTest {

    private ExternalBookService mockService;
    private Library library;

    @BeforeEach
    public void setUp() {
        mockService = mock(ExternalBookService.class);
        library = new Library(mockService);
    }

    // ========================================
    // TESTS DE checkExternalAvailability()
    // ========================================

    @Test
    @DisplayName("checkExternalAvailability() - Retourne true quand le service indique disponible")
    public void checkExternalAvailability_returnsTrue_whenServiceIndicatesAvailable() {
        // Given
        when(mockService.isBookAvailable("1984")).thenReturn(true);

        // When
        boolean result = library.checkExternalAvailability("1984");

        // Then
        assertTrue(result);
        verify(mockService, times(1)).isBookAvailable("1984");
    }

    @Test
    @DisplayName("checkExternalAvailability() - Retourne false quand le service indique indisponible")
    public void checkExternalAvailability_returnsFalse_whenServiceIndicatesUnavailable() {
        // Given
        when(mockService.isBookAvailable("Le Seigneur des Anneaux")).thenReturn(false);

        // When
        boolean result = library.checkExternalAvailability("Le Seigneur des Anneaux");

        // Then
        assertFalse(result);
        verify(mockService, times(1)).isBookAvailable("Le Seigneur des Anneaux");
    }

    @Test
    @DisplayName("checkExternalAvailability() - Lance une exception si le service n'est pas configuré")
    public void checkExternalAvailability_throwsException_whenServiceNotConfigured() {
        // Given
        Library libraryWithoutService = new Library();

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            libraryWithoutService.checkExternalAvailability("Test");
        });

        assertTrue(exception.getMessage().contains("External service not configured"));
    }

    // ========================================
    // TESTS DE importBookFromExternal()
    // ========================================

    @Test
    @DisplayName("importBookFromExternal() - Ajoute le livre quand le service le retourne")
    public void importBookFromExternal_addsBook_whenServiceReturnsBook() {
        // Given
        Book externalBook = new Book("1984", "George Orwell");
        when(mockService.fetchBookDetails("1984")).thenReturn(externalBook);

        // When
        library.importBookFromExternal("1984");

        // Then
        assertEquals(1, library.getLivres().size());
        assertTrue(library.getLivres().contains(externalBook));
        verify(mockService, times(1)).fetchBookDetails("1984");
    }

    @Test
    @DisplayName("importBookFromExternal() - Lance une exception quand le service retourne null")
    public void importBookFromExternal_throwsException_whenServiceReturnsNull() {
        // Given
        when(mockService.fetchBookDetails("Livre Inexistant")).thenReturn(null);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            library.importBookFromExternal("Livre Inexistant");
        });

        assertTrue(exception.getMessage().contains("Book not found in external service"));
        assertTrue(exception.getMessage().contains("Livre Inexistant"));
        verify(mockService, times(1)).fetchBookDetails("Livre Inexistant");
    }

    @Test
    @DisplayName("importBookFromExternal() - Lance une exception si le service n'est pas configuré")
    public void importBookFromExternal_throwsException_whenServiceNotConfigured() {
        // Given
        Library libraryWithoutService = new Library();

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            libraryWithoutService.importBookFromExternal("Test");
        });

        assertTrue(exception.getMessage().contains("External service not configured"));
    }

    // ========================================
    // TESTS AVANCÉS - Multiples appels
    // ========================================

    @Test
    @DisplayName("checkExternalAvailability() - Vérifier plusieurs appels pour différents titres")
    public void checkExternalAvailability_handlesMultipleCalls() {
        // Given
        when(mockService.isBookAvailable("1984")).thenReturn(true);
        when(mockService.isBookAvailable("Brave New World")).thenReturn(false);
        when(mockService.isBookAvailable("Fahrenheit 451")).thenReturn(true);

        // When
        boolean result1 = library.checkExternalAvailability("1984");
        boolean result2 = library.checkExternalAvailability("Brave New World");
        boolean result3 = library.checkExternalAvailability("Fahrenheit 451");

        // Then
        assertTrue(result1);
        assertFalse(result2);
        assertTrue(result3);

        verify(mockService, times(1)).isBookAvailable("1984");
        verify(mockService, times(1)).isBookAvailable("Brave New World");
        verify(mockService, times(1)).isBookAvailable("Fahrenheit 451");
        verify(mockService, times(3)).isBookAvailable(anyString());
    }

    @Test
    @DisplayName("Vérifier l'ordre des appels au service externe")
    public void verifyOrderOfCalls() {
        // Given
        when(mockService.isBookAvailable(anyString())).thenReturn(true);

        // When
        library.checkExternalAvailability("Premier");
        library.checkExternalAvailability("Deuxième");
        library.checkExternalAvailability("Troisième");

        // Then - Vérifier l'ordre
        InOrder inOrder = inOrder(mockService);
        inOrder.verify(mockService).isBookAvailable("Premier");
        inOrder.verify(mockService).isBookAvailable("Deuxième");
        inOrder.verify(mockService).isBookAvailable("Troisième");
    }

    @Test
    @DisplayName("importBookFromExternal() - Importer plusieurs livres")
    public void importBookFromExternal_importsMultipleBooks() {
        // Given
        Book book1 = new Book("1984", "George Orwell");
        Book book2 = new Book("Animal Farm", "George Orwell");
        Book book3 = new Book("Homage to Catalonia", "George Orwell");

        when(mockService.fetchBookDetails("1984")).thenReturn(book1);
        when(mockService.fetchBookDetails("Animal Farm")).thenReturn(book2);
        when(mockService.fetchBookDetails("Homage to Catalonia")).thenReturn(book3);

        // When
        library.importBookFromExternal("1984");
        library.importBookFromExternal("Animal Farm");
        library.importBookFromExternal("Homage to Catalonia");

        // Then
        assertEquals(3, library.getLivres().size());
        assertTrue(library.getLivres().contains(book1));
        assertTrue(library.getLivres().contains(book2));
        assertTrue(library.getLivres().contains(book3));

        verify(mockService, times(3)).fetchBookDetails(anyString());
    }

    @Test
    @DisplayName("Vérifier qu'aucun autre appel n'est fait au mock")
    public void verifyNoMoreInteractions() {
        // Given
        when(mockService.isBookAvailable("Test")).thenReturn(true);

        // When
        library.checkExternalAvailability("Test");

        // Then
        verify(mockService).isBookAvailable("Test");
    }

    @Test
    @DisplayName("Scénario complexe - Vérifier disponibilité puis importer")
    public void complexScenario_checkThenImport() {
        // Given
        Book book = new Book("The Hobbit", "J.R.R. Tolkien");
        when(mockService.isBookAvailable("The Hobbit")).thenReturn(true);
        when(mockService.fetchBookDetails("The Hobbit")).thenReturn(book);

        // When
        boolean isAvailable = library.checkExternalAvailability("The Hobbit");
        if (isAvailable) {
            library.importBookFromExternal("The Hobbit");
        }

        // Then
        assertTrue(isAvailable);
        assertEquals(1, library.getLivres().size());

        InOrder inOrder = inOrder(mockService);
        inOrder.verify(mockService).isBookAvailable("The Hobbit");
        inOrder.verify(mockService).fetchBookDetails("The Hobbit");
    }
}