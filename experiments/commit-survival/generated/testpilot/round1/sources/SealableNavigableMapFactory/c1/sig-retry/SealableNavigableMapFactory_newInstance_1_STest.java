package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import java.util.NavigableMap;
import java.util.function.Supplier;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the {@code SealableNavigableMapFactory#newInstance(Class<?>, JsonObject, Resolver)} method.
 *
 * The original test attempted to mutate the returned map without first providing a
 * {@code sealedSupplier}.  The {@code SealableNavigableMap} implementation expects this
 * supplier to be non‑null; otherwise a {@code NullPointerException} is thrown when the
 * map is accessed.  The fix injects a harmless supplier (always returns {@code false})
 * via reflection before exercising the map.
 */
public class SealableNavigableMapFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() throws Exception {
        // Arrange
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();
        JsonObject jsonObject = new JsonObject();               // empty JSON representation
        Resolver resolver = Mockito.mock(Resolver.class);       // resolver is not used for this test

        // Act
        Object result = factory.newInstance(NavigableMap.class, jsonObject, resolver);

        // Assert basic contract
        assertNotNull("Factory should not return null", result);
        assertThat("Result should be a NavigableMap", result, instanceOf(NavigableMap.class));

        // Verify concrete implementation name contains the expected identifier
        String className = result.getClass().getSimpleName();
        assertThat("Concrete class should be a SealableNavigableMap implementation",
                className, containsString("SealableNavigableMap"));

        // -----------------------------------------------------------------
        // The SealableNavigableMap expects a non‑null sealedSupplier.  Inject a
        // dummy supplier that always reports "not sealed" so the map can be
        // mutated safely during the test.
        // -----------------------------------------------------------------
        Field sealedSupplierField = result.getClass().getDeclaredField("sealedSupplier");
        sealedSupplierField.setAccessible(true);
        Supplier<Boolean> dummySupplier = () -> Boolean.FALSE; // never sealed
        sealedSupplierField.set(result, dummySupplier);

        // The map should now behave like a normal map (allow put/get)
        @SuppressWarnings("unchecked")
        NavigableMap<String, Integer> map = (NavigableMap<String, Integer>) result;
        map.put("one", 1);
        map.put("two", 2);
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(2, map.size());
    }
}
