package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Type;

/**
 * Tests for {@link Resolver#toJavaObjects(JsonObject, Type)}.
 * The test covers the early‑exit paths:
 *   1. When the supplied JsonObject is {@code null}.
 *   2. When the JsonObject is already marked as finished and has a target object.
 *
 * The test uses reflection to set the internal state of {@code JsonObject}
 * because the production code accesses fields directly (e.g. {@code isFinished},
 * {@code target}) rather than via getters.
 */
public class Resolver_toJavaObjects_4_SBTest {

    @Test
    public void testToJavaObjects() throws Exception {
        // Resolver is abstract – create an anonymous concrete subclass for testing.
        Resolver resolver = new Resolver() {};

        // ------------------------------------------------------------
        // 1. Null root object should return null
        // ------------------------------------------------------------
        Object nullResult = resolver.toJavaObjects(null, Object.class);
        assertNull("toJavaObjects(null, …) must return null", nullResult);

        // ------------------------------------------------------------
        // 2. JsonObject that is already finished should return its target
        // ------------------------------------------------------------
        // Create a real JsonObject instance (the library supplies a public no‑arg ctor)
        JsonObject finishedJson = new JsonObject();

        // Use reflection to set the internal fields that the Resolver inspects.
        //   - isFinished : true
        //   - target     : the object we expect to be returned
        Field isFinishedField = JsonObject.class.getDeclaredField("isFinished");
        isFinishedField.setAccessible(true);
        isFinishedField.setBoolean(finishedJson, true);

        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        String expectedTarget = "resolved‑value";
        targetField.set(finishedJson, expectedTarget);

        // Call the method under test
        Object result = resolver.toJavaObjects(finishedJson, String.class);

        // Verify that the resolver returned the target that was stored in the JsonObject
        assertEquals("Resolver should return the pre‑existing target when JsonObject.isFinished is true",
                     expectedTarget, result);
    }
}
