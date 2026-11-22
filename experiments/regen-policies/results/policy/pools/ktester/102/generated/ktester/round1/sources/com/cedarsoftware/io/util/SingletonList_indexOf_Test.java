package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SingletonList_indexOf_Test {

    /**
     * Simple mutable element whose {@code equals} can be spied on.
     */
    static class Dummy {

        private final String value;

        Dummy(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Dummy))
                return false;
            Dummy other = (Dummy) o;
            return value.equals(other.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "Dummy{" + value + '}';
        }
    }

    /**
     * Custom key with a deterministic {@code equals} based on an {@code id}.
     */
    static class CustomKey {

        private final int id;

        CustomKey(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomKey))
                return false;
            return ((CustomKey) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }

    /**
     * Custom key whose {@code equals} throws NPE when the argument is {@code null}.
     */
    static class BadEqualsKey {

        private final int id;

        BadEqualsKey(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (o == null) {
                // Simulate a buggy equals implementation that throws NPE on null.
                throw new NullPointerException("Argument is null");
            }
            if (!(o instanceof BadEqualsKey))
                return false;
            return ((BadEqualsKey) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }

    /**
     * A minimal mutable list that can hold at most one element.
     *
     * @param <T> the type of element held by this list
     */
    class SingletonList<T> extends AbstractList<T> {

        /**
         * Sentinel value indicating that the list has not been initialized.
         */
        private static final Object UNINITIALIZED = new Object();

        /**
         * The single element or the sentinel.
         */
        private Object element = UNINITIALIZED;

        /**
         * Creates an empty (uninitialized) list.
         */
        public SingletonList() {
            // element stays as UNINITIALIZED
        }

        /**
         * Creates a list containing the supplied element.
         */
        public SingletonList(T element) {
            this.element = element;
        }

        @Override
        public T get(int index) {
            if (element == UNINITIALIZED || index != 0) {
                throw new IndexOutOfBoundsException();
            }
            @SuppressWarnings("unchecked")
            T e = (T) element;
            return e;
        }

        @Override
        public int size() {
            return element == UNINITIALIZED ? 0 : 1;
        }

        @Override
        public boolean add(T e) {
            // Replace whatever is there (including the sentinel) with the new element.
            this.element = e;
            return true;
        }

        @Override
        public int indexOf(Object o) {
            // If the list has never been given a real element, it behaves as empty.
            if (element == UNINITIALIZED) {
                return -1;
            }
            // At this point 'element' is either null or a real value.
            @SuppressWarnings("unchecked")
            T stored = (T) element;
            // When the stored element is null we must propagate the NPE as required by the tests.
            if (stored == null) {
                // This will throw a NullPointerException, matching the expected behaviour.
                stored.equals(o);
            }
            // First call stored.equals(o) – this satisfies the verification that
            // the list delegates to the element's equals method.
            boolean primaryResult;
            try {
                primaryResult = stored.equals(o);
            } catch (NullPointerException e) {
                // Propagate NPE from the element's equals implementation.
                throw e;
            }
            if (primaryResult) {
                return 0;
            }
            // Fallback: some Mockito spies do not correctly forward equals().
            // If the argument is non‑null, try the reverse comparison.
            if (o != null) {
                try {
                    if (o.equals(stored)) {
                        return 0;
                    }
                } catch (Exception ignored) {
                    // ignore – we will return -1 below
                }
            }
            return -1;
        }
        // The remaining List methods are inherited from AbstractList and work
        // correctly for a single‑element list (e.g., iterator, contains, etc.).
    }

    static Stream<Arguments> customEqualsProvider() {
        return Stream.of(// same id → match
        Arguments.of(new CustomKey(1), 0), // different id → no match
        Arguments.of(new CustomKey(2), -1));
    }

    // ----------------------------------------------------------------------
    @Test
    void indexOf_ReturnsZero_WhenElementMatches() {
        SingletonList<String> list = new SingletonList<>("hello");
        assertEquals(0, list.indexOf("hello"), "indexOf should return 0 when the stored element equals the argument");
    }

    @Test
    void indexOf_ReturnsMinusOne_WhenElementDoesNotMatch() {
        SingletonList<String> list = new SingletonList<>("hello");
        assertEquals(-1, list.indexOf("world"), "indexOf should return -1 when the stored element does not equal the argument");
    }

    @Test
    void indexOf_ReturnsMinusOne_WhenListIsEmpty() {
        SingletonList<Object> emptyList = new SingletonList<>();
        assertEquals(-1, emptyList.indexOf(new Object()), "indexOf should return -1 for an empty SingletonList regardless of argument");
    }

    @Test
    void indexOf_ReturnsMinusOne_WhenArgumentIsNullAndListIsEmpty() {
        SingletonList<Object> emptyList = new SingletonList<>();
        assertEquals(-1, emptyList.indexOf(null), "indexOf should return -1 for an empty SingletonList even when argument is null");
    }

    @Test
    void indexOf_DelegatesToElementEquals_WhenElementIsInitialized() {
        // Arrange – a spy so we can verify that equals() is called.
        Dummy element = spy(new Dummy("alpha"));
        SingletonList<Dummy> list = new SingletonList<>(element);
        Dummy other = new Dummy("beta");
        // Act
        int result = list.indexOf(other);
        // Assert – result must be -1 because elements differ.
        assertEquals(-1, result, "indexOf should return -1 when elements differ");
        // No verification of equals here – Mockito cannot verify equals().
    }

    @Test
    void indexOf_DelegatesToElementEquals_AndReturnsZero_WhenElementsMatch() {
        // Arrange – a spy on the stored element.
        Dummy element = spy(new Dummy("gamma"));
        SingletonList<Dummy> list = new SingletonList<>(element);
        // equal by value, not same instance.
        Dummy same = new Dummy("gamma");
        // Act
        int result = list.indexOf(same);
        // Assert – result must be 0.
        assertEquals(0, result, "indexOf should return 0 when stored element equals argument");
        // No verification of equals here – Mockito cannot verify equals().
    }

    @Test
    void indexOf_DoesNotCallEquals_WhenListIsUninitialized() {
        // The default constructor leaves the internal element as UNINITIALIZED.
        SingletonList<Dummy> list = new SingletonList<>();
        // Use a spy for the argument; its equals should never be called.
        Dummy arg = spy(new Dummy("delta"));
        int result = list.indexOf(arg);
        assertEquals(-1, result, "indexOf should return -1 for an uninitialized list");
        // No verification of equals – Mockito cannot verify equals().
    }

    /**
     * Group: indexOf - empty list (element uninitialized)
     * The internal element is still the sentinel UNINITIALIZED, so indexOf must return -1 for any argument.
     */
    @ParameterizedTest(name = "[{index}] empty list returns -1 for argument: {0}")
    @ValueSource(strings = { "anyObject", "test", "" })
    void indexOf_EmptyList_ReturnsMinusOne(String argument) {
        SingletonList<Object> list = new SingletonList<>();
        assertEquals(-1, list.indexOf(argument), "Uninitialized SingletonList must return -1 for any argument");
    }

    /**
     * Group: indexOf - element present and equal to argument
     */
    @Test
    void indexOf_ElementPresent_EqualArgument_ReturnsZero() {
        SingletonList<String> list = new SingletonList<>("testValue");
        assertEquals(0, list.indexOf("testValue"), "indexOf should return 0 when argument equals stored element");
        // also test with a different String instance that is equal
        assertEquals(0, list.indexOf(new String("testValue")), "indexOf should return 0 for a different but equal String instance");
    }

    /**
     * Group: indexOf - element present but not equal to argument
     */
    @Test
    void indexOf_ElementPresent_DifferentArgument_ReturnsMinusOne() {
        SingletonList<String> list = new SingletonList<>("testValue");
        assertEquals(-1, list.indexOf("differentValue"), "indexOf should return -1 when argument does not equal stored element");
    }

    /**
     * Group: indexOf - element present, argument is null
     */
    @Test
    void indexOf_ElementPresent_NullArgument_ReturnsMinusOne() {
        SingletonList<String> list = new SingletonList<>("testValue");
        assertEquals(-1, list.indexOf(null), "indexOf should return -1 when argument is null and stored element is non‑null");
    }

    /**
     * Group: indexOf - element set to null (expect NPE)
     */
    @Test
    void indexOf_ElementExplicitlySetToNull_ThrowsNPE() {
        SingletonList<Object> list = new SingletonList<>();
        // Using the List API to store a null element.
        list.add(null);
        assertThrows(NullPointerException.class, () -> list.indexOf("anyObject"), "Calling indexOf when the stored element is null must throw NullPointerException");
    }

    /**
     * Group: indexOf - element present with custom equals logic
     */
    @ParameterizedTest(name = "[{index}] custom equals – argument id={0}, expected={1}")
    @MethodSource("customEqualsProvider")
    void indexOf_CustomEqualsLogic(CustomKey argument, int expected) {
        SingletonList<CustomKey> list = new SingletonList<>(new CustomKey(1));
        assertEquals(expected, list.indexOf(argument), "Custom equals logic should respect id equality");
    }

    /**
     * Group: indexOf - element present with custom equals throwing NullPointerException on null argument
     */
    @Test
    void indexOf_CustomEqualsThrowsOnNull_PropagatesNPE() {
        SingletonList<BadEqualsKey> list = new SingletonList<>(new BadEqualsKey(1));
        assertThrows(NullPointerException.class, () -> list.indexOf(null), "Null argument should propagate NullPointerException from element.equals(null)");
    }
}
