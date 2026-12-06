package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.Injector;
import org.junit.Test;

import java.util.Collections;
import java.util.ListIterator;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class EmptyListIteratorFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyListIteratorFactory factory = new EmptyListIteratorFactory();
        JsonObject dummyJson = new JsonObject(); // content is irrelevant for an empty iterator

        // Create a minimal concrete Resolver – the factory only needs the resolve() method.
        Resolver dummyResolver = new Resolver(
                /*ReadOptions*/ null,
                /*ReferenceTracker*/ null,
                /*Converter*/ null) {

            @Override
            public Object resolve(Object o) {
                return o;
            }

            @Override
            public void assignField(JsonObject json, Injector injector, Object target) {
                // No‑op – not used in this test
            }
        };

        // Act
        Object result = factory.newInstance(String.class, dummyJson, dummyResolver);

        // Assert: result must be a ListIterator
        assertNotNull("Factory returned null", result);
        assertTrue("Factory should return a ListIterator", result instanceof ListIterator);
        @SuppressWarnings("unchecked")
        ListIterator<Object> iterator = (ListIterator<Object>) result;

        // The iterator must be empty
        assertFalse("Empty iterator should have no next element", iterator.hasNext());
        assertFalse("Empty iterator should have no previous element", iterator.hasPrevious());
        assertEquals("nextIndex of empty iterator should be 0", 0, iterator.nextIndex());
        assertEquals("previousIndex of empty iterator should be -1", -1, iterator.previousIndex());

        // next() and previous() must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException ignored) {
        }

        try {
            iterator.previous();
            fail("Calling previous() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException ignored) {
        }

        // The iterator returned should be the same as Collections.emptyListIterator()
        // (implementation detail – many factories simply delegate to this singleton)
        assertSame("Factory should return the standard empty ListIterator instance",
                Collections.emptyListIterator(), iterator);
    }
}
