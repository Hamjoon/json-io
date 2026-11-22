package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptyIteratorFactoryTest {

    private final EmptyIteratorFactory factory = new EmptyIteratorFactory();

    /**
     * Verify that {@code newInstance} always returns the singleton empty iterator
     * regardless of the arguments supplied.
     */
    @Test
    public void testNewInstanceReturnsEmptyIterator() {
        // Prepare a variety of arguments – they should be ignored by the factory.
        Class<?> clazz = String.class;
        JsonObject jsonObject = new JsonObject(); // default empty JsonObject
        Resolver resolver = null; // Resolver is abstract; passing null is legal for this factory

        Iterator<?> it1 = (Iterator<?>) factory.newInstance(clazz, jsonObject, resolver);
        Iterator<?> it2 = (Iterator<?>) factory.newInstance(null, null, null);
        Iterator<?> it3 = (Iterator<?>) factory.newInstance(Integer.class, new JsonObject(), null);

        // All returned iterators must be the same singleton instance.
        assertSame("Factory should return the Collections.emptyIterator singleton", Collections.emptyIterator(), it1);
        assertSame(it1, it2);
        assertSame(it1, it3);

        // The iterator must report no elements.
        assertFalse("Empty iterator must have no next element", it1.hasNext());

        // Calling next() on an empty iterator must throw NoSuchElementException.
        try {
            it1.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }

        // Calling remove() on an empty iterator must throw UnsupportedOperationException.
        try {
            it1.remove();
            fail("Calling remove() on an empty iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    /**
     * Ensure that the iterator returned by the factory truly behaves like an empty iterator
     * when used in a typical iteration context (e.g., in a for‑each loop via {@link Iterable}).
     */
    @Test
    public void testIterationBehaviour() {
        @SuppressWarnings("unchecked")
        Iterator<Object> emptyIter = (Iterator<Object>) factory.newInstance(Object.class, null, null);

        // Simulate a manual loop that would normally process elements.
        int count = 0;
        while (emptyIter.hasNext()) {
            emptyIter.next(); // should never be reached
            count++;
        }
        assertEquals("Loop should never execute for an empty iterator", 0, count);
    }

    /**
     * Verify that the factory implements {@link com.cedarsoftware.io.JsonReader.ClassFactory}
     * without throwing unexpected exceptions when the default methods are invoked.
     */
    @Test
    public void testDefaultInterfaceMethodsDoNotThrow() {
        // The interface provides default implementations; we just ensure they are callable.
        // isObjectFinal() defaults to false.
        assertFalse("Default isObjectFinal should be false", factory.isObjectFinal());

        // gatherRemainingValues is a no‑op default; it should not throw.
        try {
            factory.gatherRemainingValues(null, null, Collections.emptyList(), Collections.emptySet());
        } catch (Exception e) {
            fail("Default gatherRemainingValues should not throw, but got: " + e);
        }
    }
}
