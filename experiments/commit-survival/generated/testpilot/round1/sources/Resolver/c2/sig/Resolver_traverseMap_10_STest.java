package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseMap_10_STest {

    @Test
    public void testTraverseMap() throws Exception {
        // Prepare the id‑map that Resolver will use for $ref resolution
        Map<String, Object> idMap = new HashMap<>();
        idMap.put("1", "resolvedValue");

        // Construct a Resolver instance – all other maps can be empty
        Resolver resolver = new Resolver(
                null,                     // JsonReader (not needed for this test)
                idMap,                    // idMap
                new HashMap<>(),          // refMap
                new HashMap<>(),          // typeMap
                new HashMap<>(),          // classMap
                new HashMap<>(),          // objectMap
                new HashMap<>(),          // arrayMap
                new HashMap<>(),          // collectionMap
                new HashMap<>(),          // mapMap
                new HashMap<>(),          // enumMap
                new HashMap<>(),          // primitiveMap
                new HashMap<>(),          // stringMap
                new HashMap<>(),          // dateMap
                new HashMap<>(),          // bigDecimalMap
                new HashMap<>(),          // bigIntegerMap
                new HashMap<>(),          // byteArrayMap
                new HashMap<>(),          // charArrayMap
                new HashMap<>(),          // shortArrayMap
                new HashMap<>(),          // intArrayMap
                new HashMap<>(),          // longArrayMap
                new HashMap<>(),          // floatArrayMap
                new HashMap<>(),          // doubleArrayMap
                new HashMap<>(),          // booleanArrayMap
                new HashMap<>(),          // objectArrayMap
                new HashMap<>(),          // classArrayMap
                new HashMap<>(),          // unknownMap
                new HashMap<>(),          // missingFieldHandlerMap
                new HashMap<>(),          // injectorMap
                new HashMap<>()           // otherMap
        ) {};

        // Build a JsonObject that contains a $ref entry
        JsonObject jsonMap = new JsonObject();
        jsonMap.put("plain", "plainValue");

        JsonObject refObject = new JsonObject();
        refObject.put("$ref", "1");          // should resolve to "resolvedValue"
        jsonMap.put("refKey", refObject);

        // Invoke the protected method via reflection
        Method traverseMap = Resolver.class.getDeclaredMethod("traverseMap", JsonObject.class);
        traverseMap.setAccessible(true);
        traverseMap.invoke(resolver, jsonMap);

        // Verify that the $ref entry has been replaced with the resolved object
        assertEquals("plainValue", jsonMap.get("plain"));
        assertEquals("resolvedValue", jsonMap.get("refKey"));
    }
}
