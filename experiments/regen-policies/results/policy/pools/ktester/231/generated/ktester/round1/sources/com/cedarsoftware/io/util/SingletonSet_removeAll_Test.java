package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonSet_removeAll_Test {

    private SingletonSet<String> emptySet;

    private SingletonSet<String> nonEmptySet;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference.
        emptySet = new SingletonSet<>();
        nonEmptySet = new SingletonSet<>("value");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify references – not strictly required but keeps the pattern clear.
        emptySet = null;
        nonEmptySet = null;
    }

    /**
     * Supplies a stream of arguments representing the various collections
     * (and a null) that should all trigger the same exception.
     */
    private static Stream<Arguments> removeAllProvider() {
        return Stream.of(// 1. null collection
        Arguments.of(null, "null collection"), // 2. empty collection
        Arguments.of(Collections.emptyList(), "Collections.emptyList()"), // 3. single element list
        Arguments.of(Arrays.asList("a"), "Arrays.asList(\"a\")"), // 4. multiple elements list (mixed types)
        Arguments.of(Arrays.asList(1, 2, 3), "Arrays.asList(1, 2, 3)"), // 5. HashSet with two strings
        Arguments.of(new HashSet<>(Arrays.asList("x", "y")), "new HashSet<>(Arrays.asList(\"x\", \"y\"))"), // 6. Singleton collection via Collections.singleton
        Arguments.of(Collections.singleton("single"), "Collections.singleton(\"single\")"), // 7. Unmodifiable Set view
        Arguments.of(Collections.unmodifiableSet(new HashSet<>(Arrays.asList("a", "b"))), "Collections.unmodifiableSet(new HashSet<>(Arrays.asList(\"a\", \"b\")))"), // 8. Empty mutable ArrayList
        Arguments.of(new ArrayList<>(), "new ArrayList<>()"), // 9. List containing a single null element
        Arguments.of(Arrays.asList((Object) null), "Arrays.asList((Object) null)"), // 10. LinkedHashSet with three elements
        Arguments.of(new LinkedHashSet<>(Arrays.asList("x", "y", "z")), "new LinkedHashSet<>(Arrays.asList(\"x\", \"y\", \"z\"))"));
    }

    @Test
    void removeAllOnEmptySetThrowsUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> emptySet.removeAll(Collections.singleton("any")));
        assertEquals("Cannot remove items from singleton set", ex.getMessage());
    }

    @Test
    void removeAllOnNonEmptySetThrowsUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> nonEmptySet.removeAll(Collections.singleton("value")));
        assertEquals("Cannot remove items from singleton set", ex.getMessage());
    }

    @Test
    void removeAllWithNullCollectionThrowsUnsupportedOperationException() {
        // The contract of the method is to throw UnsupportedOperationException
        // before any null‑check on the argument, so passing null still results
        // in the same exception.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> nonEmptySet.removeAll(null));
        assertEquals("Cannot remove items from singleton set", ex.getMessage());
    }

    @Test
    void removeAllWithEmptyCollectionThrowsUnsupportedOperationException() {
        // Even when the collection is empty, the operation is unsupported.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> nonEmptySet.removeAll(Collections.emptyList()));
        assertEquals("Cannot remove items from singleton set", ex.getMessage());
    }

    @Test
    void removeAllWithMultipleElementsCollectionThrowsUnsupportedOperationException() {
        List<String> many = List.of("a", "b", "c");
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> emptySet.removeAll(many));
        assertEquals("Cannot remove items from singleton set", ex.getMessage());
    }

    /* -------------------------------------------------------------------------
     *  Parameterized tests covering the exhaustive list of input collections
     *  described in the JSON test‑case specification.
     * ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: removeAll({1}) → UnsupportedOperationException")
    @MethodSource("removeAllProvider")
    void removeAllThrowsUnsupportedOperationException(Collection<?> collection, String description) {
        // The contract states that *any* call to removeAll must throw the same
        // UnsupportedOperationException, regardless of the argument (including null).
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> nonEmptySet.removeAll(collection));
        assertEquals("Cannot remove items from singleton set", ex.getMessage(), "Unexpected message for case: " + description);
    }
}