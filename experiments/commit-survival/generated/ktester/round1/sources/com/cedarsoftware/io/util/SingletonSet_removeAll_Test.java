package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class SingletonSet_removeAll_Test {

    private SingletonSet<String> singletonSet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonSet with a non‑null element.
        singletonSet = new SingletonSet<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        singletonSet = null;
    }

    /**
     * Supplies the collections required for the {@code removeAll_UnsupportedOperationException}
     * test group.
     *
     * @return a stream of arguments for the parameterized test.
     */
    private static Stream<Arguments> provideCollectionsForRemoveAll() {
        return Stream.of(// null collection
        Arguments.of("null collection", null, true), // empty collection
        Arguments.of("empty collection", Collections.emptyList(), false), // collection with a single element (String)
        Arguments.of("single‑element collection (String)", Arrays.asList("a"), false), // collection with multiple elements (Integer)
        Arguments.of("multi‑element collection (Integer)", Arrays.asList(1, 2, 3), false), // collection containing a single null element
        Arguments.of("collection containing null", Collections.singletonList((Object) null), false), // mutable HashSet with two elements
        Arguments.of("mutable HashSet with two entries", new HashSet<String>() {

            {
                add("x");
                add("y");
            }
        }, false));
    }

    @Test
    void removeAll_WithNonEmptyCollection_throwsUnsupportedOperationException() {
        // given
        Collection<String> toRemove = new ArrayList<>();
        toRemove.add("element");
        toRemove.add("another");
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> singletonSet.removeAll(toRemove), "removeAll should throw UnsupportedOperationException for non‑empty collections");
    }

    @Test
    void removeAll_WithEmptyCollection_throwsUnsupportedOperationException() {
        // given
        Collection<String> empty = Collections.emptyList();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> singletonSet.removeAll(empty), "removeAll should throw UnsupportedOperationException even for empty collections");
    }

    @Test
    void removeAll_DoesNotModifySetState() {
        // given
        Collection<String> any = Collections.singleton("element");
        // when
        try {
            singletonSet.removeAll(any);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
        // then
        // The set should still contain its original element.
        assertTrue(singletonSet.contains("element"), "SingletonSet should still contain its original element after failed removeAll");
        assertEquals(1, singletonSet.size(), "SingletonSet size should remain 1 after failed removeAll");
    }

    /**
     * Parameterized test that supplies the various collections described in the
     * JSON test case group {@code removeAll_UnsupportedOperationException}.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>a descriptive name (used by JUnit for reporting),</li>
     *   <li>the collection to pass to {@code removeAll},</li>
     *   <li>a flag indicating whether the collection is {@code null}.</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideCollectionsForRemoveAll")
    void removeAll_AlwaysThrowsUnsupportedOperationException(String description, Collection<?> collection, boolean isNull) {
        // given
        // (the collection is already prepared by the method source)
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> singletonSet.removeAll(collection), description + ": Expected UnsupportedOperationException");
        // Verify that the set's state is untouched after the exception.
        assertTrue(singletonSet.contains("element"), description + ": SingletonSet should still contain its original element");
        assertEquals(1, singletonSet.size(), description + ": SingletonSet size should remain 1");
    }
}
