package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import java.util.Iterator;
import java.util.NoSuchElementException;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link EmptyIteratorFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class EmptyIteratorFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange: create the factory and mock dependencies
        EmptyIteratorFactory factory = new EmptyIteratorFactory();
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act: request a new instance for the Iterator class
        Object result = factory.newInstance(Iterator.class, mockJson, mockResolver);

        // Assert: result should be a non‑null Iterator with no elements
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of Iterator", result instanceof Iterator);

        @SuppressWarnings("unchecked")
        Iterator<Object> iterator = (Iterator<Object>) result;

        // The iterator must report no next element
        assertFalse("Empty iterator should have no next element", iterator.hasNext());

        // Calling next() on an empty iterator should throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }

        // Verify that the factory does not interact with the JsonObject or Resolver
        Mockito.verifyZeroInteractions(mockJson, mockResolver);
    }
}
