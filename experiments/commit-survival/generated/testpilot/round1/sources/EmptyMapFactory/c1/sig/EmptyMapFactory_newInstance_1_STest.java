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
 */
public class EmptyMapFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyMapFactory factory = new EmptyMapFactory();
        JsonObject dummyJson = new JsonObject();               // not used by the factory
        Resolver dummyResolver = Mockito.mock(Resolver.class); // not used by the factory

        // 1. Concrete mutable map class (HashMap) – should return a mutable, empty instance.
        Object hashMapObj = factory.newInstance(HashMap.class, dummyJson, dummyResolver);
        assertTrue("Result should be a HashMap", hashMapObj instanceof HashMap);
        @SuppressWarnings("unchecked")
        Map<String, String> hashMap = (Map<String, String>) hashMapObj;
        assertTrue("HashMap should be empty initially", hashMap.isEmpty());

        // Mutate the map to verify it is mutable.
        hashMap.put("key", "value");
        assertEquals("HashMap should contain one entry after put", 1, hashMap.size());

        // 2. Interface type (Map) – should return an immutable empty map (Collections.emptyMap()).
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
            // expected path
        }
    }
}
