package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SingletonSet_containsAll_Test {

    /**
     * Provides a stream of arguments for the exception‑related test cases.
     *
     * @return stream of {@link Arguments} containing:
     *         1. the collection to pass to {@code containsAll},
     *         2. the expected exception class,
     *         3. a description used in the assertion message.
     */
    private static Stream<Arguments> exceptionProvider() {
        // 1. Null collection – should cause NullPointerException.
        Arguments nullCase = Arguments.of(null, NullPointerException.class, "Passing a null collection should throw NullPointerException.");
        // 2. Collection whose size() throws UnsupportedOperationException.
        Collection<?> sizeUnsupported = mock(Collection.class);
        when(sizeUnsupported.size()).thenThrow(new UnsupportedOperationException("size not supported"));
        // contains() is never called, but we stub it to avoid accidental NPE if it is.
        when(sizeUnsupported.contains(any())).thenReturn(false);
        Arguments sizeUnsupportedCase = Arguments.of(sizeUnsupported, UnsupportedOperationException.class, "size() throwing UnsupportedOperationException must propagate.");
        // 3. Collection whose contains(Object) throws UnsupportedOperationException.
        Collection<?> containsUnsupported = mock(Collection.class);
        // size passes the size check.
        when(containsUnsupported.size()).thenReturn(1);
        when(containsUnsupported.contains(any())).thenThrow(new UnsupportedOperationException("contains not supported"));
        Arguments containsUnsupportedCase = Arguments.of(containsUnsupported, UnsupportedOperationException.class, "contains(Object) throwing UnsupportedOperationException must propagate.");
        return Stream.of(nullCase, sizeUnsupportedCase, containsUnsupportedCase);
    }

    @Test
    void containsAll_singleMatchingElement_returnsTrue() {
        SingletonSet<String> set = new SingletonSet<>("alpha");
        Collection<String> query = Collections.singleton("alpha");
        assertTrue(set.containsAll(query), "containsAll should return true when the collection size is 1 and it contains the set element");
    }

    @Test
    void containsAll_singleNonMatchingElement_returnsFalse() {
        SingletonSet<String> set = new SingletonSet<>("alpha");
        Collection<String> query = Collections.singleton("beta");
        assertFalse(set.containsAll(query), "containsAll should return false when the collection size is 1 but does not contain the set element");
    }

    @Test
    void containsAll_multipleElements_returnsFalse() {
        SingletonSet<Integer> set = new SingletonSet<>(42);
        Collection<Integer> query = Arrays.asList(42, 99);
        assertFalse(set.containsAll(query), "containsAll must return false when the supplied collection has more than one element");
    }

    @Test
    void containsAll_emptyCollection_returnsFalse() {
        SingletonSet<String> set = new SingletonSet<>("anything");
        Collection<String> empty = Collections.emptyList();
        assertFalse(set.containsAll(empty), "containsAll should return false for an empty collection (size check fails)");
    }

    @Test
    void containsAll_onEmptySingletonSet_alwaysFalse() {
        // The no‑arg constructor leaves the internal element as UNINITIALIZED.
        SingletonSet<String> emptySet = new SingletonSet<>();
        Collection<String> single = Collections.singleton("whatever");
        assertFalse(emptySet.containsAll(single), "An empty SingletonSet cannot contain any element, so containsAll must be false");
    }

    @Test
    void containsAll_nullElementInSingletonSet_behaviour() {
        // When the SingletonSet is constructed with null, it treats the element as UNINITIALIZED
        // and therefore is considered empty.
        SingletonSet<String> set = new SingletonSet<>(null);
        Collection<String> query = Collections.singleton(null);
        assertFalse(set.containsAll(query), "A SingletonSet created with null should behave as empty; containsAll must be false");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionProvider")
    void test_containsAll_exceptions(Collection<?> collection, Class<? extends Throwable> expectedException, String description) {
        // Arrange: a non‑empty SingletonSet to ensure the method reaches the collection checks.
        SingletonSet<String> set = new SingletonSet<>("alpha");
        // Act & Assert: the expected exception should be thrown when invoking containsAll.
        assertThrows(expectedException, () -> set.containsAll(collection), description);
    }
}
