package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapFactory_newInstance_1_STest {

    // A map implementation that deliberately lacks a no‑arg constructor.
    public static class NoDefaultConstructorMap extends HashMap<String, String> {
        public NoDefaultConstructorMap(String ignored) {
            super();
        }
    }

    @Test
    public void testNewInstance() {
        // Arrange
        Resolver resolver = Mockito.mock(Resolver.class);
        JsonObject jObj = new JsonObject();
        MapFactory factory = new MapFactory();

        // Act & Assert – concrete map class
        Object hashMap = factory.newInstance(HashMap.class, jObj, resolver);
        assertTrue("Expected a HashMap instance", hashMap instanceof HashMap);

        // Act & Assert – map interface (should default to LinkedHashMap)
        Object mapInterface = factory.newInstance(Map.class, jObj, resolver);
        assertTrue("Expected a LinkedHashMap for Map interface", mapInterface instanceof LinkedHashMap);

        // Act & Assert – abstract map class (should also default to LinkedHashMap)
        Object abstractMap = factory.newInstance(AbstractMap.class, jObj, resolver);
        assertTrue("Expected a LinkedHashMap for AbstractMap", abstractMap instanceof LinkedHashMap);

        // Act & Assert – class without a no‑arg constructor should throw JsonIoException
        try {
            factory.newInstance(NoDefaultConstructorMap.class, jObj, resolver);
            fail("Expected JsonIoException because the map class lacks a no‑arg constructor");
        } catch (JsonIoException e) {
            // Expected exception – verify the message mentions the inability to instantiate
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("cannot instantiate"));
        }
    }
}
