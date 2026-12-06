package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Stream;

class SingletonSet_remove_Test {

    /**
     * Simple user‑defined class for testing custom objects.
     */
    static final class CustomObject {

        final String name;

        CustomObject(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomObject) && Objects.equals(name, ((CustomObject) o).name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

    /**
     * Base class for subclass‑type tests.
     */
    static class BaseClass {
    }

    /**
     * Subclass of {@link BaseClass}.
     */
    static class SubClass extends BaseClass {
    }

    /**
     * Arguments for testing removal from an *empty* {@link SingletonSet}.
     */
    static Stream<Arguments> emptySetRemovalArguments() {
        return Stream.of(Arguments.of("null argument", null), Arguments.of("Integer 42", 42), Arguments.of("String \"testString\"", "testString"), Arguments.of("Double.NaN", Double.NaN), Arguments.of("Date instance", new Date()), Arguments.of("UUID instance", UUID.randomUUID()), Arguments.of("Runnable lambda", (Runnable) () -> {
        }), Arguments.of("Proxy List", Proxy.newProxyInstance(List.class.getClassLoader(), new Class[] { List.class }, (proxy, method, args) -> null)), Arguments.of("CustomObject", new CustomObject("alpha")), Arguments.of("Boolean.TRUE", Boolean.TRUE), Arguments.of("int array", new int[] { 1, 2, 3 }), Arguments.of("empty List", Collections.emptyList()), Arguments.of("SingletonSet instance itself", new SingletonSet<>()));
    }

    /**
     * Arguments for testing removal from a *non‑empty* {@link SingletonSet}.
     */
    static Stream<Arguments> nonEmptySetRemovalArguments() {
        // The stored element for the non‑empty set will be Integer 5.
        Integer stored = Integer.valueOf(5);
        return Stream.of(Arguments.of("null argument", null, stored), Arguments.of("Integer 42 (different value)", 42, stored), Arguments.of("Integer 5 (same value, same instance)", stored, stored), Arguments.of("new Integer(5) (same value, different instance)", new Integer(5), stored), Arguments.of("String \"testString\"", "testString", stored), Arguments.of("Double.NaN", Double.NaN, stored), Arguments.of("Date instance", new Date(), stored), Arguments.of("UUID instance", UUID.randomUUID(), stored), Arguments.of("Runnable lambda", (Runnable) () -> {
        }, stored), Arguments.of("Proxy List", Proxy.newProxyInstance(List.class.getClassLoader(), new Class[] { List.class }, (proxy, method, args) -> null), stored), Arguments.of("CustomObject", new CustomObject("alpha"), stored), Arguments.of("Boolean.TRUE", Boolean.TRUE, stored), Arguments.of("int array", new int[] { 1, 2, 3 }, stored), Arguments.of("empty List", Collections.emptyList(), stored), // Subclass test: stored element is a BaseClass instance
        Arguments.of("SubClass instance (subclass of stored type)", new SubClass(), new BaseClass()), // Placeholder – will be replaced in the test
        Arguments.of("SingletonSet instance itself", null, null));
    }

    @Test
    void removeFromEmptySetThrowsUnsupportedOperationException() {
        // given
        SingletonSet<String> empty = new SingletonSet<>();
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> empty.remove("anything"));
        assertEquals("Cannot remove item from singleton set", ex.getMessage());
        // verify that the set is still empty
        assertTrue(empty.isEmpty());
        assertEquals(0, empty.size());
        assertFalse(empty.contains("anything"));
    }

    @Test
    void removeFromNonEmptySetThrowsUnsupportedOperationException() {
        // given
        SingletonSet<String> set = new SingletonSet<>("value");
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.remove("value"));
        assertEquals("Cannot remove item from singleton set", ex.getMessage());
        // verify that the set still contains the original element
        assertFalse(set.isEmpty());
        assertEquals(1, set.size());
        assertTrue(set.contains("value"));
        assertFalse(set.contains("other"));
    }

    @ParameterizedTest(name = "[{index}] Empty set – remove({0})")
    @MethodSource("emptySetRemovalArguments")
    void removeFromEmptySetAlwaysThrows(String description, Object argument) {
        // given
        SingletonSet<Object> empty = new SingletonSet<>();
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> empty.remove(argument), "Expected UnsupportedOperationException for argument: " + description);
        assertEquals("Cannot remove item from singleton set", ex.getMessage());
        // verify that the set remains empty
        assertTrue(empty.isEmpty(), "Set should still be empty after failed remove");
        assertEquals(0, empty.size(), "Size should remain 0");
        assertFalse(empty.contains(argument), "Set must not contain the argument");
    }

    @ParameterizedTest(name = "[{index}] Non‑empty set – remove({0})")
    @MethodSource("nonEmptySetRemovalArguments")
    void removeFromNonEmptySetAlwaysThrows(String description, Object argument, Object storedElement) {
        // --------------------------------------------------------------------
        // Determine the actual stored element and the argument we will try to remove.
        // --------------------------------------------------------------------
        Object actualStored = storedElement;
        Object argToRemove = argument;
        SingletonSet<Object> set;
        if ("SingletonSet instance itself".equals(description)) {
            // Special case: attempt to remove the set from itself.
            // element stored inside the set
            actualStored = new Object();
            set = new SingletonSet<>(actualStored);
            // we try to remove the set itself
            argToRemove = set;
        } else if (storedElement instanceof BaseClass) {
            // stored element is a BaseClass instance; argument may be a SubClass.
            set = new SingletonSet<>(storedElement);
        } else {
            set = new SingletonSet<>(storedElement);
        }
        // must be effectively final for the lambda
        final Object finalArg = argToRemove;
        // --------------------------------------------------------------------
        // Perform the removal and verify the expected exception.
        // --------------------------------------------------------------------
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.remove(finalArg), "Expected UnsupportedOperationException for argument: " + description);
        assertEquals("Cannot remove item from singleton set", ex.getMessage());
        // --------------------------------------------------------------------
        // Verify that the original element is still present.
        // --------------------------------------------------------------------
        assertFalse(set.isEmpty(), "Set should not become empty after failed remove");
        assertEquals(1, set.size(), "Size should remain 1");
        assertTrue(set.contains(actualStored), "Set must still contain the original stored element");
        // The argument should not be present (unless it happens to be the same instance)
        if (finalArg != null && finalArg != actualStored) {
            assertFalse(set.contains(finalArg), "Set must not contain the argument after failed remove");
        }
    }
}
