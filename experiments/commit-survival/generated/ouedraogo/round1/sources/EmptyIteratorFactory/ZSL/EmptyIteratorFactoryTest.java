package com.cedarsoftware.io.factory;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptyIteratorFactoryTest {

    /**
     * Verify that {@link EmptyIteratorFactory#newInstance(Class, JsonObject, Resolver)}
     * always returns the standard empty iterator supplied by {@link Collections#emptyIterator()}.
     */
    @Test
    public void testNewInstanceReturnsEmptyIterator() {
        EmptyIteratorFactory factory = new EmptyIteratorFactory();

        // The parameters are irrelevant – pass different values to be sure they are ignored.
        Iterator<?> it1 = (Iterator<?>) factory.newInstance(String.class, null, null);
        Iterator<?> it2 = (Iterator<?>) factory.newInstance(Integer.class, new JsonObject(), null);
        Iterator<?> it3 = (Iterator<?>) factory.newInstance(Object.class, null, new Resolver(null, null, null) {
            // Minimal anonymous subclass just to satisfy the abstract class requirement.
            // All abstract methods are left empty because they are never invoked by the factory.
            @Override public void traverseFields(JsonObject jsonObj) {}
            @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
            @Override protected void traverseCollection(JsonObject jsonObj) {}
            @Override protected void traverseArray(JsonObject jsonObj) {}
            @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {}
        });

        // All three calls must return the same singleton instance.
        Iterator<?> emptyIter = Collections.emptyIterator();
        assertSame("Factory should return the singleton empty iterator", emptyIter, it1);
        assertSame("Factory should return the singleton empty iterator", emptyIter, it2);
        assertSame("Factory should return the singleton empty iterator", emptyIter, it3);
    }

    /**
     * The iterator returned by the factory must behave like a normal empty iterator:
     * - {@code hasNext()} returns {@code false}
     * - {@code next()} throws {@link NoSuchElementException}
     * - {@code remove()} throws {@link UnsupportedOperationException}
     */
    @Test
    public void testEmptyIteratorBehavior() {
        EmptyIteratorFactory factory = new EmptyIteratorFactory();
        @SuppressWarnings("unchecked")
        Iterator<Object> iterator = (Iterator<Object>) factory.newInstance(Object.class, null, null);

        // hasNext must be false for an empty iterator
        assertFalse("hasNext() should be false for an empty iterator", iterator.hasNext());

        // next() must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }

        // remove() must throw UnsupportedOperationException
        try {
            iterator.remove();
            fail("Calling remove() on an empty iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    /**
     * Ensure that the factory's returned iterator is immutable – multiple calls to
     * {@code hasNext()} do not change its state.
     */
    @Test
    public void testHasNextIdempotent() {
        EmptyIteratorFactory factory = new EmptyIteratorFactory();
        @SuppressWarnings("unchecked")
        Iterator<Object> iterator = (Iterator<Object>) factory.newInstance(Object.class, null, null);

        // Call hasNext repeatedly and verify it remains false.
        for (int i = 0; i < 5; i++) {
            assertFalse("hasNext() should consistently return false", iterator.hasNext());
        }
    }
}
