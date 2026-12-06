package com.cedarsoftware.io.util;

import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SingletonList_lastIndexOf_Test {

    private SingletonList<String> singletonList;
    private SingletonList<Object> nullElementList;

    @BeforeEach
    void setupBeforeEach() {
        // List containing a non‑null element
        singletonList = new SingletonList<>("alpha");
        // List whose stored element is null (constructor handles null specially)
        nullElementList = new SingletonList<>(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        singletonList = null;
        nullElementList = null;
    }

    private static Stream<Arguments> provideIndexOfBehavior() {
        return Stream.of(
                Arguments.of("apple", "apple", 0),          // present element
                Arguments.of("apple", "banana", -1),        // absent element
                Arguments.of(null, null, 0),                // stored null, search null
                Arguments.of("apple", null, -1),            // stored non‑null, search null
                Arguments.of("apple", new Object(), -1),    // different type, not equal
                Arguments.of("apple", "apple", 0),          // repeat present case (ensures consistency)
                Arguments.of("apple", "orange", -1)         // repeat absent case
        );
    }

    private static Stream<Arguments> provideCustomEquals() {
        return Stream.of(
                Arguments.of(new CustomEqualsObject("id1"), new CustomEqualsObject("id1"), 0),
                Arguments.of(new CustomEqualsObject("id1"), new CustomEqualsObject("different"), -1)
        );
    }

    private static Stream<Arguments> providePrimitiveWrapperEquality() {
        return Stream.of(
                Arguments.of(Integer.valueOf(42), Integer.valueOf(42), 0),
                Arguments.of(Integer.valueOf(42), Long.valueOf(42L), -1)
        );
    }

    private static Stream<Arguments> provideNaNValues() {
        return Stream.of(
                Arguments.of(Double.NaN, Double.NaN),
                Arguments.of(Float.NaN, Float.NaN)
        );
    }

    private static Stream<Arguments> provideBooleanValues() {
        return Stream.of(
                Arguments.of(Boolean.TRUE, Boolean.TRUE, 0),
                Arguments.of(Boolean.TRUE, Boolean.FALSE, -1)
        );
    }

    // ---------- Simple tests ----------
    @Test
    void lastIndexOf_returnsZeroWhenObjectMatchesStoredElement() {
        // given
        String search = "alpha";
        // when
        int index = singletonList.lastIndexOf(search);
        // then
        assertEquals(0, index, "lastIndexOf should return 0 when the object equals the stored element");
    }

    @Test
    void lastIndexOf_returnsMinusOneWhenObjectDoesNotMatchStoredElement() {
        // given
        String search = "beta";
        // when
        int index = singletonList.lastIndexOf(search);
        // then
        assertEquals(-1, index, "lastIndexOf should return -1 when the object is not present");
    }

    @Test
    void lastIndexOf_returnsZeroWhenStoredElementIsNullAndSearchIsNull() {
        // given
        Object search = null;
        // when
        int index = nullElementList.lastIndexOf(search);
        // then
        assertEquals(0, index, "lastIndexOf should return 0 when both stored element and search are null");
    }

    @Test
    void lastIndexOf_returnsMinusOneWhenStoredElementIsNullAndSearchIsNonNull() {
        // given
        Object search = "nonNull";
        // when
        int index = nullElementList.lastIndexOf(search);
        // then
        assertEquals(-1, index, "lastIndexOf should return -1 when stored element is null but search is non‑null");
    }

    // ---------- Group: behavior mirroring indexOf ----------
    @ParameterizedTest(name = "{index} => o={0}, expected={1}")
    @MethodSource("provideIndexOfBehavior")
    void lastIndexOf_mirrorsIndexOf(Object storedElement, Object search, int expected) {
        SingletonList<Object> list = new SingletonList<>(storedElement);
        int result = list.lastIndexOf(search);
        assertEquals(expected, result);
    }

    // ---------- Group: custom equals behavior ----------
    @ParameterizedTest(name = "{index} => stored={0}, search={1}, expected={2}")
    @MethodSource("provideCustomEquals")
    void lastIndexOf_usesCustomEquals(Object stored, Object search, int expected) {
        SingletonList<Object> list = new SingletonList<>(stored);
        int result = list.lastIndexOf(search);
        assertEquals(expected, result);
    }

    // ---------- Group: primitive wrapper equality ----------
    @ParameterizedTest(name = "{index} => stored={0}, search={1}, expected={2}")
    @MethodSource("providePrimitiveWrapperEquality")
    void lastIndexOf_primitiveWrapperEquality(Object stored, Object search, int expected) {
        SingletonList<Object> list = new SingletonList<>(stored);
        int result = list.lastIndexOf(search);
        assertEquals(expected, result);
    }

    // ---------- Group: array reference equality ----------
    @Test
    void lastIndexOf_arrayReferenceEquality_sameReference() {
        int[] intArray = new int[]{1, 2, 3};
        SingletonList<int[]> list = new SingletonList<>(intArray);
        int result = list.lastIndexOf(intArray);
        assertEquals(0, result, "Same array reference should be found");
    }

    @Test
    void lastIndexOf_arrayReferenceEquality_differentReferenceSameContent() {
        SingletonList<int[]> list = new SingletonList<>(new int[]{1, 2, 3});
        int[] other = new int[]{1, 2, 3};
        int result = list.lastIndexOf(other);
        assertEquals(-1, result, "Different array reference with same contents should not be equal");
    }

    // ---------- Group: NaN handling ----------
    @ParameterizedTest(name = "{index} => stored={0}, search={1}")
    @MethodSource("provideNaNValues")
    void lastIndexOf_NaNHandling(Object stored, Object search) {
        SingletonList<Object> list = new SingletonList<>(stored);
        int result = list.lastIndexOf(search);
        assertEquals(-1, result, "NaN should never be considered equal to another NaN");
    }

    // ---------- Group: exception propagation ----------
    @Test
    void lastIndexOf_propagatesRuntimeExceptionFromEquals() {
        ExplodingEqualsObject exploding = new ExplodingEqualsObject();
        SingletonList<Object> list = new SingletonList<>(exploding);
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> list.lastIndexOf(new ExplodingEqualsObject()));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void lastIndexOf_propagatesClassCastExceptionFromEquals() {
        BadEqualsObject bad = new BadEqualsObject();
        SingletonList<Object> list = new SingletonList<>(bad);
        assertThrows(ClassCastException.class, () -> list.lastIndexOf("someString"));
    }

    @Test
    void lastIndexOf_propagatesAssertionErrorFromEquals() {
        AssertionErrorObject obj = new AssertionErrorObject();
        SingletonList<Object> list = new SingletonList<>(obj);
        assertThrows(AssertionError.class, () -> list.lastIndexOf(new Object()));
    }

    @Test
    void lastIndexOf_propagatesIllegalStateExceptionFromEquals() {
        IllegalStateEqualsObject obj = new IllegalStateEqualsObject();
        SingletonList<Object> list = new SingletonList<>(obj);
        assertThrows(IllegalStateException.class, () -> list.lastIndexOf(new Object()));
    }

    @Test
    void lastIndexOf_propagatesStackOverflowErrorFromRecursiveEquals() {
        RecursiveEqualsObject obj = new RecursiveEqualsObject();
        SingletonList<Object> list = new SingletonList<>(obj);
        assertThrows(StackOverflowError.class, () -> list.lastIndexOf(new Object()));
    }

    // ---------- Group: different CharSequence types ----------
    @Test
    void lastIndexOf_stringVsStringBuilder_notEqual() {
        SingletonList<String> list = new SingletonList<>("test");
        int result = list.lastIndexOf(new StringBuilder("test"));
        assertEquals(-1, result, "String and StringBuilder are not equal");
    }

    // ---------- Group: boolean values ----------
    @ParameterizedTest(name = "{index} => stored={0}, search={1}, expected={2}")
    @MethodSource("provideBooleanValues")
    void lastIndexOf_booleanValues(Boolean stored, Boolean search, int expected) {
        SingletonList<Boolean> list = new SingletonList<>(stored);
        int result = list.lastIndexOf(search);
        assertEquals(expected, result);
    }

    // ---------- Helper classes used in tests ----------
    private static final class CustomEqualsObject {
        private final String id;
        CustomEqualsObject(String id) { this.id = id; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CustomEqualsObject)) return false;
            return id.equals(((CustomEqualsObject) o).id);
        }
        @Override public int hashCode() { return id.hashCode(); }
    }

    private static final class ExplodingEqualsObject {
        @Override public boolean equals(Object o) { throw new RuntimeException("boom"); }
    }

    private static final class BadEqualsObject {
        @Override public boolean equals(Object o) {
            Integer i = (Integer) o; // intentional unsafe cast
            return i == 42;
        }
    }

    private static final class AssertionErrorObject {
        @Override public boolean equals(Object o) { throw new AssertionError("assertion failure"); }
    }

    private static final class IllegalStateEqualsObject {
        @Override public boolean equals(Object o) { throw new IllegalStateException("illegal state"); }
    }

    private static final class RecursiveEqualsObject {
        @Override public boolean equals(Object o) { return this.equals(o); }
    }
}