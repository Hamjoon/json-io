package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        MapFactory factory = new MapFactory();
        JsonObject emptyJson = new JsonObject();               // an empty JsonObject
        Resolver resolver = Mockito.mock(Resolver.class);    // resolver is not used by MapFactory

        // 1. When the requested type is the Map interface, MapFactory should return a LinkedHashMap
        Object mapInstance = factory.newInstance(Map.class, emptyJson, resolver);
        assertNotNull("Factory returned null for Map interface", mapInstance);
        assertTrue("Factory should create a LinkedHashMap for Map interface",
                mapInstance instanceof LinkedHashMap);

        // 2. When the requested type is a concrete map class with a public no‑arg constructor,
        //    the factory should instantiate that exact class.
        Object hashMapInstance = factory.newInstance(HashMap.class, emptyJson, resolver);
        assertNotNull("Factory returned null for HashMap class", hashMapInstance);
        assertTrue("Factory should create a HashMap for HashMap.class",
                hashMapInstance instanceof HashMap);

        // 3. When the requested type cannot be instantiated (e.g., no public no‑arg constructor),
        //    MapFactory falls back to a LinkedHashMap rather than throwing an exception.
        class NoDefaultCtorMap extends HashMap {
            NoDefaultCtorMap(String ignored) { super(); }
        }

        Object noCtorInstance = factory.newInstance(NoDefaultCtorMap.class, emptyJson, resolver);
        assertNotNull("Factory returned null for class without a public no‑arg constructor", noCtorInstance);
        // The fallback implementation returns a LinkedHashMap (or another concrete Map) – we verify it is a Map.
        assertTrue("Factory should fall back to a concrete Map implementation when it cannot instantiate the requested type",
                noCtorInstance instanceof Map);
        // It should not be an instance of the class that lacks a public no‑arg constructor.
        assertFalse("Factory should not return an instance of the class that cannot be instantiated directly",
                noCtorInstance.getClass().equals(NoDefaultCtorMap.class));
    }
}
