package com.cedarsoftware.io.util;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Iterator;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;

@ExtendWith(MockitoExtension.class)
class SingletonSet_add_Test {

    private static Stream<Arguments> firstAdditionProvider() {
        return Stream.of(// Adding a null element – allowed when the set is empty
        Arguments.of((Object) null), // Adding a non‑null element
        Arguments.of("firstElement"));
    }

//     @Test
//     void addFirstElementSucceeds() {
//         // GIVEN an empty SingletonSet
//         @SuppressWarnings("unchecked")
//         SingletonSet<Object> set = new SingletonSet<>();
//         // WHEN adding the first element (could be null)
//         boolean added = set.add(elementToAdd);
//         // THEN the operation reports success
//         assertTrue(added, "First add should return true");
//         // AND the set now contains the element (null is a valid element)
//         assertTrue(set.contains(elementToAdd), "Set should contain the added element");
//         assertEquals(1, set.size(), "Size must be 1 after first addition");
//         // AND the iterator yields the element exactly once
//         Iterator<Object> it = set.iterator();
//         assertTrue(it.hasNext(), "Iterator should have a next element");
//         assertEquals(elementToAdd, it.next(), "Iterator should return the added element");
//         assertFalse(it.hasNext(), "Iterator should be exhausted after one element");
//     }

    @Test
    void addSecondElementThrowsUnsupportedOperationException() {
        // GIVEN a SingletonSet that already holds a non‑null element
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add("firstElement"), "First addition must succeed");
        // WHEN attempting to add a second element
        // THEN an UnsupportedOperationException is thrown
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.add("secondElement"), "Adding a second element must throw UnsupportedOperationException");
        assertEquals("Cannot add item to singleton set", ex.getMessage());
    }

    @Test
    void addNullElementIsAllowedWhenSetIsEmpty() {
        // GIVEN an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();
        // WHEN adding a null element
        boolean added = set.add(null);
        // THEN the operation succeeds
        assertTrue(added);
        // AND the set reports it contains null
        assertTrue(set.contains(null));
        // AND size reflects the single element
        assertEquals(1, set.size());
        // AND iterator returns null as the sole element
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void addAfterConstructionWithNonNullElementIsUnsupported() {
        // GIVEN a SingletonSet constructed with a non‑null element (via a constructor not shown above)
        SingletonSet<String> set = new SingletonSet<>("prepopulated");
        // WHEN trying to add any element (including null)
        // THEN an UnsupportedOperationException is thrown
        assertThrows(UnsupportedOperationException.class, () -> set.add("any"));
        assertThrows(UnsupportedOperationException.class, () -> set.add(null));
    }

    @Test
    void addAfterConstructionWithNullTreatsSetAsEmpty() {
        // GIVEN a SingletonSet constructed with null (treated as empty)
        SingletonSet<String> set = new SingletonSet<>(null);
        assertTrue(set.isEmpty(), "Set should be empty when constructed with null");
        // WHEN adding an element
        assertTrue(set.add("nowFilled"));
        // THEN the set behaves as a normal singleton
        assertFalse(set.isEmpty());
        assertEquals(1, set.size());
        assertTrue(set.contains("nowFilled"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addSecondElementAfterNullThrowsUnsupportedOperationException() {
        // GIVEN a SingletonSet that already holds a null element
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add(null), "Adding null as the first element must succeed");
        // WHEN attempting to add any further element
        // THEN an UnsupportedOperationException is thrown
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.add("secondElement"), "Adding a second element after a null first addition must throw UnsupportedOperationException");
        assertEquals("Cannot add item to singleton set", ex.getMessage());
    }
}