package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link EmptyListFactory}.
 *
 * The factory is deliberately simple – it always returns {@link Collections#emptyList()}.
 * The tests therefore focus on:
 * <ul>
 *   <li>Correct type and contents (empty, immutable).</li>
 *   <li>Independence from the supplied {@code Class}, {@code JsonObject} and {@code Resolver} arguments.</li>
 *   <li>Consistency – repeated invocations return the same singleton instance.</li>
 *   <li>Behaviour when {@code null} is supplied for any argument.</li>
 * </ul>
 *
 * Because {@link Resolver} is abstract we provide a minimal concrete subclass that satisfies the
 * abstract contract without performing any real work.
 */
public class EmptyListFactoryTest {

    /** Minimal concrete {@link Resolver} implementation for testing. */
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No‑op for test
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null; // No factory handling needed
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No‑op for test
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No‑op for test
        }

        @Override
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {
            // No‑op for test
        }
    }

    private final EmptyListFactory factory = new EmptyListFactory();
    private final Resolver dummyResolver = new DummyResolver();

    @Test
    public void testReturnsEmptyListRegardlessOfInput() {
        // Arrange different argument combinations
        Class<?>[] classes = { List.class, String.class, null };
        JsonObject[] jsonObjects = { new JsonObject(), null };
        Resolver[] resolvers = { dummyResolver, null };

        // Act & Assert
        for (Class<?> c : classes) {
            for (JsonObject jObj : jsonObjects) {
                for (Resolver r : resolvers) {
                    Object result = factory.newInstance(c, jObj, r);
                    assertNotNull("Result should never be null", result);
                    assertTrue("Result must be a List", result instanceof List);
                    List<?> list = (List<?>) result;
                    assertTrue("List must be empty", list.isEmpty());
                }
            }
        }
    }

    @Test
    public void testReturnedListIsImmutable() {
        Object result = factory.newInstance(List.class, new JsonObject(), dummyResolver);
        assertTrue(result instanceof List);
        List<?> list = (List<?>) result;

        // The list returned by Collections.emptyList() throws UnsupportedOperationException on any mutating operation.
        try {
            list.add("should fail");
            fail("Expected UnsupportedOperationException when adding to immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException when removing from immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testSingletonInstanceBehavior() {
        List<?> first = (List<?>) factory.newInstance(List.class, new JsonObject(), dummyResolver);
        List<?> second = (List<?>) factory.newInstance(String.class, null, null);
        List<?> third = (List<?>) factory.newInstance(null, new JsonObject(), dummyResolver);

        // Collections.emptyList() returns the same singleton instance.
        assertSame("All calls should return the same singleton instance", first, second);
        assertSame("All calls should return the same singleton instance", first, third);
    }

    @Test
    public void testFactoryIgnoresClassParameter() {
        List<?> listFromListClass = (List<?>) factory.newInstance(List.class, new JsonObject(), dummyResolver);
        List<?> listFromStringClass = (List<?>) factory.newInstance(String.class, new JsonObject(), dummyResolver);
        List<?> listFromNullClass = (List<?>) factory.newInstance(null, new JsonObject(), dummyResolver);

        assertSame(listFromListClass, listFromStringClass);
        assertSame(listFromListClass, listFromNullClass);
    }

    @Test
    public void testFactoryIgnoresJsonObjectParameter() {
        JsonObject json1 = new JsonObject();
        json1.put("key", "value");

        JsonObject json2 = new JsonObject();
        json2.put("another", 123);

        List<?> list1 = (List<?>) factory.newInstance(List.class, json1, dummyResolver);
        List<?> list2 = (List<?>) factory.newInstance(List.class, json2, dummyResolver);
        List<?> list3 = (List<?>) factory.newInstance(List.class, null, dummyResolver);

        assertSame(list1, list2);
        assertSame(list1, list3);
    }

    @Test
    public void testFactoryIgnoresResolverParameter() {
        Resolver resolver1 = dummyResolver;
        Resolver resolver2 = null;

        List<?> list1 = (List<?>) factory.newInstance(List.class, new JsonObject(), resolver1);
        List<?> list2 = (List<?>) factory.newInstance(List.class, new JsonObject(), resolver2);

        assertSame(list1, list2);
    }

    @Test
    public void testReturnedListSupportsReadOnlyOperations() {
        List<?> list = (List<?>) factory.newInstance(List.class, new JsonObject(), dummyResolver);

        // size, isEmpty, contains, iterator should behave as expected for an empty list.
        assertEquals("Size should be 0", 0, list.size());
        assertTrue("isEmpty should be true", list.isEmpty());
        assertFalse("contains should be false for any element", list.contains("anything"));

        // iterator should have no next element.
        assertFalse("Iterator should have no elements", list.iterator().hasNext());
    }

    @Test
    public void testReturnedListIsUnmodifiableViaListViewMethods() {
        List<?> list = (List<?>) factory.newInstance(List.class, new JsonObject(), dummyResolver);

        // Methods that attempt to modify via bulk operations must also fail.
        try {
            list.addAll(Collections.singleton("x"));
            fail("Expected UnsupportedOperationException for addAll");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            list.removeAll(Collections.singleton("x"));
            fail("Expected UnsupportedOperationException for removeAll");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            list.retainAll(Collections.singleton("x"));
            fail("Expected UnsupportedOperationException for retainAll");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            list.clear();
            fail("Expected UnsupportedOperationException for clear");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
