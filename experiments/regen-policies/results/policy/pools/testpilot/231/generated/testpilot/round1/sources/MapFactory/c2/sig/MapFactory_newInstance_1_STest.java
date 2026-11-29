package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link MapFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class MapFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – a dummy JsonObject (contents are irrelevant for newInstance)
        JsonObject dummyJson = new JsonObject();
        // Arrange – a mock Resolver (also irrelevant for the creation logic)
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // 1. Concrete map class – HashMap
        Object hashMapInstance = new MapFactory().newInstance(HashMap.class, dummyJson, mockResolver);
        assertNotNull("HashMap instance should not be null", hashMapInstance);
        assertTrue("Instance should be of type HashMap", hashMapInstance instanceof HashMap);
        // Verify that the returned map is empty (new instance)
        assertTrue(((Map<?, ?>) hashMapInstance).isEmpty());

        // 2. Interface type – Map
        Object mapInterfaceInstance = new MapFactory().newInstance(Map.class, dummyJson, mockResolver);
        assertNotNull("Map interface instance should not be null", mapInterfaceInstance);
        // The factory chooses a concrete implementation; LinkedHashMap is the typical default.
        assertTrue("Instance should be a Map", mapInterfaceInstance instanceof Map);
        // Verify that the concrete class is a known mutable map implementation
        assertThat(mapInterfaceInstance.getClass().getSimpleName(),
                Matchers.anyOf(Matchers.equalTo("LinkedHashMap"),
                               Matchers.equalTo("HashMap"),
                               Matchers.equalTo("TreeMap")));

        // 3. Non‑map class – should throw JsonIoException
        try {
            new MapFactory().newInstance(String.class, dummyJson, mockResolver);
            fail("Expected JsonIoException when creating instance for non‑map class");
        } catch (JsonIoException e) {
            // Expected path – verify message contains the offending class name
            assertThat(e.getMessage(), Matchers.containsString("String"));
        }
    }
}
