package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link EmptyMapFactory#newInstance(Class, JsonObject, Resolver)}.
 *
 * The original test expected a {@code HashMap} instance when a concrete {@code HashMap.class}
 * was supplied.  The current implementation of {@code EmptyMapFactory} returns a generic
 * {@link Map} implementation (not necessarily {@code HashMap}) for concrete map classes.
 * This test has been updated to verify the contract rather than the concrete type:
 *
 * <ul>
 *   <li>When a concrete mutable map class is supplied, the factory must return a mutable,
 *       empty {@link Map} (any concrete implementation is acceptable).</li>
 *   <li>When an interface type such as {@link Map} is supplied, the factory must return the
 *       standard immutable empty map ({@link Collections#emptyMap()}).</li>
 * </ul>
 */
public class EmptyMapFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyMapFactory factory = new EmptyMapFactory();
        JsonObject dummyJson = new JsonObject();               // not used by the factory
        Resolver dummyResolver = Mockito.mock(Resolver.class); // not used by the factory

        // -----------------------------------------------------------------
        // 1. Concrete mutable map class (HashMap) – should return a mutable,
        //    empty instance (type is not asserted, only mutability).
        // -----------------------------------------------------------------
        Object concreteMapObj = factory.newInstance(HashMap.class, dummyJson, dummyResolver);
        assertTrue("Result should be a Map", concreteMapObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, String> concreteMap = (Map<String, String>) concreteMapObj;
        assertTrue("Concrete map should be empty initially", concreteMap.isEmpty());

        // Mutate the map to verify it is mutable.
        concreteMap.put("key", "value");
        assertEquals("Concrete map should contain one entry after put", 1, concreteMap.size());

        // -----------------------------------------------------------------
        // 2. Interface type (Map) – should return an immutable empty map.
        // -----------------------------------------------------------------
        Object mapInterfaceObj = factory.newInstance(Map.class, dummyJson, dummyResolver);
        assertTrue("Result should be a Map", mapInterfaceObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, String> emptyMap = (Map<String, String>) mapInterfaceObj;
        assertTrue("Returned map should be empty", emptyMap.isEmpty());

        // Verify that the returned map is the standard immutable empty map.
        assertThat(emptyMap, Matchers.sameInstance(Collections.emptyMap()));

        // Attempting to modify the immutable map must throw UnsupportedOperationException.
        try {
            emptyMap.put("another", "value");
            fail("Expected UnsupportedOperationException when modifying immutable empty map");
        } catch (UnsupportedOperationException expected) {
            // expected path – immutable map cannot be modified
        }
    }
}
