package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;
import org.mockito.Mockito;

public class EmptyIteratorFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange: create mocks for the parameters that are ignored by the factory
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act: invoke the factory method
        EmptyIteratorFactory factory = new EmptyIteratorFactory();
        Object result = factory.newInstance(Iterator.class, mockJson, mockResolver);

        // Assert: the result should be an empty Iterator
        assertTrue("Result should be an Iterator", result instanceof Iterator);
        @SuppressWarnings("unchecked")
        Iterator<Object> iterator = (Iterator<Object>) result;

        // The iterator must report no elements
        assertFalse("Iterator should have no next element", iterator.hasNext());

        // next() must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }

        // remove() on the empty iterator throws IllegalStateException (as per Collections.emptyIterator())
        try {
            iterator.remove();
            fail("Calling remove() on an empty iterator should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected path
        }

        // Verify that the factory ignores the supplied class, JsonObject, and Resolver
        Object secondResult = factory.newInstance(String.class, mockJson, mockResolver);
        assertSame("Empty iterator instances should be the same singleton", result, secondResult);
    }
}
