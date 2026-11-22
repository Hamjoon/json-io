package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonList_contains_Test {

    private SingletonList<String> listWithElement;

    private SingletonList<String> emptyList;

    /**
     * Simple POJO used in the original tests.
     */
    private static class Person {

        private final String name;

        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person other = (Person) o;
            return age == other.age && name.equals(other.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode() * 31 + age;
        }
    }

    /**
     * Element whose equals throws IllegalArgumentException when argument equals "trigger".
     */
    private static class ThrowingEquals {

        @Override
        public boolean equals(Object o) {
            if ("trigger".equals(o)) {
                throw new IllegalArgumentException("Triggered exception");
            }
            return false;
        }
    }

    /**
     * Element whose equals always throws a RuntimeException.
     */
    private static class AlwaysThrowingEquals {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Always fails");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // List containing a single non‑null element
        listWithElement = new SingletonList<>("apple");
        // List created with the no‑arg constructor – its internal element is UNINITIALIZED
        emptyList = new SingletonList<>();
    }

    /**
     * Helper that forces the private {@code element} field to a given value.
     *
     * @param list  the {@link SingletonList} instance to mutate
     * @param value the value to set (may be {@code null})
     */
    private static void setInternalElement(SingletonList<?> list, Object value) {
        try {
            Field field = SingletonList.class.getDeclaredField("element");
            field.setAccessible(true);
            field.set(list, value);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to set internal element via reflection", e);
        }
    }

    @Test
    void containsReturnsTrueWhenObjectEqualsStoredElement() {
        // given
        String query = "apple";
        // when
        boolean result = listWithElement.contains(query);
        // then
        assertTrue(result, "contains should return true when the queried object equals the stored element");
    }

    @Test
    void containsReturnsFalseWhenObjectDoesNotEqualStoredElement() {
        // given
        String query = "orange";
        // when
        boolean result = listWithElement.contains(query);
        // then
        assertFalse(result, "contains should return false when the queried object does not equal the stored element");
    }

    @Test
    void containsReturnsFalseWhenListIsEmpty() {
        // given
        String query = "anything";
        // when
        boolean result = emptyList.contains(query);
        // then
        assertFalse(result, "contains should return false when the list is empty (UNINITIALIZED)");
    }

    @Test
    void containsReturnsFalseWhenArgumentIsNull() {
        // given
        // The list was constructed with a non‑null element ("apple")
        // Querying with null should safely return false
        Object query = null;
        // when
        boolean result = listWithElement.contains(query);
        // then
        assertFalse(result, "contains should return false when the argument is null");
    }

    @Test
    void containsWorksWithCustomObjectHavingProperEquals() {
        // given
        Person alice = new Person("Alice", 30);
        SingletonList<Person> personList = new SingletonList<>(alice);
        // equal according to Person.equals
        Person sameAlice = new Person("Alice", 30);
        // when
        boolean result = personList.contains(sameAlice);
        // then
        assertTrue(result, "contains should use the element's equals method for comparison");
    }

    /**
     * Group: {@code SingletonList.contains(Object) - null element handling}
     *
     * <p>After the internal element is explicitly set to {@code null},
     * any call to {@code contains(...)} should trigger a
     * {@link NullPointerException} because the implementation does
     * {@code element.equals(o)} without a null‑check on {@code element}.</p>
     */
    @Test
    void containsThrowsNPEWhenInternalElementIsNull_andArgumentIsNull() {
        // given: a list whose internal element is null
        SingletonList<String> list = new SingletonList<>();
        setInternalElement(list, null);
        // when / then
        assertThrows(NullPointerException.class, () -> list.contains(null), "contains(null) must throw NPE when the stored element is null");
    }

    @Test
    void containsThrowsNPEWhenInternalElementIsNull_andArgumentIsNonNull() {
        // given: a list whose internal element is null
        SingletonList<String> list = new SingletonList<>();
        setInternalElement(list, null);
        // when / then
        assertThrows(NullPointerException.class, () -> list.contains("anyValue"), "contains(any) must throw NPE when the stored element is null");
    }

    /**
     * Group: {@code SingletonList.contains(Object) - equals method exception propagation}
     *
     * <p>Custom element whose {@code equals} throws a specific exception
     * based on the argument value. The test verifies that {@code contains}
     * does not swallow the exception but propagates it unchanged.</p>
     */
    @Test
    void containsPropagatesIllegalArgumentExceptionFromElementEquals() {
        // given: a list containing an element that throws IllegalArgumentException for "trigger"
        SingletonList<ThrowingEquals> list = new SingletonList<>(new ThrowingEquals());
        // when / then
        assertThrows(IllegalArgumentException.class, () -> list.contains("trigger"), "contains should propagate IllegalArgumentException thrown by element.equals");
    }

    @Test
    void containsPropagatesRuntimeExceptionFromElementEquals() {
        // given: a list containing an element that always throws RuntimeException
        SingletonList<AlwaysThrowingEquals> list = new SingletonList<>(new AlwaysThrowingEquals());
        // when / then
        assertThrows(RuntimeException.class, () -> list.contains("any"), "contains should propagate RuntimeException thrown by element.equals");
    }
}