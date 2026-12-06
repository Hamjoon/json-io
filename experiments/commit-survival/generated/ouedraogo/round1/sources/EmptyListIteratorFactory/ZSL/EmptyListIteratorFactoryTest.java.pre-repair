package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.util.Collections;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link EmptyListIteratorFactory}.
 *
 * The factory is extremely small – it merely returns {@link Collections#emptyListIterator()}.
 * Nevertheless we verify:
 * <ul>
 *   <li>the returned object is a {@link ListIterator} that is empty</li>
 *   <li>its behaviour (hasNext/hasPrevious, next/previous, remove, set, add) matches the contract of the empty iterator</li>
 *   <li>that the factory’s default methods from {@link JsonReader.ClassFactory} do not throw</li>
 *   <li>that the same singleton instance is returned on successive calls</li>
 * </ul>
 *
 * No mocking frameworks are used – a minimal concrete {@link Resolver} implementation is provided
 * solely to satisfy the method signature.
 */
public class EmptyListIteratorFactoryTest {

    /** Minimal concrete Resolver – all abstract methods are no‑ops. */
    private static class TestResolver extends Resolver {
        TestResolver() {
            // All arguments are allowed to be {@code null} for the purpose of these tests.
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // no‑op
        }
    }

    private final EmptyListIteratorFactory factory = new EmptyListIteratorFactory();
    private final JsonObject dummyJson = new JsonObject(); // unused but required by the API
    private final Resolver dummyResolver = new TestResolver();

    /** Helper to obtain a fresh empty iterator from the factory. */
    private ListIterator<?> getIterator() {
        Object obj = factory.newInstance(ListIterator.class, dummyJson, dummyResolver);
        assertTrue("Factory should return a ListIterator", obj instanceof ListIterator);
        return (ListIterator<?>) obj;
    }

    @Test
    public void testNewInstanceReturnsEmptyListIterator() {
        ListIterator<?> it = getIterator();

        // The iterator must report that there are no elements.
        assertFalse("empty iterator must have no next element", it.hasNext());
        assertFalse("empty iterator must have no previous element", it.hasPrevious());

        // next() and previous() must throw NoSuchElementException.
        try {
            it.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        try {
            it.previous();
            fail("Calling previous() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // remove(), set(Object) and add(Object) must throw UnsupportedOperationException.
        try {
            it.remove();
            fail("remove() on empty iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.set("foo");
            fail("set() on empty iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.add("bar");
            fail("add() on empty iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testSingletonInstanceIsReturned() {
        ListIterator<?> it1 = getIterator();
        ListIterator<?> it2 = getIterator();

        // Collections.emptyListIterator() returns the same singleton instance.
        assertSame("Factory should return the same singleton instance on each call", it1, it2);
    }

    @Test
    public void testIsObjectFinalDefaultImplementation() {
        // The default implementation of isObjectFinal() is defined in the interface.
        // We only need to ensure it does not throw and returns a boolean.
        boolean result = factory.isObjectFinal();
        // The contract of the library states that factories are non‑final by default,
        // so we expect false.  If the library changes this expectation, the test will
        // highlight the regression.
        assertFalse("Default isObjectFinal() should be false", result);
    }

    @Test
    public void testGatherRemainingValuesDefaultDoesNothing() {
        // Prepare mutable arguments that the default method could (in theory) modify.
        List<Object> arguments = new ArrayList<>();
        Set<String> excluded = Collections.emptySet();

        // The method should simply return without throwing.
        factory.gatherRemainingValues(dummyResolver, dummyJson, arguments, excluded);

        // Ensure that the arguments list has not been altered.
        assertTrue("Arguments list should remain unchanged after default gatherRemainingValues", arguments.isEmpty());
    }
}
