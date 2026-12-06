package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableNavigableMap;
import com.cedarsoftware.io.ReadOptions;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;

/**
 * Test suite for {@link SealableNavigableMapFactory}.
 *
 * Public methods extracted from {@code SealableNavigableMapFactory}:
 * <ul>
 *   <li>{@code public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)}</li>
 * </ul>
 *
 * The tests cover:
 * <ul>
 *   <li>basic successful creation of a {@link SealableNavigableMap}</li>
 *   <li>verification that the returned map is empty on construction</li>
 *   <li>verification that the map holds the same {@code SealedSupplier} supplied by the {@link Resolver}</li>
 *   <li>behaviour when {@code null} arguments are supplied (edge‑cases)</li>
 * </ul>
 */
public class SealableNavigableMapFactoryTest {

    /**
     * Helper method that creates a minimal {@link JsonReader} in order to obtain a concrete {@link Resolver}
     * instance.  The JSON payload is empty (an empty object) because the resolver itself does not need
     * to read any data for these tests.
     */
    private static Resolver createResolver() {
        // An empty JSON object "{}" is sufficient; the resolver will be created by JsonReader.
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream("{}".getBytes()),
                new ReadOptions()
        );
        return reader.getResolver();
    }

    /**
     * Basic test that {@code newInstance} returns a non‑null {@link SealableNavigableMap},
     * that the map is initially empty, and that the internal sealed supplier is the same
     * instance returned by the supplied {@link Resolver}.
     */
    @Test
    public void testNewInstanceCreatesSealableNavigableMap() throws Exception {
        Resolver resolver = createResolver();
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        // The JsonObject argument is not used by the implementation, but we pass a non‑null instance.
        JsonObject dummyJsonObject = new JsonObject();

        Object result = factory.newInstance(SealableNavigableMap.class, dummyJsonObject, resolver);

        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableNavigableMap",
                result instanceof SealableNavigableMap);

        @SuppressWarnings("unchecked")
        SealableNavigableMap<Object, Object> map = (SealableNavigableMap<Object, Object>) result;

        // Newly created map must be empty.
        assertTrue("Newly created map must be empty", map.isEmpty());

        // Verify that the sealed supplier inside the map is exactly the one provided by the resolver.
        // The sealed supplier field is private; we access it via reflection.
        Field supplierField = map.getClass().getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        Object internalSupplier = supplierField.get(map);

        assertSame("The sealed supplier inside the map must be the same instance supplied by the resolver",
                resolver.getSealedSupplier(),
                internalSupplier);
    }

    /**
     * Edge‑case: passing {@code null} for the {@code Resolver} argument.
     * The implementation dereferences the resolver immediately, so a {@link NullPointerException}
     * is expected.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsNPE() {
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();
        factory.newInstance(SealableNavigableMap.class, new JsonObject(), null);
    }

    /**
     * Edge‑case: passing {@code null} for the {@code Class<?>} argument.
     * The method does not use this parameter, therefore it should behave like a normal call.
     */
    @Test
    public void testNewInstanceWithNullClassParam() {
        Resolver resolver = createResolver();
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        Object result = factory.newInstance(null, new JsonObject(), resolver);

        assertNotNull("Result should not be null even when class parameter is null", result);
        assertTrue("Result should still be a SealableNavigableMap", result instanceof SealableNavigableMap);
    }

    /**
     * Edge‑case: passing {@code null} for the {@code JsonObject} argument.
     * The implementation never touches this argument, so the call should succeed.
     */
    @Test
    public void testNewInstanceWithNullJsonObject() {
        Resolver resolver = createResolver();
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        Object result = factory.newInstance(SealableNavigableMap.class, null, resolver);

        assertNotNull("Result should not be null even when JsonObject is null", result);
        assertTrue("Result should still be a SealableNavigableMap", result instanceof SealableNavigableMap);
    }

    /**
     * Edge‑case: supplying a {@link Resolver} whose {@code getSealedSupplier()} returns {@code null}.
     * This situation is not expected by the production code, but the test verifies that the
     * factory propagates the {@code null} without throwing an unexpected exception.
     *
     * Because {@code Resolver} is abstract and we cannot subclass library classes per the
     * instructions, we obtain a concrete resolver from {@link JsonReader} and then replace
     * its internal sealed supplier via reflection for the purpose of this test.
     */
    @Test
    public void testNewInstanceWithResolverReturningNullSupplier() throws Exception {
        Resolver resolver = createResolver();

        // Replace the internal sealed supplier with null via reflection.
        Field supplierField = resolver.getClass().getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        supplierField.set(resolver, null);

        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        // The factory should still create a SealableNavigableMap; its internal supplier will be null.
        Object result = factory.newInstance(SealableNavigableMap.class, new JsonObject(), resolver);

        assertNotNull("Factory should still return a map even when resolver's supplier is null", result);
        assertTrue("Result must be a SealableNavigableMap", result instanceof SealableNavigableMap);

        // Verify that the internal supplier is indeed null.
        Field mapSupplierField = ((SealableNavigableMap<?, ?>) result).getClass()
                .getDeclaredField("sealedSupplier");
        mapSupplierField.setAccessible(true);
        Object internalSupplier = mapSupplierField.get(result);
        assertNull("Internal sealed supplier should be null as set on the resolver", internalSupplier);
    }
}
