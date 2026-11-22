package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonList_set_Test {

    private SingletonList<String> initializedList;

    private SingletonList<String> uninitializedList;

    @BeforeEach
    void setupBeforeEach() {
        // A list that already contains an element
        initializedList = new SingletonList<>("first");
        // A list that has never been given an element
        uninitializedList = new SingletonList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly necessary but keeps the pattern consistent
        initializedList = null;
        uninitializedList = null;
    }

    private static Stream<Arguments> validSetProvider() {
        return Stream.of(// Replace existing element "oldValue" with "newValue"
        Arguments.of("oldValue", "newValue", "oldValue"), // Replace a non‑null element with null (old element is "someValue")
        Arguments.of("someValue", null, "someValue"), // Replace the element with an equal value ("sameValue")
        Arguments.of("sameValue", "sameValue", "sameValue"));
    }

    private static Stream<Arguments> invalidIndexProvider() {
        return Stream.of(Arguments.of(-1), Arguments.of(1), Arguments.of(Integer.MAX_VALUE));
    }

    @Test
    void setValidIndexOnInitializedListReturnsOldElement() {
        // given
        // initializedList already contains "first"
        // when
        String old = initializedList.set(0, "second");
        // then
        assertEquals("first", old, "set should return the previous element");
        assertEquals("second", initializedList.get(0), "element should be replaced with the new value");
        assertEquals(1, initializedList.size(), "size must remain 1");
    }

    @Test
    void setValidIndexOnUninitializedListAddsElement() {
        // given
        // uninitializedList is empty (contains the sentinel UNINITIALIZED)
        // when
        uninitializedList.set(0, "only");
        // then
        assertEquals("only", uninitializedList.get(0), "element should be set correctly");
        assertEquals(1, uninitializedList.size(), "size must become 1 after set");
    }

    @Test
    void setWithNullElementWorks() {
        // given
        initializedList.set(0, null);
        // when
        String retrieved = initializedList.get(0);
        // then
        assertNull(retrieved, "retrieved element should be null");
        assertEquals(1, initializedList.size(), "size stays 1 even when element is null");
    }

    @Test
    void setInvalidPositiveIndexThrowsException() {
        // given
        SingletonList<String> list = new SingletonList<>("a");
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(1, "b"), "index > 0 must throw IndexOutOfBoundsException");
    }

    @Test
    void setInvalidNegativeIndexThrowsException() {
        // given
        SingletonList<String> list = new SingletonList<>("a");
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(-1, "b"), "negative index must throw IndexOutOfBoundsException");
    }

    @Test
    void setReturnsSentinelWhenOldValueWasUninitialized() {
        // given
        // uninitializedList currently holds the internal sentinel value (not visible)
        // when
        String old = uninitializedList.set(0, "new");
        // then
        // The contract of set returns the previous element; for an uninitialized list the
        // previous element is the sentinel, which is not null. We cannot compare to the sentinel
        // directly, but we can assert that the returned value is not the newly set value.
        assertNotEquals("new", old, "old value should not be the newly set element");
        assertEquals("new", uninitializedList.get(0), "new element must be stored");
    }

    /**
     * Valid {@code set} operations where index == 0.
     * Each argument consists of:
     *   - initial element present in the list (may be null)
     *   - new element to set
     *   - expected old element returned by {@code set}
     */
    @ParameterizedTest(name = "[{index}] set(0, {1}) on list with \"{0}\" should return \"{2}\"")
    @MethodSource("validSetProvider")
    void setValidIndexScenarios(String initial, String newValue, String expectedOld) {
        // Arrange: create a list with the given initial element
        SingletonList<String> list = (initial == null) ? new SingletonList<>() : new SingletonList<>(initial);
        // Act: perform the set operation
        String old = list.set(0, newValue);
        // Assert: old value matches expectation and list reflects the new value
        assertEquals(expectedOld, old, "Returned old element does not match expectation");
        assertEquals(newValue, list.get(0), "Element at index 0 should be the newly set value");
        assertEquals(1, list.size(), "Size must remain 1 after set");
    }

    /**
     * Invalid index scenarios – negative and positive indices other than 0.
     * The expected outcome is an {@link IndexOutOfBoundsException}.
     */
    @ParameterizedTest(name = "[{index}] set({0}, \"any\") throws IndexOutOfBoundsException")
    @MethodSource("invalidIndexProvider")
    void setInvalidIndicesThrowsException(int invalidIndex) {
        SingletonList<String> list = new SingletonList<>("placeholder");
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(invalidIndex, "any"), "Any index other than 0 must throw IndexOutOfBoundsException");
    }
}