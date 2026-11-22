package com.cedarsoftware.io.util;

import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link SingletonSet#clear()} and related behaviour.
 */
@ExtendWith(MockitoExtension.class)
class SingletonSet_clear_Test {

    private SingletonSet<String> emptySet;
    private SingletonSet<String> nonEmptySet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a set without an element and a set with a single element.
        emptySet = new SingletonSet<>();
        nonEmptySet = new SingletonSet<>("value");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test tidy.
        emptySet = null;
        nonEmptySet = null;
    }

    /**
     * Provides a description and a lambda that performs a supported operation
     * on the supplied {@link SingletonSet}.  After the operation we expect
     * {@code clear()} to still throw {@link UnsupportedOperationException}.
     */
    private static Stream<Arguments> preOperations() {
        return Stream.of(
                Arguments.of("after contains()", (Consumer<SingletonSet<String>>) set -> set.contains("any")),
                Arguments.of("after containsAll()", (Consumer<SingletonSet<String>>) set -> set.containsAll(Collections.emptyList())),
                Arguments.of("after isEmpty()", (Consumer<SingletonSet<String>>) SingletonSet::isEmpty),
                Arguments.of("after size()", (Consumer<SingletonSet<String>>) set -> set.size()),
                Arguments.of("after iterator().hasNext()", (Consumer<SingletonSet<String>>) set -> set.iterator().hasNext()),
                Arguments.of("after iterator().next()", (Consumer<SingletonSet<String>>) set -> {
                    Iterator<String> it = set.iterator();
                    if (it.hasNext()) {
                        it.next();
                    }
                }),
                Arguments.of("after iterator().remove()", (Consumer<SingletonSet<String>>) set -> {
                    Iterator<String> it = set.iterator();
                    if (it.hasNext()) {
                        it.next();
                        assertThrows(UnsupportedOperationException.class, it::remove,
                                "iterator.remove() is expected to throw UnsupportedOperationException");
                    }
                }),
                Arguments.of("after toArray()", (Consumer<SingletonSet<String>>) set -> set.toArray()),
                Arguments.of("after toArray(T[])", (Consumer<SingletonSet<String>>) set -> {
                    String[] arr = new String[1];
                    set.toArray(arr);
                }),
                Arguments.of("after add()", (Consumer<SingletonSet<String>>) set -> {
                    assertThrows(UnsupportedOperationException.class, () -> set.add("new"),
                            "add() itself must throw UnsupportedOperationException");
                }),
                Arguments.of("after addAll()", (Consumer<SingletonSet<String>>) set -> {
                    assertThrows(UnsupportedOperationException.class,
                            () -> set.addAll(Collections.singleton("new")),
                            "addAll() itself must throw UnsupportedOperationException");
                }),
                Arguments.of("after remove()", (Consumer<SingletonSet<String>>) set -> {
                    assertFalse(set.remove("non‑existent"));
                }),
                Arguments.of("after removeAll()", (Consumer<SingletonSet<String>>) set -> {
                    assertFalse(set.removeAll(Collections.singleton("non‑existent")));
                }),
                Arguments.of("after retainAll()", (Consumer<SingletonSet<String>>) set -> {
                    assertFalse(set.retainAll(Collections.singleton("non‑existent")));
                })
        );
    }

    /**
     * Convenience factory for tests – not part of the Set contract.
     */
    public static <T> SingletonSet<T> of() {
        return new SingletonSet<>();
    }

    public static <T> SingletonSet<T> of(T element) {
        return new SingletonSet<>(element);
    }

    @Test
    void clearOnEmptySetThrowsUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class,
                emptySet::clear,
                "clear() should throw UnsupportedOperationException for an empty SingletonSet");
        assertEquals("Cannot clear singleton set", ex.getMessage());
    }

    @Test
    void clearOnNonEmptySetThrowsUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class,
                nonEmptySet::clear,
                "clear() should throw UnsupportedOperationException for a non‑empty SingletonSet");
        assertEquals("Cannot clear singleton set", ex.getMessage());
    }

    @ParameterizedTest(name = "clear() {0}")
    @MethodSource("preOperations")
    void clearAfterVariousOperations(String description, Consumer<SingletonSet<String>> operation) {
        // Perform the pre‑condition operation on a non‑empty set.
        operation.accept(nonEmptySet);
        // Verify that clear() still throws the expected exception.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class,
                nonEmptySet::clear,
                "clear() should still throw after " + description);
        assertEquals("Cannot clear singleton set", ex.getMessage());
    }

    @Test
    void clearOnIntegerSingletonSetThrowsUnsupportedOperationException() {
        SingletonSet<Integer> intSet = new SingletonSet<>(42);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class,
                intSet::clear,
                "clear() must throw for a SingletonSet<Integer>");
        assertEquals("Cannot clear singleton set", ex.getMessage());
    }
}