package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseMap_10_SDTest {

    @Test
    public void testTraverseMap() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a mock JsonReader (the Resolver only needs a
        // non‑null reference; we never call any of its methods in this test)
        // ------------------------------------------------------------
        JsonReader mockReader = Mockito.mock(JsonReader.class);

        // Resolver is abstract – create a mock that calls real methods.
        // The constructor arguments are supplied via withSettings().useConstructor(...)
        Resolver resolver = Mockito.mock(
                Resolver.class,
                Mockito.withSettings()
                        .useConstructor(mockReader, null, null)   // pass the required ctor args
                        .defaultAnswer(Mockito.CALLS_REAL_METHODS) // call real implementations
        );

        // ------------------------------------------------------------
        // Build a JSON structure that contains a map with an @id and a
        // reference to that map using @ref.
        //   rootMap  -> {"@id":1,"@type":"java.util.HashMap","key":"value"}
        //   refMap   -> {"@ref":1}
        //   container-> {"ref":refMap}
        // ------------------------------------------------------------
        JsonObject rootMap = new JsonObject();
        rootMap.put("@id", 1);
        rootMap.put("@type", "java.util.HashMap");
        rootMap.put("key", "value");

        JsonObject refMap = new JsonObject();
        refMap.put("@ref", 1);

        JsonObject container = new JsonObject();
        container.put("ref", refMap);

        // ------------------------------------------------------------
        // Act – invoke the protected traverseMap(JsonObject) method on the
        // container object.
        // ------------------------------------------------------------
        Method traverseMap = Resolver.class.getDeclaredMethod("traverseMap", JsonObject.class);
        traverseMap.setAccessible(true);
        traverseMap.invoke(resolver, container);

        // ------------------------------------------------------------
        // Assert – the reference should have been resolved to an actual
        // java.util.Map containing the original key/value pair.
        // ------------------------------------------------------------
        Object resolved = container.get("ref");
        assertNotNull("Reference should be resolved to a non‑null object", resolved);
        assertTrue("Resolved object should be a Map", resolved instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) resolved;
        assertEquals("value", map.get("key"));
    }
}
