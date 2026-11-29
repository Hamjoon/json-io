package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseMap_11_STest {

    @Test
    public void testTraverseMap() throws Exception {
        // ------------------------------------------------------------
        // 1) Create a Resolver instance via reflection.
        //    Resolver does not have a no‑arg constructor; it expects a JsonReader.
        // ------------------------------------------------------------
        Constructor<Resolver> ctor = Resolver.class.getDeclaredConstructor(JsonReader.class);
        ctor.setAccessible(true);
        JsonReader dummyReader = new JsonReader(new StringReader("{}"));
        Resolver resolver = ctor.newInstance(dummyReader);

        // ------------------------------------------------------------
        // 2) Prepare the internal 'objects' map that Resolver uses for $ref resolution
        // ------------------------------------------------------------
        Map<Integer, Object> objects = new HashMap<>();
        objects.put(1, "RESOLVED_VALUE");                     // the value we expect to be injected
        Field objectsField = Resolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        objectsField.set(resolver, objects);

        // ------------------------------------------------------------
        // 3) Build a JsonObject graph that contains a $ref entry
        // ------------------------------------------------------------
        JsonObject childRef = new JsonObject();
        childRef.put("$ref", 1);                              // reference to id 1

        JsonObject root = new JsonObject();
        root.put("simple", "value");                         // a normal entry
        root.put("refChild", childRef);                      // the entry that should be resolved

        // ------------------------------------------------------------
        // 4) Invoke the protected traverseMap(JsonObject) method via reflection
        // ------------------------------------------------------------
        Method traverseMap = Resolver.class.getDeclaredMethod("traverseMap", JsonObject.class);
        traverseMap.setAccessible(true);
        traverseMap.invoke(resolver, root);

        // ------------------------------------------------------------
        // 5) Verify that the $ref entry has been replaced with the resolved object
        // ------------------------------------------------------------
        assertEquals("value", root.get("simple"));           // unchanged
        assertEquals("RESOLVED_VALUE", root.get("refChild")); // reference resolved
    }
}
