package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SingletonList_set_Test {

    private SingletonList<String> list;

    @BeforeEach
    void setupBeforeEach() {
        // By default initialise a list with a non‑null element.
        // Individual tests may replace this instance with a different one
        // (e.g., a list whose element is {@code null}) to match their scenario.
        list = new SingletonList<>("initial");
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        list = null;
    }

    /**
     * Provides the normal‑operation scenarios:
     *
     * <ul>
     *   <li>First call on a freshly created list whose element is {@code null}.</li>
     *   <li>Second call after a successful set, expecting the previous value.</li>
     *   <li>Setting a {@code null} value, expecting the current element to be returned.</li>
     * </ul>
     */
    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(// case 1: list initially null, set to "first"
        Arguments.of(// initial element (null)
        (String) null, // index
        0, // new element
        "first", // expected old element
        null, "When the list is newly created (element is null) and index 0 is used, set should replace the null with \"first\" and return the previous element (null)."), // case 2: list currently "first", set to "second"
        Arguments.of(// initial element
        "first", // index
        0, // new element
        "second", // expected old element
        "first", "After a previous successful set, calling set(0, \"second\") should return the old element \"first\" and store \"second\" as the new element."), // case 3: list currently "second", set to null
        Arguments.of(// initial element
        "second", // index
        0, // new element
        null, // expected old element
        "second", "Setting a null value at index 0 should return the current element \"second\" and replace it with null."));
    }

    /**
     * Provides the out‑of‑bounds index scenarios.
     */
    private static Stream<Arguments> outOfBoundsProvider() {
        return Stream.of(Arguments.of(-1, "any", "Calling set with a negative index should throw IndexOutOfBoundsException regardless of the element value."), Arguments.of(1, "any", "Calling set with an index greater than 0 should throw IndexOutOfBoundsException because the list can only contain a single element at index 0."));
    }

    @Test
    void set_ValidIndex_ReturnsOldElementAndUpdatesValue() {
        // given
        String newElement = "new";
        // when
        String old = list.set(0, newElement);
        // then
        assertEquals("initial", old, "set should return the previous element");
        assertEquals(newElement, list.get(0), "element at index 0 should be replaced with the new value");
        assertEquals(1, list.size(), "size must remain 1 after set");
    }

    @Test
    void set_NullElement_UpdatesToNullAndReturnsOld() {
        // given
        // list already contains "initial"
        // when
        String old = list.set(0, null);
        // then
        assertEquals("initial", old, "old element should be returned even when new element is null");
        assertNull(list.get(0), "element should now be null");
    }

    @Test
    void set_NegativeIndex_ThrowsIndexOutOfBoundsException() {
        // given
        int invalidIndex = -1;
        // when / then
        IndexOutOfBoundsException ex = assertThrows(IndexOutOfBoundsException.class, () -> list.set(invalidIndex, "any"));
        assertTrue(ex.getMessage().contains(String.valueOf(invalidIndex)), "exception message should contain the invalid index");
    }

    @Test
    void set_IndexGreaterThanZero_ThrowsIndexOutOfBoundsException() {
        // given
        int invalidIndex = 1;
        // when / then
        IndexOutOfBoundsException ex = assertThrows(IndexOutOfBoundsException.class, () -> list.set(invalidIndex, "any"));
        assertTrue(ex.getMessage().contains(String.valueOf(invalidIndex)), "exception message should contain the invalid index");
    }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("normalOperationProvider")
//     void set_NormalOperation_VariousScenarios(String initialElement, int index, String newElement, String expectedOld, String description) {
//         // The provider may supply a null for the initial element.
//         // Cast it safely to String (null is allowed).
//         String initialElement = (String) initialElementObj;
//         // Re‑initialise the list with the element required for this scenario.
//         list = new SingletonList<>(initialElement);
//         // Act
//         String old = list.set(index, newElement);
//         // Assert
//         assertEquals(expectedOld, old, () -> "Expected old element to be " + expectedOld + " but was " + old);
//         assertEquals(newElement, list.get(0), () -> "After set, element at index 0 should be the new value");
//         assertEquals(1, list.size(), "Size of SingletonList must always stay 1 after a set operation");
//     }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("outOfBoundsProvider")
    void set_IndexOutOfBounds_ThrowsException(int invalidIndex, String element, String description) {
        // Act & Assert
        IndexOutOfBoundsException ex = assertThrows(IndexOutOfBoundsException.class, () -> list.set(invalidIndex, element), () -> "Expected IndexOutOfBoundsException for index " + invalidIndex);
        assertTrue(ex.getMessage().contains(String.valueOf(invalidIndex)), "Exception message should contain the invalid index");
    }
}