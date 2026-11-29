package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class EmptyIteratorFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyIteratorFactory factory = new EmptyIteratorFactory();
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act
        Object result = factory.newInstance(Iterator.class, mockJson, mockResolver);

        // Assert: result is an Iterator
        assertTrue("Result should be an Iterator", result instanceof Iterator);
        Iterator<?> iterator = (Iterator<?>) result;

        // Assert: iterator is empty
        assertFalse("Iterator should have no elements", iterator.hasNext());

        // Assert: next() throws NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // Assert: remove() throws IllegalStateException (as per Collections.emptyIterator())
        try {
            iterator.remove();
            fail("Calling remove() on an empty iterator should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected
        }

        // Assert: the returned iterator is the singleton from Collections.emptyIterator()
        assertSame("Should return the singleton empty iterator", Collections.emptyIterator(), result);
    }
}
