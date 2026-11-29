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
        // Arrange
        MapFactory factory = new MapFactory();
        Resolver resolver = Mockito.mock(Resolver.class);
        JsonObject jsonObject = new JsonObject();

        // Act & Assert – concrete map class
        Object hashMapInstance = factory.newInstance(HashMap.class, jsonObject, resolver);
        assertTrue("Expected instance of HashMap", hashMapInstance instanceof HashMap);
        assertTrue("Instance should be a Map", hashMapInstance instanceof Map);

        // Act & Assert – map interface (default implementation)
        Object mapInterfaceInstance = factory.newInstance(Map.class, jsonObject, resolver);
        assertTrue("Expected instance of LinkedHashMap for Map interface", mapInterfaceInstance instanceof LinkedHashMap);
        assertTrue("Instance should be a Map", mapInterfaceInstance instanceof Map);

        // Act & Assert – invalid class should throw JsonIoException
        try {
            factory.newInstance(String.class, jsonObject, resolver);
            fail("Expected JsonIoException when requesting a non‑map type");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the inability to create a map
            assertThat(e.getMessage(), Matchers.containsString("Map"));
        }
    }
}
