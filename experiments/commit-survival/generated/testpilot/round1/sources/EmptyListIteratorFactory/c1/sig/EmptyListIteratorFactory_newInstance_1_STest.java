package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.ListIterator;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class EmptyListIteratorFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyListIteratorFactory factory = new EmptyListIteratorFactory();
        // The JsonObject and Resolver are not used by the factory, but we provide non‑null
        // placeholders to satisfy the method signature.
        JsonObject dummyJson = new JsonObject();
        Resolver dummyResolver = new Resolver() {
            @Override public Object resolve(Object o) { return o; }
        };

        // Act
        Object result = factory.newInstance(ListIterator.class, dummyJson, dummyResolver);

        // Assert: result is a non‑null ListIterator
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be a ListIterator", result instanceof ListIterator);

        @SuppressWarnings("unchecked")
        ListIterator<Object> iterator = (ListIterator<Object>) result;

        // The iterator must be empty
        assertFalse("Empty iterator should have no next element", iterator.hasNext());
        assertFalse("Empty iterator should have no previous element", iterator.hasPrevious());

        // next() and previous() must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException ignored) {
            // expected
        }

        try {
            iterator.previous();
            fail("Calling previous() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException ignored) {
            // expected
        }

        // nextIndex should be 0 and previousIndex should be -1 for an empty iterator
        assertEquals("nextIndex of empty iterator should be 0", 0, iterator.nextIndex());
        assertEquals("previousIndex of empty iterator should be -1", -1, iterator.previousIndex());
    }
}
