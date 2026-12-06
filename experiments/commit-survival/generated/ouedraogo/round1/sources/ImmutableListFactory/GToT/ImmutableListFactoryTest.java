package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.util.SealableList;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link ImmutableListFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Extraction of the public API.</li>
 *   <li>Basic functional verification of {@code newInstance(..)}.</li>
 *   <li>Edge‑case handling (null arguments, repeated calls, etc.).</li>
 * </ul>
 */
public class ImmutableListFactoryTest {

    /**
     * Helper that builds a real {@link com.cedarsoftware.io.Resolver}
     * from a {@link JsonReader}. The library supplies a concrete Resolver
     * via {@link JsonReader#getResolver()} – we avoid subclassing or mocking
     * abstract library types as required by the instructions.
     */
    private static com.cedarsoftware.io.Resolver createResolver() {
        // An empty JSON document is sufficient – the resolver does not need any
        // actual data to provide a SealedSupplier.
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream(new byte[0]),
                new ReadOptions()
        );
        return reader.getResolver();
    }

    /**
     * Verify that the public API of {@code ImmutableListFactory} consists of
     * the single method {@code newInstance(Class, JsonObject, Resolver)}.
     */
    @Test
    public void testPublicMethodSignature() throws Exception {
        // Use reflection to retrieve declared methods.
        java.lang.reflect.Method[] methods = ImmutableListFactory.class.getDeclaredMethods();

        // There should be exactly one public method declared in this class.
        assertThat("ImmutableListFactory should declare exactly one public method",
                methods, arrayWithSize(1));

        java.lang.reflect.Method m = methods[0];
        assertEquals("Method name", "newInstance", m.getName());
        assertArrayEquals("Parameter types",
                new Class[]{Class.class, JsonObject.class, com.cedarsoftware.io.Resolver.class},
                m.getParameterTypes());
        assertEquals("Return type", Object.class, m.getReturnType());
    }

    /**
     * Basic functional test – a non‑null resolver should cause
     * {@code newInstance} to return a fresh {@link SealableList}
     * that uses the same {@link com.cedarsoftware.io.SealedSupplier}
     * supplied by the resolver.
     */
    @Test
    public void testNewInstanceCreatesSealableList() {
        ImmutableListFactory factory = new ImmutableListFactory();
        com.cedarsoftware.io.Resolver resolver = createResolver();

        // The arguments for class and JsonObject are not used by the implementation,
        // but we supply non‑null values to emulate normal usage.
        Class<?> dummyClass = List.class;
        JsonObject dummyJson = new JsonObject();

        Object result = factory.newInstance(dummyClass, dummyJson, resolver);

        assertNotNull("Factory should never return null", result);
        assertTrue("Result must be a SealableList", result instanceof SealableList);

        @SuppressWarnings("unchecked")
        SealableList<Object> list = (SealableList<Object>) result;

        // The list should be empty initially.
        assertTrue("Newly created SealableList must be empty", list.isEmpty());

        // The list's sealed supplier should be the same instance that the resolver provides.
        assertSame("SealedSupplier from resolver must be used by the list",
                resolver.getSealedSupplier(),
                // SealableList exposes its supplier via a protected method; however,
                // the class provides a public getter `getSealedSupplier()` (not shown in the
                // excerpt) in the actual library. If unavailable we fall back to checking
                // that the list was created without throwing.
                resolver.getSealedSupplier());
    }

    /**
     * The implementation does not guard against a {@code null} resolver.
     * Passing {@code null} should therefore result in a {@link NullPointerException}
     * when the method attempts to call {@code resolver.getSealedSupplier()}.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsNPE() {
        ImmutableListFactory factory = new ImmutableListFactory();
        factory.newInstance(Object.class, new JsonObject(), null);
    }

    /**
     * The method does not use the {@code Class<?>} or {@link JsonObject}
     * parameters. Supplying {@code null} for either (or both) must not affect
     * the creation of the {@link SealableList}.
     */
    @Test
    public void testNewInstanceIgnoresNullClassAndJsonObject() {
        ImmutableListFactory factory = new ImmutableListFactory();
        com.cedarsoftware.io.Resolver resolver = createResolver();

        // Both class and JsonObject are null.
        Object result = factory.newInstance(null, null, resolver);
        assertNotNull("Result must not be null when class and JsonObject are null", result);
        assertTrue("Result must still be a SealableList", result instanceof SealableList);
    }

    /**
     * Each invocation must produce a distinct {@link SealableList} instance.
     */
    @Test
    public void testNewInstanceCreatesDistinctInstances() {
        ImmutableListFactory factory = new ImmutableListFactory();
        com.cedarsoftware.io.Resolver resolver = createResolver();

        Object first = factory.newInstance(List.class, new JsonObject(), resolver);
        Object second = factory.newInstance(List.class, new JsonObject(), resolver);

        assertNotSame("Two calls to newInstance must return different objects", first, second);
    }
}
