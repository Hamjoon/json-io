package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_SBDTest {

    @Test
    public void testToJavaObjects() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that a null JsonObject returns null
        // -----------------------------------------------------------------
        // Resolver is abstract – create a mock that calls real methods.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);
        assertNull("toJavaObjects(null, …) must return null", resolver.toJavaObjects(null, String.class));

        // -----------------------------------------------------------------
        // 2. Verify normal conversion path (no reference, not finished)
        // -----------------------------------------------------------------
        // Create a real JsonObject instance (the library's class) and set its
        // internal state via reflection so that the Resolver sees it as a fresh
        // object that needs to be traversed.
        JsonObject json = new JsonObject();

        // isReference = false
        Field refFlag = JsonObject.class.getDeclaredField("isReference");
        refFlag.setAccessible(true);
        refFlag.setBoolean(json, false);

        // isFinished = false
        Field finishedFlag = JsonObject.class.getDeclaredField("isFinished");
        finishedFlag.setAccessible(true);
        finishedFlag.setBoolean(json, false);

        // target = null (no pre‑created instance)
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(json, null);

        // type = null (no hint in JSON)
        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(json, null);

        // Stub Resolver's internal helpers:
        //   - getReferences() returns an empty map (no references to resolve)
        //   - createInstance(JsonObject) returns a dummy object
        //   - traverseJsonObject(JsonObject) returns a sentinel value we can assert
        Mockito.doReturn(new HashMap<String, JsonObject>()).when(resolver).getReferences();
        Object dummyInstance = new Object();
        Mockito.doReturn(dummyInstance).when(resolver).createInstance(Mockito.any(JsonObject.class));
        String traversalResult = "TRAVERSED";
        Mockito.doReturn(traversalResult).when(resolver).traverseJsonObject(Mockito.any(JsonObject.class));

        // Call the method under test
        Type rootType = String.class; // any non‑null type works for the test
        Object result = resolver.toJavaObjects(json, rootType);

        // Verify that the traversal result is returned
        assertEquals("Resolver should return the value from traverseJsonObject()", traversalResult, result);

        // Verify that the JsonObject's hint type was set to the supplied root type
        assertEquals("JsonObject hint type must be set to the supplied root type",
                rootType, typeField.get(json));

        // Verify that createInstance was invoked (our dummy instance is not used directly,
        // but the call must happen before traversal)
        Mockito.verify(resolver, Mockito.times(1)).createInstance(json);
        Mockito.verify(resolver, Mockito.times(1)).traverseJsonObject(json);
    }
}
