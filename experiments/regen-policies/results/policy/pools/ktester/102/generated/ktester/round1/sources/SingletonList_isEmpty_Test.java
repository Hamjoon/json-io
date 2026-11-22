package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SingletonList_isEmpty_Test {

    // constructed with no arguments
    private SingletonList<String> defaultList;

    // constructed with a non‑null element
    private SingletonList<String> nonNullList;

    // constructed with a null element
    private SingletonList<String> nullList;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN – create the three variations of SingletonList
        // element stays UNINITIALIZED
        defaultList = new SingletonList<>();
        // element is a real value
        nonNullList = new SingletonList<>("value");
        // null is mapped to UNINITIALIZED
        nullList = new SingletonList<>(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly required but keeps the pattern consistent)
        defaultList = null;
        nonNullList = null;
        nullList = null;
    }

    /**
     * Sets the private {@code element} field of a SingletonList via reflection.
     */
    private static <T> void setInternalElement(SingletonList<T> list, T value) {
        try {
            Field f = SingletonList.class.getDeclaredField("element");
            f.setAccessible(true);
            f.set(list, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// case: newly created list – already covered by a dedicated test,
        // but we keep it here for completeness.
        Arguments.of(new SingletonList<>(), true, "A newly created SingletonList should be empty."), // case: after add(T) with non‑null element
        Arguments.of(new SingletonList<String>() {

            {
                add("test");
            }
        }, false, "After adding a non‑null element, isEmpty() must return false."), // case: after clear()
        Arguments.of(new SingletonList<String>() {

            {
                add("temp");
                clear();
            }
        }, true, "After clear() the list should be empty again."), // case: internal element set to null via reflection
        Arguments.of(new SingletonList<String>() {

            {
                setInternalElement(this, null);
            }
        }, false, "When the internal element is explicitly set to null, isEmpty() must return false."));
    }

    static Stream<Arguments> addNullProvider() {
        return Stream.of(Arguments.of(new SingletonList<String>() {

            {
                add(null);
            }
        }, false, "Calling add(null) should replace the sentinel, making isEmpty() false."));
    }

    static Stream<Arguments> addAtIndexProvider() {
        return Stream.of(Arguments.of(new SingletonList<String>() {

            {
                add(0, "indexed");
            }
        }, false, "Adding a non‑null element at index 0 makes the list non‑empty."), Arguments.of(new SingletonList<String>() {

            {
                add(0, null);
            }
        }, false, "Adding a null element at index 0 also makes the list non‑empty."));
    }

    static Stream<Arguments> setProvider() {
        return Stream.of(Arguments.of(new SingletonList<String>("first") {

            {
                set(0, "second");
            }
        }, false, "set(0, newValue) on a non‑empty list keeps it non‑empty."), Arguments.of(new SingletonList<String>("first") {

            {
                set(0, null);
            }
        }, false, "set(0, null) replaces the sentinel, so the list stays non‑empty."));
    }

    static Stream<Arguments> removeProvider() {
        return Stream.of(// remove by index
        Arguments.of(new SingletonList<String>() {

            {
                add("toRemove");
                remove(0);
            }
        }, true, "Removing the sole element by index should make the list empty."), // remove by object
        Arguments.of(new SingletonList<String>() {

            {
                add("toRemove");
                remove((Object) "toRemove");
            }
        }, true, "Removing the sole element via remove(Object) should make the list empty."));
    }

    static Stream<Arguments> addAllProvider() {
        return Stream.of(Arguments.of(new SingletonList<String>() {

            {
                addAll(Collections.singletonList("a"));
            }
        }, false, "addAll with a non‑empty collection makes the list non‑empty."), Arguments.of(new SingletonList<String>() {

            {
                addAll(Collections.emptyList());
            }
        }, true, "addAll with an empty collection leaves the list empty."));
    }

    static Stream<Arguments> removeAllProvider() {
        return Stream.of(Arguments.of(new SingletonList<String>() {

            {
                add("x");
                removeAll(Collections.singleton("x"));
            }
        }, true, "removeAll containing the sole element should empty the list."));
    }

    static Stream<Arguments> retainAllProvider() {
        return Stream.of(Arguments.of(new SingletonList<String>() {

            {
                add("y");
                retainAll(Collections.emptyList());
            }
        }, true, "retainAll with an empty collection should empty the list."));
    }

    @Test
    void isEmpty_returnsTrueForDefaultConstructor() {
        // WHEN
        boolean result = defaultList.isEmpty();
        // THEN
        assertTrue(result, "SingletonList created with the default constructor should be empty");
    }

    @Test
    void isEmpty_returnsFalseWhenElementIsProvided() {
        // WHEN
        boolean result = nonNullList.isEmpty();
        // THEN
        assertFalse(result, "SingletonList constructed with a non‑null element should not be empty");
    }

    @Test
    void isEmpty_returnsTrueWhenConstructedWithNull() {
        // WHEN
        boolean result = nullList.isEmpty();
        // THEN
        assertTrue(result, "SingletonList constructed with null should be treated as empty");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicBehaviorProvider")
    void basicBehavior_isEmpty(SingletonList<String> list, boolean expected, String description) {
        assertEquals(expected, list.isEmpty(), "Unexpected isEmpty() result – " + description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("addNullProvider")
    void afterAddNull_isEmpty(SingletonList<String> list, boolean expected, String description) {
        assertEquals(expected, list.isEmpty(), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("addAtIndexProvider")
    void afterAddAtIndex_isEmpty(SingletonList<String> list, boolean expected, String description) {
        assertEquals(expected, list.isEmpty(), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("setProvider")
    void afterSet_isEmpty(SingletonList<String> list, boolean expected, String description) {
        assertEquals(expected, list.isEmpty(), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("removeProvider")
    void afterRemove_isEmpty(SingletonList<String> list, boolean expected, String description) {
        assertEquals(expected, list.isEmpty(), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("addAllProvider")
    void afterAddAll_isEmpty(SingletonList<String> list, boolean expected, String description) {
        assertEquals(expected, list.isEmpty(), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("removeAllProvider")
    void afterRemoveAll_isEmpty(SingletonList<String> list, boolean expected, String description) {
        assertEquals(expected, list.isEmpty(), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("retainAllProvider")
    void afterRetainAll_isEmpty(SingletonList<String> list, boolean expected, String description) {
        assertEquals(expected, list.isEmpty(), description);
    }
}