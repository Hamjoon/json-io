package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.Assert.*;

public class EmptyListIteratorFactoryTest {

    private final EmptyListIteratorFactory factory = new EmptyListIteratorFactory();

    /**
     * The factory should always return {@link Collections#emptyListIterator()}.
     * Verify that the returned iterator behaves like an empty, immutable iterator.
     */
    @Test
    public void testNewInstanceReturnsEmptyListIterator() {
        Object result = factory.newInstance(Object.class, null, null);
        assertNotNull("Factory must not return null", result);
        assertTrue("Result must be a ListIterator", result instanceof ListIterator);

        @SuppressWarnings("unchecked")
        ListIterator<Object> iterator = (ListIterator<Object>) result;

        // Empty iterator – no elements to traverse
        assertFalse("hasNext() must be false for empty iterator", iterator.hasNext());
        assertFalse("hasPrevious() must be false for empty iterator", iterator.hasPrevious());

        // Index positions for an empty iterator
        assertEquals("nextIndex() must be 0 for empty iterator", 0, iterator.nextIndex());
        assertEquals("previousIndex() must be -1 for empty iterator", -1, iterator.previousIndex());

        // next() and previous() must throw NoSuchElementException
        try {
            iterator.next();
            fail("next() should throw NoSuchElementException on empty iterator");
        } catch (NoSuchElementException expected) {
            // expected
        }

        try {
            iterator.previous();
            fail("previous() should throw NoSuchElementException on empty iterator");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // Modification operations must throw UnsupportedOperationException
        try {
            iterator.remove();
            fail("remove() should throw UnsupportedOperationException on empty iterator");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            iterator.set("any");
            fail("set() should throw UnsupportedOperationException on empty iterator");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            iterator.add("any");
            fail("add() should throw UnsupportedOperationException on empty iterator");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /**
     * {@link Collections#emptyListIterator()} returns a singleton instance.
     * The factory should therefore return the same instance on each call.
     */
    @Test
    public void testSingletonInstance() {
        ListIterator<?> it1 = (ListIterator<?>) factory.newInstance(Object.class, null, null);
        ListIterator<?> it2 = (ListIterator<?>) factory.newInstance(Object.class, null, null);
        assertSame("Factory must return the same singleton instance", it1, it2);
    }

    /**
     * The default methods defined in {@link com.cedarsoftware.io.JsonReader.ClassFactory}
     * should be callable without throwing exceptions.
     */
    @Test
    public void testDefaultInterfaceMethods() {
        // isObjectFinal() has a default implementation that returns false.
        assertFalse("Default isObjectFinal() should return false", factory.isObjectFinal());

        // gatherRemainingValues() has an empty default implementation – just ensure it does not NPE.
        JsonObject dummyJson = new JsonObject(); // using the public constructor
        Resolver dummyResolver = null; // not used by the default method
        Set<String> excluded = new HashSet<>();
        java.util.List<Object> arguments = new ArrayList<>();

        // No exception should be thrown
        factory.gatherRemainingValues(dummyResolver, dummyJson, arguments, excluded);
    }

    /**
     * Verify that passing non‑null JsonObject and Resolver does not affect the result.
     * The factory ignores these arguments, but we still test the contract.
     */
    @Test
    public void testNewInstanceIgnoresParameters() {
        JsonObject json = new JsonObject();
        json.put("key", "value");

        // A minimal concrete Resolver implementation is not required because the factory does not use it.
        Resolver resolver = null;

        ListIterator<?> iterator = (ListIterator<?>) factory.newInstance(String.class, json, resolver);
        assertNotNull("Iterator must still be non‑null when parameters are supplied", iterator);
        assertFalse("Iterator must still be empty", iterator.hasNext());
    }
}
