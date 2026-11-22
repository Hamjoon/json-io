package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonList_hashCode_Test {

    /**
     * Helper class whose {@code hashCode()} deliberately throws {@link IllegalStateException}.
     */
    private static final class IllegalStateHash {

        @Override
        public int hashCode() {
            throw new IllegalStateException("forced IllegalStateException");
        }
    }

    /**
     * Helper class whose {@code hashCode()} deliberately throws a custom unchecked exception.
     */
    private static final class MyRuntimeException extends RuntimeException {

        MyRuntimeException(String msg) {
            super(msg);
        }
    }

    private static final class CustomRuntimeHash {

        @Override
        public int hashCode() {
            throw new MyRuntimeException("forced MyRuntimeException");
        }
    }

    /**
     * Provides test data for normal hashCode calculations.
     *
     * Each {@code Arguments} consists of:
     * <ul>
     *   <li>description – human readable text for the test case</li>
     *   <li>element to add to the list (may be {@code null})</li>
     *   <li>expected hash code value</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> normalHashCodeProvider() {
        return Stream.of(// uninitialized (default constructor)
        org.junit.jupiter.params.provider.Arguments.of("default constructor – uninitialized element", null, 1, false), // element added is an Integer 5
        org.junit.jupiter.params.provider.Arguments.of("initialized with Integer 5", 5, Arrays.hashCode(new Object[] { 5 }), true), // element added is a String "test"
        org.junit.jupiter.params.provider.Arguments.of("initialized with String \"test\"", "test", Arrays.hashCode(new Object[] { "test" }), true), // element added is null (still a valid element, not UNINITIALIZED)
        org.junit.jupiter.params.provider.Arguments.of("initialized with null element", null, Arrays.hashCode(new Object[] { null }), true));
    }

    @Test
    void hashCode_returnsExpectedValue_forNonNullElement() {
        // given
        String element = "test-element";
        SingletonList<String> list = new SingletonList<>(element);
        // when
        int actualHash = list.hashCode();
        // then
        int expectedHash = Arrays.hashCode(new Object[] { element });
        assertEquals(expectedHash, actualHash, "hashCode should delegate to Arrays.hashCode for a non‑null element");
    }

    @Test
    void hashCode_returnsOne_whenElementIsNullInConstructor() {
        // given: passing null should leave the internal element UNINITIALIZED
        SingletonList<Object> list = new SingletonList<>(null);
        // when
        int actualHash = list.hashCode();
        // then
        assertEquals(1, actualHash, "hashCode should be 1 when the internal element is UNINITIALIZED (null passed to ctor)");
    }

    @Test
    void hashCode_returnsOne_forDefaultConstructor() {
        // given: default constructor leaves the element UNINITIALIZED
        SingletonList<Object> list = new SingletonList<>();
        // when
        int actualHash = list.hashCode();
        // then
        assertEquals(1, actualHash, "hashCode should be 1 when the internal element is UNINITIALIZED (default ctor)");
    }

    @Test
    void hashCode_isConsistentAcrossMultipleCalls() {
        // given
        SingletonList<Integer> list = new SingletonList<>();
        list.add(5);
        int expected = Arrays.hashCode(new Object[] { 5 });
        // when / then
        assertEquals(expected, list.hashCode(), "first call");
        assertEquals(expected, list.hashCode(), "second call – should be identical");
        assertEquals(expected, list.hashCode(), "third call – still identical");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("normalHashCodeProvider")
    void hashCode_calculatesCorrectly(String description, Object elementToAdd, int expectedHash, boolean shouldAdd) {
        // given
        SingletonList<Object> list = new SingletonList<>();
        // when – optionally add an element to move the internal state out of UNINITIALIZED
        if (shouldAdd) {
            // Using List#add which for SingletonList sets the sole element.
            list.add(elementToAdd);
        }
        // then
        assertEquals(expectedHash, list.hashCode(), () -> "hashCode mismatch for case: " + description);
    }

    @Test
    void hashCode_propagatesIllegalStateExceptionFromElement() {
        // given
        SingletonList<IllegalStateHash> list = new SingletonList<>();
        list.add(new IllegalStateHash());
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, list::hashCode, "hashCode should propagate IllegalStateException from the element");
        assertEquals("forced IllegalStateException", thrown.getMessage());
    }

    @Test
    void hashCode_propagatesCustomRuntimeExceptionFromElement() {
        // given
        SingletonList<CustomRuntimeHash> list = new SingletonList<>();
        list.add(new CustomRuntimeHash());
        // when / then
        MyRuntimeException thrown = assertThrows(MyRuntimeException.class, list::hashCode, "hashCode should propagate custom RuntimeException from the element");
        assertEquals("forced MyRuntimeException", thrown.getMessage());
    }
}
