package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptyListIteratorFactoryTest {

    /**
     * List all public methods of {@link EmptyListIteratorFactory}.
     * Currently the class defines only one public method:
     * <pre>
     *   public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
     * </pre>
     * The method is declared in the {@code JsonReader.ClassFactory} interface and is
     * overridden here to always return {@code Collections.emptyListIterator()}.
     */

    /*** BASIC FUNCTIONALITY TESTS ***/

    @Test
    public void testNewInstanceReturnsEmptyListIterator() {
        EmptyListIteratorFactory factory = new EmptyListIteratorFactory();

        // Normal (non‑null) arguments – they are ignored by the implementation.
        Class<?> dummyClass = java.util.ArrayList.class;
        JsonObject dummyJson = new JsonObject(); // empty JsonObject is sufficient
        Resolver dummyResolver = null; // not used

        Object result = factory.newInstance(dummyClass, dummyJson, dummyResolver);

        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be a ListIterator", result instanceof ListIterator);

        ListIterator<?> it = (ListIterator<?>) result;

        // The iterator must be empty.
        assertFalse("Empty iterator must report hasNext == false", it.hasNext());
        assertFalse("Empty iterator must report hasPrevious == false", it.hasPrevious());

        // next() on an empty iterator should throw NoSuchElementException.
        try {
            it.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // previous() on an empty iterator should also throw NoSuchElementException.
        try {
            it.previous();
            fail("Calling previous() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // remove() must throw UnsupportedOperationException (immutable iterator).
        try {
            it.remove();
            fail("Calling remove() on an empty iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // add() and set() are also unsupported.
        try {
            it.add("something");
            fail("Calling add() on an empty iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.set("something");
            fail("Calling set() on an empty iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /*** EDGE‑CASE TESTS ***/

    @Test
    public void testNewInstanceWithAllNullArguments() {
        EmptyListIteratorFactory factory = new EmptyListIteratorFactory();

        // All parameters are null – the method should still return a valid empty iterator.
        Object result = factory.newInstance(null, null, null);

        assertNotNull("Result must not be null even when all arguments are null", result);
        assertTrue("Result must be a ListIterator", result instanceof ListIterator);

        ListIterator<?> it = (ListIterator<?>) result;
        assertFalse("Iterator must be empty (hasNext false) when created with null args", it.hasNext());
    }

    @Test
    public void testNewInstanceWithPrimitiveClassArgument() {
        EmptyListIteratorFactory factory = new EmptyListIteratorFactory();

        // Use a primitive type as the class argument – still ignored.
        Object result = factory.newInstance(int.class, new JsonObject(), null);

        assertNotNull(result);
        assertTrue(result instanceof ListIterator);
        assertFalse(((ListIterator<?>) result).hasNext());
    }

    @Test
    public void testMultipleCallsReturnEquivalentIterators() {
        EmptyListIteratorFactory factory = new EmptyListIteratorFactory();

        ListIterator<?> it1 = (ListIterator<?>) factory.newInstance(Object.class, new JsonObject(), null);
        ListIterator<?> it2 = (ListIterator<?>) factory.newInstance(Object.class, new JsonObject(), null);

        // The concrete iterator returned by Collections.emptyListIterator() is a singleton.
        // The test verifies that both iterators behave identically and are, in fact,
        // the same instance (the JDK contract does not forbid this).
        assertTrue("Both iterators should be empty", !it1.hasNext() && !it2.hasNext());

        // They may be the same instance; using == is acceptable for this verification.
        assertSame("EmptyListIteratorFactory should return the same singleton instance each time",
                it1, it2);
    }

    /*** CONFIRMATION THAT THE RETURNED OBJECT IS EXACTLY THE JDK SINGLETON ***/

    @Test
    public void testReturnedIteratorIsJdkEmptyListIterator() {
        EmptyListIteratorFactory factory = new EmptyListIteratorFactory();

        ListIterator<?> factoryIter = (ListIterator<?>) factory.newInstance(String.class, new JsonObject(), null);
        ListIterator<?> jdkIter = Collections.emptyListIterator();

        // The two iterators should be equal according to Object.equals (which for the JDK
        // implementation is reference equality). Using assertSame makes the intention clear.
        assertSame("Factory should return the exact iterator provided by Collections.emptyListIterator()",
                jdkIter, factoryIter);
    }
}
