package com.cedarsoftware.io.factory;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptyListFactoryTest {

    /**
     * Verify that {@code newInstance} always returns {@link Collections#emptyList()}.
     * The method does not use any of its parameters, so passing {@code null}
     * (or any other value) must still produce the same result.
     */
    @Test
    public void testNewInstanceReturnsSingletonEmptyList() {
        EmptyListFactory factory = new EmptyListFactory();

        // first call
        Object result1 = factory.newInstance(String.class, null, null);
        assertTrue("Result must be a List", result1 instanceof List);
        List<?> list1 = (List<?>) result1;
        assertTrue("List must be empty", list1.isEmpty());

        // second call with different arguments
        JsonObject dummy = new JsonObject(); // any valid JsonObject; its state is irrelevant
        Object result2 = factory.newInstance(Integer.class, dummy, null);
        assertTrue("Result must be a List", result2 instanceof List);
        List<?> list2 = (List<?>) result2;
        assertTrue("List must be empty", list2.isEmpty());

        // The empty list returned by Collections.emptyList() is a singleton.
        // Therefore the two results must be the same reference.
        assertSame("Empty list instances must be the same (singleton)", list1, list2);
    }

    /**
     * Ensure that the list returned by {@code newInstance} is truly immutable.
     * Any attempt to modify it must throw {@link UnsupportedOperationException}.
     */
    @Test
    public void testReturnedListIsImmutable() {
        EmptyListFactory factory = new EmptyListFactory();
        @SuppressWarnings("unchecked")
        List<String> empty = (List<String>) factory.newInstance(Object.class, null, null);

        // size must be zero
        assertEquals("Empty list size must be 0", 0, empty.size());

        // Adding an element must fail
        try {
            empty.add("test");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Removing an element must fail (even though list is empty)
        try {
            empty.remove(0);
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Setting an element must fail
        try {
            empty.set(0, "test");
            fail("set() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    /**
     * Verify that passing a non‑null {@link Resolver} (even a concrete subclass)
     * does not affect the result.
     *
     * Because the library does not expose a concrete {@code Resolver},
     * we create a minimal anonymous subclass that fulfills the abstract contract
     * without performing any real work.
     */
    @Test
    public void testNewInstanceIgnoresResolver() {
        EmptyListFactory factory = new EmptyListFactory();

        // Minimal concrete Resolver implementation – all methods are no‑ops.
        Resolver dummyResolver = new Resolver(null, null, null) {
            @Override public void traverseFields(JsonObject jsonObj) {}
            @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
            @Override protected void traverseCollection(JsonObject jsonObj) {}
            @Override protected void traverseArray(JsonObject jsonObj) {}
            @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {}
        };

        JsonObject jsonObject = new JsonObject();
        Object result = factory.newInstance(List.class, jsonObject, dummyResolver);
        assertTrue("Result must be a List", result instanceof List);
        List<?> list = (List<?>) result;
        assertTrue("List must be empty", list.isEmpty());
        assertSame("Result must be the singleton empty list", Collections.emptyList(), list);
    }

    /**
     * The factory implements {@link com.cedarsoftware.io.JsonReader.ClassFactory},
     * which provides default methods for {@code isObjectFinal} and others.
     * This test checks that the default implementation behaves as expected
     * (i.e., does not throw) when invoked on an {@code EmptyListFactory}
     * instance.
     */
    @Test
    public void testDefaultInterfaceMethodsDoNotThrow() {
        EmptyListFactory factory = new EmptyListFactory();

        // The default methods are defined in the interface; they should be callable.
        // No specific contract is required, we just ensure they do not throw.
        assertFalse("isObjectFinal() default should return false", factory.isObjectFinal());

        // gatherRemainingValues has a default no‑op implementation; calling it should be safe.
        // We pass empty collections to satisfy the signature.
        factory.gatherRemainingValues(null, null, java.util.Collections.emptyList(), java.util.Collections.emptySet());
    }
}
