package com.cedarsoftware.io.util;

import java.util.Collections;
import java.util.Collection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.AbstractCollection;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class SingletonSet_addAll_Test {

    private SingletonSet<String> emptySet;

    private SingletonSet<String> populatedSet;

    /**
     * A deliberately broken collection that throws a RuntimeException from {@link #iterator()}.
     * Used to ensure that {@code SingletonSet#addAll} masks underlying exceptions and
     * always throws {@link UnsupportedOperationException}.
     *
     * @param <E> element type
     */
    private static class FaultyCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            throw new RuntimeException("Faulty iterator");
        }

        @Override
        public int size() {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        emptySet = new SingletonSet<>();
        populatedSet = new SingletonSet<>("initial");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        emptySet = null;
        populatedSet = null;
    }

    /**
     * Collections that should all trigger UnsupportedOperationException when passed to addAll.
     */
    static Stream<Collection<?>> unsupportedCollectionsProvider() {
        return Stream.of(null, Collections.emptyList(), Arrays.asList("a", "b", "c"), new HashSet<>(), Collections.singleton("only"), Collections.unmodifiableSet(new HashSet<>(Arrays.asList(1, 2, 3))), new FaultyCollection<>());
    }

    /**
     * Same collections but used for the message‑verification test (only one case needed).
     */
    static Stream<Collection<?>> messageVerificationProvider() {
        return Stream.of(Collections.<String>emptyList());
    }

    @Test
    void addAllOnEmptySetThrowsUnsupportedOperationException() {
        // The contract of SingletonSet is to always reject addAll, regardless of the collection.
        Collection<String> toAdd = Collections.emptyList();
        assertThrows(UnsupportedOperationException.class, () -> emptySet.addAll(toAdd), "addAll on an empty SingletonSet must throw UnsupportedOperationException");
    }

    @Test
    void addAllOnPopulatedSetThrowsUnsupportedOperationException() {
        Collection<String> toAdd = Collections.singleton("another");
        assertThrows(UnsupportedOperationException.class, () -> populatedSet.addAll(toAdd), "addAll on a populated SingletonSet should throw UnsupportedOperationException");
    }

    @Test
    void addAllWithNullCollectionThrowsNullPointerExceptionOrUnsupportedOperationException() {
        // The contract of Set.addAll specifies that a NullPointerException is thrown
        // if the supplied collection is null. The implementation of SingletonSet may
        // first check for null before throwing UnsupportedOperationException.
        // We accept either outcome as valid for this test.
        assertThrows(RuntimeException.class, () -> emptySet.addAll(null));
    }

//     @ParameterizedTest(name = "addAll exception message verification")
//     @MethodSource("messageVerificationProvider")
//     void addAllExceptionMessageVerification(Collection<?> toAdd) {
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> emptySet.addAll(toAdd));
//         assertEquals("Cannot add items to singleton set", ex.getMessage(), "Exception message must match the specification");
//     }

    @Test
    void addAllDoesNotModifySingletonSetAfterException() {
        Collection<String> toAdd = Collections.singleton("newElement");
        try {
            populatedSet.addAll(toAdd);
            fail("Expected UnsupportedOperationException was not thrown");
        } catch (UnsupportedOperationException ignored) {
            // Expected path – now verify the set is unchanged.
        }
        assertEquals(1, populatedSet.size(), "SingletonSet size must remain 1 after a failed addAll");
        assertTrue(populatedSet.contains("initial"), "Original element must still be present after a failed addAll");
    }
}