package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.HashSet;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EmptySetFactoryTest {

    /**
     * Verify that the factory returns the singleton empty set provided by {@link Collections#emptySet()}.
     * The returned set must be empty, immutable and the same instance on successive calls.
     */
    @Test
    public void testNewInstanceReturnsSingletonEmptySet() {
        EmptySetFactory factory = new EmptySetFactory();

        // Call with null arguments – the implementation does not use them.
        Object result1 = factory.newInstance(String.class, null, null);
        Object result2 = factory.newInstance(Integer.class, new JsonObject(), null);
        Object result3 = factory.newInstance(Set.class, new JsonObject(), null);

        // All results must be a Set, must be empty, and must be the exact same instance.
        assertThat(result1, instanceOf(Set.class));
        assertThat(result2, instanceOf(Set.class));
        assertThat(result3, instanceOf(Set.class));

        Set<?> set1 = (Set<?>) result1;
        Set<?> set2 = (Set<?>) result2;
        Set<?> set3 = (Set<?>) result3;

        assertTrue("Set should be empty", set1.isEmpty());
        assertTrue("Set should be empty", set2.isEmpty());
        assertTrue("Set should be empty", set3.isEmpty());

        // Verify that the factory returns the Collections.emptySet() singleton.
        assertSame("Factory must return the Collections.emptySet() singleton", Collections.emptySet(), set1);
        assertSame("Factory must return the same singleton on subsequent calls", set1, set2);
        assertSame("Factory must return the same singleton on subsequent calls", set2, set3);
    }

    /**
     * The set returned by {@code Collections.emptySet()} is immutable.
     * Attempting to modify it must throw {@link UnsupportedOperationException}.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedSetIsImmutable() {
        EmptySetFactory factory = new EmptySetFactory();
        Set<?> emptySet = (Set<?>) factory.newInstance(Object.class, null, null);
        // This operation must fail.
        emptySet.add("should fail");
    }

    /**
     * The factory implements {@link JsonReader.ClassFactory}. The default
     * {@code isObjectFinal()} method should return {@code false}.
     */
    @Test
    public void testFactoryImplementsClassFactoryAndDefaultMethods() {
        EmptySetFactory factory = new EmptySetFactory();

        // Verify that the factory is an instance of the expected interface.
        assertTrue("EmptySetFactory must implement JsonReader.ClassFactory",
                factory instanceof JsonReader.ClassFactory);

        // The default implementation of isObjectFinal should be false.
        boolean isFinal = ((JsonReader.ClassFactory) factory).isObjectFinal();
        assertFalse("Default isObjectFinal() should be false", isFinal);
    }

    /**
     * The default {@code gatherRemainingValues} method is a no‑op.
     * Calling it with typical arguments must not throw any exception.
     */
    @Test
    public void testGatherRemainingValuesDoesNotThrow() {
        EmptySetFactory factory = new EmptySetFactory();

        // Prepare dummy arguments – they are not used by the default implementation.
        Resolver dummyResolver = null; // allowed because the method does not dereference it
        JsonObject dummyJsonObject = new JsonObject(); // empty JsonObject
        List<Object> dummyArguments = new ArrayList<>();
        Set<String> dummyExcludedFields = new HashSet<>();

        // The call should complete without throwing.
        ((JsonReader.ClassFactory) factory).gatherRemainingValues(
                dummyResolver,
                dummyJsonObject,
                dummyArguments,
                dummyExcludedFields
        );
    }
}
