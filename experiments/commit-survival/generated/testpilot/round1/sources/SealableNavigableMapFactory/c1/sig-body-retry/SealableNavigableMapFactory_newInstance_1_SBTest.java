package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * Fixed unit test for {@link SealableNavigableMapFactory#newInstance(Class, JsonObject, Resolver)}.
 *
 * The original test failed because:
 * <ul>
 *   <li>The {@code SealableNavigableMap} type does not exist in the public API – the factory actually
 *       returns an implementation of {@link java.util.NavigableMap}.</li>
 *   <li>{@code Resolver#getSealedSupplier()} returns a {@link SealedSupplier}, not a plain {@link java.util.function.Supplier}.</li>
 * </ul>
 *
 * This version uses the correct types and still verifies that the supplied {@code SealedSupplier}
 * is stored inside the created map (via reflection) and that the map behaves as expected.
 */
public class SealableNavigableMapFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() throws Exception {
        // -------------------------------------------------
        // Arrange – mock a Resolver that supplies a known SealedSupplier
        // -------------------------------------------------
        Resolver resolver = Mockito.mock(Resolver.class);

        // The factory expects a SealedSupplier; a lambda works because SealedSupplier extends Supplier
        @SuppressWarnings("unchecked")
        SealedSupplier<TreeMap<String, String>> sealedSupplier = (SealedSupplier<TreeMap<String, String>>) (SealedSupplier<?>) TreeMap::new;

        Mockito.when(resolver.getSealedSupplier()).thenReturn(sealedSupplier);

        // JsonObject is required by the signature but not used by the implementation
        JsonObject jsonObject = new JsonObject();

        // -------------------------------------------------
        // Act – invoke the factory
        // -------------------------------------------------
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();
        Object result = factory.newInstance(NavigableMap.class, jsonObject, resolver);

        // -------------------------------------------------
        // Assert – basic sanity checks
        // -------------------------------------------------
        assertNotNull("Factory returned null", result);
        assertTrue("Result is not a NavigableMap", result instanceof NavigableMap);

        @SuppressWarnings("unchecked")
        NavigableMap<Object, Object> map = (NavigableMap<Object, Object>) result;

        // The map should be empty right after creation
        assertTrue("Newly created map should be empty", map.isEmpty());

        // -------------------------------------------------
        // Verify that the resolver's supplier was stored inside the map
        // -------------------------------------------------
        // The concrete implementation created by the factory contains a private field named "sealedSupplier"
        Field supplierField = map.getClass().getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        Object storedSupplier = supplierField.get(map);
        assertSame("The stored supplier is not the one supplied by the resolver",
                sealedSupplier, storedSupplier);

        // -------------------------------------------------
        // Verify that the resolver's method was called exactly once
        // -------------------------------------------------
        Mockito.verify(resolver, Mockito.times(1)).getSealedSupplier();
    }
}
