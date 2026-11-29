package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_SBTest {

    /**
     * Tests that {@link Resolver#traverseJsonObject(JsonReader.JsonObject)} correctly
     * pushes the root object, invokes {@code traverseSpecificType} exactly once when the
     * object is not finished, and returns the target stored in the {@code JsonObject}.
     * It also verifies that when {@code isFinished} is true the traversal short‑circuits
     * and {@code traverseSpecificType} is not called.
     */
    @Test
    public void testTraverseJsonObject() throws Exception {
        // --------------------------------------------------------------------
        // 1. Build a JsonReader (required for Resolver construction)
        // --------------------------------------------------------------------
        JsonReader reader = new JsonReader("{}"); // empty JSON – we never actually read it

        // --------------------------------------------------------------------
        // 2. Create a concrete Resolver that records calls to traverseSpecificType
        // --------------------------------------------------------------------
        class TestResolver extends Resolver {
            int specificTypeCalls = 0;

            TestResolver(JsonReader r) {
                super(r);
            }

            @Override
            protected void traverseSpecificType(JsonReader.JsonObject jsonObj) {
                specificTypeCalls++;
                // No further processing – we only care that the method was invoked.
            }
        }

        TestResolver resolver = new TestResolver(reader);

        // --------------------------------------------------------------------
        // 3. Build a JsonReader.JsonObject instance via reflection.
        //    The constructor in the library is package‑private:
        //        JsonObject(Object target, Class<?> type)
        // --------------------------------------------------------------------
        Class<?> jsonObjClass = JsonReader.JsonObject.class;
        Constructor<?> ctor = jsonObjClass.getDeclaredConstructor(Object.class, Class.class);
        ctor.setAccessible(true);
        String target = "myTargetObject";
        Object jsonObj = ctor.newInstance(target, Object.class);

        // Ensure the 'isFinished' flag is false for the first part of the test.
        Field finishedField = jsonObjClass.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(jsonObj, false);

        // --------------------------------------------------------------------
        // 4. Invoke traverseJsonObject – expect one call to traverseSpecificType
        // --------------------------------------------------------------------
        Object result = resolver.traverseJsonObject(jsonObj);
        assertEquals("Returned target must be the one stored in JsonObject", target, result);
        assertEquals("traverseSpecificType should be called exactly once when not finished", 1, resolver.specificTypeCalls);

        // --------------------------------------------------------------------
        // 5. Reset the counter, mark the object as finished and invoke again.
        //    The traversal should skip traverseSpecificType.
        // --------------------------------------------------------------------
        resolver.specificTypeCalls = 0;
        finishedField.setBoolean(jsonObj, true);

        Object resultWhenFinished = resolver.traverseJsonObject(jsonObj);
        assertEquals("Returned target must still be the stored target even when finished", target, resultWhenFinished);
        assertEquals("traverseSpecificType must NOT be called when isFinished is true", 0, resolver.specificTypeCalls);
    }
}
