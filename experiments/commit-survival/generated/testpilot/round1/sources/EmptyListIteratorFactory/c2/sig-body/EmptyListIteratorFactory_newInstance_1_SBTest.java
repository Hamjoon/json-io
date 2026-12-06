package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ListIterator;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class EmptyListIteratorFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyListIteratorFactory factory = new EmptyListIteratorFactory();
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act
        Object result = factory.newInstance(ListIterator.class, mockJson, mockResolver);

        // Assert: result is a non‑null ListIterator
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be a ListIterator", result instanceof ListIterator);
        assertThat("Result should be a ListIterator", result, instanceOf(ListIterator.class));

        ListIterator<?> iterator = (ListIterator<?>) result;

        // The iterator must be empty
        assertFalse("hasNext() must be false for an empty iterator", iterator.hasNext());
        assertFalse("hasPrevious() must be false for an empty iterator", iterator.hasPrevious());
        assertEquals("nextIndex() must be 0 for an empty iterator", 0, iterator.nextIndex());
        assertEquals("previousIndex() must be -1 for an empty iterator", -1, iterator.previousIndex());

        // next() and previous() must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        try {
            iterator.previous();
            fail("Calling previous() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }
}
