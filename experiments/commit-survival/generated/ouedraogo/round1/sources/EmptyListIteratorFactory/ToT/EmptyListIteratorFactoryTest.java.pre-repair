package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptyListIteratorFactoryTest {

    private final EmptyListIteratorFactory factory = new EmptyListIteratorFactory();

    /**
     * Helper that invokes the factory with the supplied arguments.
     */
    private ListIterator<?> createIterator(Class<?> clazz, JsonObject jsonObj, Resolver resolver) {
        Object result = factory.newInstance(clazz, jsonObj, resolver);
        assertNotNull("Factory should never return null", result);
        assertTrue("Factory must return a ListIterator", result instanceof ListIterator);
        return (ListIterator<?>) result;
    }

    @Test
    public void testNewInstanceReturnsEmptyIterator_WithAllNulls() {
        ListIterator<?> it = createIterator(null, null, null);
        // The iterator must be empty
        assertFalse("hasNext should be false for empty iterator", it.hasNext());
        assertFalse("hasPrevious should be false for empty iterator", it.hasPrevious());
    }

    @Test
    public void testNewInstanceReturnsEmptyIterator_WithNonNullArguments() {
        JsonObject dummyJson = new JsonObject(); // empty JsonObject is sufficient
        ListIterator<?> it = createIterator(String.class, dummyJson, null);
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
    }

    @Test
    public void testSingletonBehavior() {
        ListIterator<?> it1 = createIterator(Object.class, new JsonObject(), null);
        ListIterator<?> it2 = createIterator(Object.class, new JsonObject(), null);
        // Collections.emptyListIterator() returns the same singleton instance
        assertSame("Factory should return the same singleton instance on each call", it1, it2);
    }

    @Test(expected = NoSuchElementException.class)
    public void testNextThrowsException() {
        ListIterator<?> it = createIterator(Object.class, new JsonObject(), null);
        // No elements, next() must throw NoSuchElementException
        it.next();
    }

    @Test(expected = NoSuchElementException.class)
    public void testPreviousThrowsException() {
        ListIterator<?> it = createIterator(Object.class, new JsonObject(), null);
        // No elements, previous() must throw NoSuchElementException
        it.previous();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveUnsupported() {
        ListIterator<?> it = createIterator(Object.class, new JsonObject(), null);
        it.remove();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSetUnsupported() {
        ListIterator<?> it = createIterator(Object.class, new JsonObject(), null);
        it.set("anything");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddUnsupported() {
        ListIterator<?> it = createIterator(Object.class, new JsonObject(), null);
        it.add("new");
    }

    @Test
    public void testIteratorStateRemainsEmptyAfterOperations() {
        ListIterator<?> it = createIterator(Object.class, new JsonObject(), null);
        // Verify that even after calling hasNext/hasPrevious repeatedly the iterator stays empty
        for (int i = 0; i < 5; i++) {
            assertFalse(it.hasNext());
            assertFalse(it.hasPrevious());
        }
    }
}
