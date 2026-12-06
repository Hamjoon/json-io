package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class SingletonSet_isEmpty_Test {

    /**
     * A set created with the no‑arg constructor – should be empty.
     */
    private SingletonSet<String> emptySet;

    /**
     * A set created with a {@code null} element – should be empty.
     */
    private SingletonSet<String> nullElementSet;

    /**
     * A set created with a non‑null element – should not be empty.
     */
    private SingletonSet<String> nonEmptySet;

    /**
     * Fresh instance for each test – starts empty (UNINITIALIZED).
     */
    private SingletonSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        emptySet = new SingletonSet<>();
        nullElementSet = new SingletonSet<>(null);
        nonEmptySet = new SingletonSet<>("value");
        set = new SingletonSet<>();
    }

    @Test
    void isEmpty_returnsTrueForDefaultConstructor() {
        assertTrue(emptySet.isEmpty(), "A SingletonSet created with the default constructor must be empty.");
        assertEquals(0, emptySet.size(), "Size of an empty SingletonSet should be 0.");
    }

    @Test
    void isEmpty_returnsTrueWhenConstructedWithNull() {
        assertTrue(nullElementSet.isEmpty(), "A SingletonSet constructed with a null element must be reported as empty.");
        assertEquals(0, nullElementSet.size(), "Size of a SingletonSet constructed with null must be 0.");
    }

    @Test
    void isEmpty_returnsFalseWhenConstructedWithNonNull() {
        assertFalse(nonEmptySet.isEmpty(), "A SingletonSet constructed with a non‑null element must not be empty.");
        assertEquals(1, nonEmptySet.size(), "Size of a SingletonSet with a value must be 1.");
    }

    @Test
    void isEmpty_becomesFalseAfterAddingElementToEmptySet() {
        assertTrue(emptySet.isEmpty(), "Pre‑condition: set should start empty.");
        assertTrue(emptySet.add("first"));
        assertFalse(emptySet.isEmpty(), "After adding an element, isEmpty() must return false.");
        assertEquals(1, emptySet.size(), "Size must be 1 after a successful add.");
    }

    @Test
    void isEmpty_remainsTrueWhenAddFailsDueToUnsupportedOperation() {
        // The set is already empty; trying to add a second element throws UnsupportedOperationException.
        assertTrue(emptySet.isEmpty(), "Pre‑condition: set should start empty.");
        // first add succeeds
        emptySet.add("only");
        assertFalse(emptySet.isEmpty(), "After first add, set must not be empty.");
        // Second add should fail; the state must stay non‑empty.
        assertThrows(UnsupportedOperationException.class, () -> emptySet.add("second"));
        assertFalse(emptySet.isEmpty(), "After a failed second add, the set should still be non‑empty.");
    }

    @Test
    void isEmpty_returnsTrueForNewInstance() {
        assertTrue(set.isEmpty(), "A newly created SingletonSet must be empty.");
        assertEquals(0, set.size(), "Size of a newly created set should be 0.");
    }

    @Test
    void isEmpty_returnsFalseAfterAddingNonNull() {
        assertTrue(set.isEmpty(), "Pre‑condition: set is empty.");
        assertTrue(set.add("value"), "First add should succeed.");
        assertFalse(set.isEmpty(), "After adding a non‑null element, isEmpty() must be false.");
        assertEquals(1, set.size(), "Size must be 1 after a successful add.");
    }

    @Test
    void isEmpty_returnsFalseAfterAddingNull() {
        assertTrue(set.isEmpty(), "Pre‑condition: set is empty.");
        assertTrue(set.add(null), "Adding null should succeed.");
        assertFalse(set.isEmpty(), "Null is stored as a legitimate value; isEmpty() must be false.");
        assertEquals(1, set.size(), "Size must be 1 after adding null.");
    }

    @Test
    void isEmpty_returnsTrueAfterClearWhenNonEmpty() {
        set.add("value");
        assertFalse(set.isEmpty(), "Pre‑condition: set is not empty before clear.");
        set.clear();
        assertTrue(set.isEmpty(), "After clear(), the set must be empty again.");
        assertEquals(0, set.size(), "Size after clear() must be 0.");
    }

    @Test
    void isEmpty_staysTrueWhenClearCalledOnAlreadyEmptySet() {
        assertTrue(set.isEmpty(), "Pre‑condition: set is already empty.");
        // should be a no‑op
        set.clear();
        assertTrue(set.isEmpty(), "clear() on an empty set must leave it empty.");
        assertEquals(0, set.size(), "Size must remain 0.");
    }

    @Test
    void isEmpty_returnsTrueAfterRemovingExistingElement() {
        set.add("value");
        assertFalse(set.isEmpty(), "Pre‑condition: set contains an element.");
        assertTrue(set.remove("value"), "remove(existing) should return true.");
        assertTrue(set.isEmpty(), "After removing the stored element, the set must be empty.");
        assertEquals(0, set.size(), "Size must be 0 after removal.");
    }

    @Test
    void isEmpty_remainsFalseWhenRemovingNonExistingElement() {
        set.add("value");
        assertFalse(set.isEmpty(), "Pre‑condition: set contains an element.");
        assertFalse(set.remove("other"), "remove(non‑existing) should return false.");
        assertFalse(set.isEmpty(), "Set should stay non‑empty after a failed remove.");
        assertEquals(1, set.size(), "Size must remain 1.");
    }

    @Test
    void isEmpty_returnsFalseAfterAddAllWithNonEmptyCollection() {
        List<String> list = Collections.singletonList("elem");
        assertTrue(set.addAll(list), "addAll(non‑empty) should succeed.");
        assertFalse(set.isEmpty(), "After addAll with a value, isEmpty() must be false.");
        assertEquals(1, set.size(), "Size must be 1 after addAll.");
    }

    @Test
    void isEmpty_returnsTrueAfterAddAllWithEmptyCollection() {
        List<String> empty = Collections.emptyList();
        assertFalse(set.addAll(empty), "addAll(empty) should return false.");
        assertTrue(set.isEmpty(), "Adding an empty collection must leave the set empty.");
        assertEquals(0, set.size(), "Size must remain 0.");
    }

    @Test
    void isEmpty_remainsFalseAfterMultipleAddsOfSameElement() {
        assertTrue(set.add("dup"), "First add should succeed.");
        assertFalse(set.add("dup"), "Second add of the same element should return false.");
        assertFalse(set.isEmpty(), "Set must stay non‑empty after duplicate add.");
        assertEquals(1, set.size(), "Size must still be 1.");
    }

    @Test
    void isEmpty_afterClearThenAddNull_isFalse() {
        set.add("value");
        set.clear();
        assertTrue(set.isEmpty(), "After clear, set must be empty.");
        assertTrue(set.add(null), "Adding null after clear should succeed.");
        assertFalse(set.isEmpty(), "Null is a stored value; isEmpty() must be false.");
        assertEquals(1, set.size(), "Size must be 1 after adding null.");
    }
}
