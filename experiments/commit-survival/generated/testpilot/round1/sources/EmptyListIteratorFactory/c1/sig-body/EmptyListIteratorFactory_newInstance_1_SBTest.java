package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import java.util.Collections;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import static org.junit.Assert.*;

public class EmptyListIteratorFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyListIteratorFactory factory = new EmptyListIteratorFactory();
        // The parameters are irrelevant for this factory; we can pass null or mocks.
        JsonObject dummyJson = null;
        Resolver dummyResolver = null;

        // Act
        Object result = factory.newInstance(Object.class, dummyJson, dummyResolver);
        assertNotNull("Factory should never return null", result);
        assertTrue("Result should be a ListIterator", result instanceof ListIterator);

        @SuppressWarnings("unchecked")
        ListIterator<Object> iterator = (ListIterator<Object>) result;

        // Assert that the iterator behaves like Collections.emptyListIterator()
        assertFalse("hasNext() must be false for an empty iterator", iterator.hasNext());
        assertFalse("hasPrevious() must be false for an empty iterator", iterator.hasPrevious());

        // next() should throw NoSuchElementException
        try {
            iterator.next();
            fail("next() should throw NoSuchElementException on an empty iterator");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // previous() should throw NoSuchElementException
        try {
            iterator.previous();
            fail("previous() should throw NoSuchElementException on an empty iterator");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // remove() should throw IllegalStateException (as per Collections.emptyListIterator())
        try {
            iterator.remove();
            fail("remove() should throw IllegalStateException on an empty iterator");
        } catch (IllegalStateException expected) {
            // expected
        }

        // The factory returns the singleton instance from Collections.emptyListIterator()
        assertSame("Factory should return the same singleton instance as Collections.emptyListIterator()",
                Collections.emptyListIterator(), iterator);
    }
}
