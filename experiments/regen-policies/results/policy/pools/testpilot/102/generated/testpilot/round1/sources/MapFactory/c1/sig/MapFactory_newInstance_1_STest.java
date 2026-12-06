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
        JsonObject emptyJson = new JsonObject();               // an empty JsonObject
        Resolver resolver = Mockito.mock(Resolver.class);     // resolver is not used for these cases

        // 1. Concrete map class – should return an instance of that class
        Object hashMapInstance = factory.newInstance(HashMap.class, emptyJson, resolver);
        assertTrue("Expected instance of HashMap", hashMapInstance instanceof HashMap);

        // 2. Map interface – should return a concrete, ordered map (LinkedHashMap)
        Object mapInterfaceInstance = factory.newInstance(Map.class, emptyJson, resolver);
        assertTrue("Expected instance of LinkedHashMap for Map interface", mapInterfaceInstance instanceof LinkedHashMap);

        // 3. Non‑map class – should throw JsonIoException
        try {
            factory.newInstance(String.class, emptyJson, resolver);
            fail("Expected JsonIoException when creating a non‑map type");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions MapFactory (implementation‑specific hint)
            assertThat(e.getMessage(), Matchers.containsString("MapFactory"));
        }
    }
}
