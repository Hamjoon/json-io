package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class SingletonList_lastIndexOf_Test {

    private SingletonList<String> initializedList;

    private SingletonList<String> emptyList;

    private SingletonList<String> nullList;

    /**
     * Simple key class with overridden {@code equals} and {@code hashCode}
     * to verify that {@code SingletonList.lastIndexOf} relies on {@code equals}
     * rather than reference identity.
     */
    private static final class CustomKey {

        private final int value;

        CustomKey(int value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (!(obj instanceof CustomKey))
                return false;
            return this.value == ((CustomKey) obj).value;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(value);
        }

        @Override
        public String toString() {
            return "CustomKey{" + "value=" + value + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A list that already contains an element.
        initializedList = new SingletonList<>("alpha");
        // An empty (un‑initialized) list.
        emptyList = new SingletonList<>();
        // A list whose stored element is explicitly set to null.
        nullList = new SingletonList<>();
        nullList.set(0, null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help the garbage collector.
        initializedList = null;
        emptyList = null;
        nullList = null;
    }

    /**
     * Supplies arguments for {@link #lastIndexOfParameterized(String, java.util.function.Supplier, Object, int)}.
     *
     * Each {@code Arguments} entry corresponds to one JSON test case.
     */
    private static Stream<Arguments> lastIndexOfProvider() {
        return Stream.of(// 1. Same instance search – should return 0
        Arguments.of("SingletonList contains the string \"element\"; searching for the same string instance should return index 0.", (java.util.function.Supplier<SingletonList<?>>) () -> new SingletonList<>("element"), "element", 0), // 2. Equal but different instance – should still return 0
        Arguments.of("SingletonList contains a string \"element\"; searching for an equal but different String instance should still return index 0 (uses equals).", (java.util.function.Supplier<SingletonList<?>>) () -> new SingletonList<>("element"), new String("element"), 0), // 3. Searching for null when list holds non‑null – should return -1
        Arguments.of("SingletonList holds a non‑null element; searching for null should return -1.", (java.util.function.Supplier<SingletonList<?>>) () -> new SingletonList<>("notNull"), null, -1), // 4. Searching for a different string – should return -1
        Arguments.of("SingletonList holds \"element\"; searching for a different string should return -1.", (java.util.function.Supplier<SingletonList<?>>) () -> new SingletonList<>("element"), "different", -1), // 5. List created with a null element – searching for null should return 0
        Arguments.of("SingletonList was created with a null element; searching for null should return index 0.", (java.util.function.Supplier<SingletonList<?>>) () -> {
            SingletonList<Object> l = new SingletonList<>();
            l.set(0, null);
            return l;
        }, null, 0), // 6. CustomKey equality – same logical value
        Arguments.of("SingletonList contains a CustomKey instance with value 5; searching with another CustomKey(5) (equals overridden) should return index 0.", (java.util.function.Supplier<SingletonList<?>>) () -> new SingletonList<>(new CustomKey(5)), new CustomKey(5), 0), // 7. CustomKey inequality – different logical value
        Arguments.of("SingletonList contains CustomKey(5); searching for CustomKey(10) should return -1.", (java.util.function.Supplier<SingletonList<?>>) () -> new SingletonList<>(new CustomKey(5)), new CustomKey(10), -1), // 8. Empty list – any search returns -1
        Arguments.of("SingletonList is empty (size 0); any search should return -1.", (java.util.function.Supplier<SingletonList<?>>) SingletonList::new, "any", -1));
    }

    @Test
    void lastIndexOfReturnsSameAsIndexOfWhenElementMatches() {
        // given
        String element = "alpha";
        // when
        int result = initializedList.lastIndexOf(element);
        // then
        assertEquals(initializedList.indexOf(element), result);
        assertEquals(0, result);
    }

    @Test
    void lastIndexOfReturnsSameAsIndexOfWhenElementNotPresent() {
        // given
        String missing = "beta";
        // when
        int result = initializedList.lastIndexOf(missing);
        // then
        assertEquals(-1, result);
        assertEquals(initializedList.indexOf(missing), result);
    }

    @Test
    void lastIndexOfBehavesIdenticallyOnEmptyList() {
        // given
        String any = "anything";
        // when
        int result = emptyList.lastIndexOf(any);
        // then
        assertEquals(-1, result);
        assertEquals(emptyList.indexOf(any), result);
    }

    @Test
    void lastIndexOfPropagatesIndexOfExceptionForNullElement() {
        // The underlying indexOf(null) throws NullPointerException for a list
        // whose internal element is the sentinel UNINITIALIZED.
        assertThrows(NullPointerException.class, () -> nullList.lastIndexOf(null));
    }

    @Test
    void lastIndexOfReturnsZeroWhenListWasConstructedWithNonNullElement() {
        // A list constructed with a non‑null element should return index 0
        // for that element, and lastIndexOf must delegate to indexOf.
        SingletonList<String> list = new SingletonList<>("x");
        assertEquals(0, list.lastIndexOf("x"));
        assertEquals(list.indexOf("x"), list.lastIndexOf("x"));
    }

    /**
     * Parameterized test that exercises {@code lastIndexOf} for a variety of
     * inputs, matching the JSON test matrix.
     *
     * @param description textual description of the scenario (used only for readability)
     * @param listFactory a lambda that creates the appropriate {@link SingletonList}
     * @param searchObj   the object passed to {@code lastIndexOf}
     * @param expected    the expected return value
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("lastIndexOfProvider")
    void lastIndexOfParameterized(String description, java.util.function.Supplier<SingletonList<?>> listFactory, Object searchObj, int expected) {
        // Arrange
        SingletonList<?> list = listFactory.get();
        // Act
        int actual = list.lastIndexOf(searchObj);
        // Assert
        assertEquals(expected, actual, () -> String.format("Failed scenario: %s – expected %d but got %d", description, expected, actual));
    }
}
