package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonList_remove_Test {

    private SingletonList<String> singletonList;

    /* -------------------------------------------------------------
     *  Simple custom type used in one of the test groups.
     * ------------------------------------------------------------- */
    private static final class CustomType {

        private final String data;

        CustomType(String data) {
            this.data = data;
        }

        @Override
        public String toString() {
            return "CustomType{" + "data='" + data + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default list used by most tests – contains a single element "element".
        singletonList = new SingletonList<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC and avoid accidental reuse.
        singletonList = null;
    }

    /**
     * Helper that asserts the list still contains exactly the expected element.
     */
    private static <T> void assertListUnchanged(SingletonList<T> list, T expectedElement) {
        assertEquals(1, list.size(), "List size must remain 1 after failed removal");
        assertTrue(list.contains(expectedElement), "List must still contain the original element");
    }

    private static Stream<Arguments> removeUnsupportedOperationProvider() {
        return Stream.of(// null argument
        Arguments.of((Object) null), // non‑null String
        Arguments.of((Object) "test"), // Integer
        Arguments.of((Object) Integer.valueOf(123)));
    }

    private static Stream<Arguments> removeUnsupportedOperationWithElementProvider() {
        return Stream.of(// exact stored element
        Arguments.of((Object) "singleton"), // new Object instance
        Arguments.of((Object) new Object()), // user‑defined class instance
        Arguments.of((Object) new CustomType("data")));
    }

    private static Stream<Arguments> removeUnsupportedOperationVariousTypesProvider() {
        return Stream.of(Arguments.of((Object) Boolean.TRUE), Arguments.of((Object) Double.valueOf(3.14)), Arguments.of((Object) Arrays.asList("a", "b")), Arguments.of((Object) new HashMap<>()), Arguments.of((Object) new int[] { 1, 2, 3 }), Arguments.of((Object) (Runnable) () -> {
        }), Arguments.of((Object) DayOfWeek.MONDAY), Arguments.of((Object) new BigDecimal("10.5")));
    }

    @Test
    void removeObject_throwsUnsupportedOperationException() {
        // GIVEN a singleton list containing a single element
        assertEquals(1, singletonList.size(), "Pre‑condition: list should contain exactly one element");
        assertTrue(singletonList.contains("element"));
        // WHEN attempting to remove the element by object
        // THEN an UnsupportedOperationException is thrown and the list remains unchanged
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.remove("element"), "remove(Object) should throw UnsupportedOperationException");
        assertEquals("Cannot remove item from singleton list", ex.getMessage());
        // Verify the list state has not changed
        assertEquals(1, singletonList.size(), "List size must remain unchanged after failed removal");
        assertTrue(singletonList.contains("element"));
    }

    @Test
    void removeObject_onEmptySingletonList_throwsUnsupportedOperationException() {
        // GIVEN a SingletonList created with the no‑arg constructor (internally holds UNINITIALIZED)
        SingletonList<String> emptySingleton = new SingletonList<>();
        // WHEN attempting to remove any object
        // THEN the same UnsupportedOperationException is thrown
        assertThrows(UnsupportedOperationException.class, () -> emptySingleton.remove("any"), "remove(Object) should always throw UnsupportedOperationException");
        // The list should still report size 1 (the sentinel element) – behavior defined by the class
        assertEquals(1, emptySingleton.size(), "Even the no‑arg constructed list reports size 1 (contains the sentinel element)");
    }

    @ParameterizedTest(name = "[{index}] remove({0}) throws UnsupportedOperationException")
    @MethodSource("removeUnsupportedOperationProvider")
    void removeUnsupportedOperation(Object o) {
        // GIVEN a singleton list with a known element ("element")
        assertEquals(1, singletonList.size());
        assertTrue(singletonList.contains("element"));
        // WHEN attempting to remove the supplied object
        // THEN an UnsupportedOperationException is thrown with the correct message
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.remove(o), "remove(Object) should always throw UnsupportedOperationException");
        assertEquals("Cannot remove item from singleton list", ex.getMessage());
        // AND the list remains unchanged
        assertListUnchanged(singletonList, "element");
    }

    @ParameterizedTest(name = "[{index}] remove({0}) on list holding \"singleton\" throws UnsupportedOperationException")
    @MethodSource("removeUnsupportedOperationWithElementProvider")
    void removeUnsupportedOperationWithElement(Object o) {
        // GIVEN a SingletonList that holds the exact element "singleton"
        SingletonList<String> list = new SingletonList<>("singleton");
        assertEquals(1, list.size());
        assertTrue(list.contains("singleton"));
        // WHEN attempting to remove the supplied object
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.remove(o), "remove(Object) should always throw UnsupportedOperationException");
        assertEquals("Cannot remove item from singleton list", ex.getMessage());
        // AND the list remains unchanged
        assertListUnchanged(list, "singleton");
    }

    @ParameterizedTest(name = "[{index}] remove({0}) throws UnsupportedOperationException")
    @MethodSource("removeUnsupportedOperationVariousTypesProvider")
    void removeUnsupportedOperationVariousTypes(Object o) {
        // GIVEN the default singleton list ("element")
        assertEquals(1, singletonList.size());
        assertTrue(singletonList.contains("element"));
        // WHEN attempting to remove the supplied object
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.remove(o), "remove(Object) should always throw UnsupportedOperationException");
        assertEquals("Cannot remove item from singleton list", ex.getMessage());
        // AND the list remains unchanged
        assertListUnchanged(singletonList, "element");
    }
}
