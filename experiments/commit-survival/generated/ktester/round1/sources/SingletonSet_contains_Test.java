package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonSet_contains_Test {

    private SingletonSet<String> emptySet;

    private SingletonSet<String> nullElementSet;

    private SingletonSet<String> populatedSet;

    /**
     * An object whose {@code equals} always throws {@link IllegalArgumentException}.
     */
    private static final class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new IllegalArgumentException("bad");
        }
    }

    /**
     * An object whose {@code equals} attempts an unsafe cast, causing a
     * {@link ClassCastException} when the argument is not an {@link Integer}.
     */
    private static final class CastEquals {

        @Override
        public boolean equals(Object o) {
            // Intentional unsafe cast to provoke ClassCastException
            Integer i = (Integer) o;
            return i == 1;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default constructor – element stays UNINITIALIZED
        emptySet = new SingletonSet<>();
        // Constructor with null – should also result in UNINITIALIZED element
        nullElementSet = new SingletonSet<>(null);
        // Constructor with a concrete element
        populatedSet = new SingletonSet<>("hello");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no cross‑test contamination
        emptySet = null;
        nullElementSet = null;
        populatedSet = null;
    }

    private static Stream<Arguments> emptySetArguments() {
        return Stream.of(Arguments.of("anyValue"), Arguments.of(null));
    }

    private static Stream<Arguments> populatedSetArguments() {
        return Stream.of(// same literal string
        Arguments.of("test", "test", true), // different String instance but equal
        Arguments.of("test", new String("test"), true), // Integer equality
        Arguments.of(5, Integer.valueOf(5), true), // Type mismatch: Integer stored, Long queried
        Arguments.of(5, 5L, false), // Non‑null stored, null queried
        Arguments.of("nonNull", null, false));
    }

    @Test
    void contains_returnsFalseWhenSetIsEmpty() {
        assertFalse(emptySet.contains("any"), "Empty set should not contain any element");
        assertFalse(emptySet.contains(null), "Empty set should not contain null");
        assertFalse(emptySet.contains(new Object()), "Empty set should not contain arbitrary objects");
    }

    @Test
    void contains_returnsFalseWhenConstructorArgumentIsNull() {
        // The internal element is UNINITIALIZED, so contains must be false for any argument
        assertFalse(nullElementSet.contains("hello"));
        assertFalse(nullElementSet.contains(null));
    }

    @Test
    void contains_returnsTrueWhenObjectEqualsStoredElement() {
        assertTrue(populatedSet.contains("hello"), "Set should contain the element it was constructed with");
    }

    @Test
    void contains_returnsFalseWhenObjectDoesNotEqualStoredElement() {
        assertFalse(populatedSet.contains("world"), "Different string should not be reported as contained");
        assertFalse(populatedSet.contains(null), "Null should not be reported as contained when element is non‑null");
        assertFalse(populatedSet.contains(new Object()), "Unrelated object should not be reported as contained");
    }

    @Test
    void contains_isReflexiveForStoredElement() {
        // Verify that the same instance is considered contained
        String element = "reflexive";
        SingletonSet<String> set = new SingletonSet<>(element);
        assertTrue(set.contains(element), "Set should contain the exact same instance used in construction");
    }

    // ---------- 1. Empty set scenarios ----------
    @ParameterizedTest(name = "[{index}] contains({0}) on empty set → false")
    @MethodSource("emptySetArguments")
    void contains_emptySetScenarios(Object query) {
        assertFalse(emptySet.contains(query));
    }

    // ---------- 2. Populated set scenarios ----------
    @ParameterizedTest(name = "[{index}] contains({1}) on set with element {0} → {2}")
    @MethodSource("populatedSetArguments")
    <T> void contains_populatedSetScenarios(T storedElement, Object query, boolean expected) {
        @SuppressWarnings("unchecked")
        SingletonSet<T> set = new SingletonSet<>();
        // use add() to store the element (may be null)
        set.add(storedElement);
        if (expected) {
            assertTrue(set.contains(query));
        } else {
            assertFalse(set.contains(query));
        }
    }

    // ---------- 3. Null element scenario ----------
    @Test
    void contains_nullStoredElement_throwsNPE_onNullArgument() {
        SingletonSet<String> set = new SingletonSet<>();
        // internal element becomes null
        set.add(null);
        assertThrows(NullPointerException.class, () -> set.contains(null), "contains(null) should throw NPE when stored element is null");
    }

    @Test
    void contains_nullStoredElement_throwsNPE_onNonNullArgument() {
        SingletonSet<String> set = new SingletonSet<>();
        set.add(null);
        assertThrows(NullPointerException.class, () -> set.contains("any"), "contains(non‑null) should throw NPE when stored element is null");
    }

    // ---------- 4. After clear ----------
    @Test
    void contains_afterClear_returnsFalse() {
        SingletonSet<String> set = new SingletonSet<>();
        set.add("value");
        // should reset to UNINITIALIZED
        set.clear();
        assertFalse(set.contains("value"));
    }

    // ---------- 5. equals() throws IllegalArgumentException ----------
    @Test
    void contains_equalsThrowsIllegalArgumentException_propagates() {
        SingletonSet<Object> set = new SingletonSet<>();
        set.add(new BadEquals());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> set.contains("any"), "contains should propagate IllegalArgumentException thrown by equals()");
        assertEquals("bad", ex.getMessage());
    }

    // ---------- 6. equals() throws ClassCastException ----------
    @Test
    void contains_equalsThrowsClassCastException_propagates() {
        SingletonSet<Object> set = new SingletonSet<>();
        set.add(new CastEquals());
        assertThrows(ClassCastException.class, () -> set.contains("string"), "contains should propagate ClassCastException thrown by equals()");
    }
}