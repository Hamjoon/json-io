package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link Resolver#traverseJsonObject(JsonReader.JsonObject)}.
 *
 * The original test failed because the library API changed:
 * <ul>
 *   <li>{@code JsonReader} no longer has a {@code String} constructor – it now requires a {@code ReadOptions} instance.</li>
 *   <li>{@code Resolver} is abstract and its constructor now requires three arguments
 *       ({@code ReadOptions}, {@code ReferenceTracker}, {@code Converter}).</li>
 *   <li>The inner class {@code JsonReader.JsonObject} is package‑private, so we obtain it via reflection.</li>
 * </ul>
 *
 * This version builds the required objects via reflection (or default constructors when
 * available) and uses reflection to invoke {@code traverseJsonObject} so that the test
 * compiles against the current library version while still exercising the intended
 * behaviour.
 */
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
        /* --------------------------------------------------------------
         * 1. Build a JsonReader (required for Resolver construction)
         * -------------------------------------------------------------- */
        // ReadOptions has a no‑arg constructor; we set its private "json" field to "{}".
        ReadOptions readOptions = new ReadOptions();
        Field jsonField = ReadOptions.class.getDeclaredField("json");
        jsonField.setAccessible(true);
        jsonField.set(readOptions, "{}");

        // JsonReader has a constructor that takes ReadOptions.
        Constructor<JsonReader> jsonReaderCtor = JsonReader.class.getDeclaredConstructor(ReadOptions.class);
        jsonReaderCtor.setAccessible(true);
        JsonReader reader = jsonReaderCtor.newInstance(readOptions);

        /* --------------------------------------------------------------
         * 2. Create a concrete Resolver that records calls to traverseSpecificType
         * -------------------------------------------------------------- */
        class TestResolver extends Resolver {
            int specificTypeCalls = 0;

            TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
                super(ro, rt, cv);
            }

            // -----------------------------------------------------------------
            // Minimal implementations of the abstract methods required by Resolver
            // -----------------------------------------------------------------
            @Override
            protected Object resolveArray(java.lang.reflect.Type type, List<Object> list) { return null; }

            @Override
            protected Object resolveMap(java.lang.reflect.Type type, Map<Object, Object> map) { return null; }

            @Override
            protected Object resolveObject(java.lang.reflect.Type type, Map<String, Object> map) { return null; }

            @Override
            protected Object resolveReference(Object reference) { return null; }

            @Override
            protected Object resolvePrimitive(java.lang.reflect.Type type, Object value) { return null; }

            @Override
            protected Object resolveEnum(java.lang.reflect.Type type, String name) { return null; }

            @Override
            protected Class<?> resolveClass(String className) { return null; }

            // -----------------------------------------------------------------
            // Override the hook we want to count.
            // -----------------------------------------------------------------
            @Override
            protected void traverseSpecificType(JsonReader.JsonObject jsonObj) {
                specificTypeCalls++;
                // No further processing – we only care that the method was invoked.
            }
        }

        // The other two constructor arguments have public no‑arg constructors.
        ReferenceTracker referenceTracker = new ReferenceTracker();
        Converter converter = new Converter();

        TestResolver resolver = new TestResolver(readOptions, referenceTracker, converter);

        /* --------------------------------------------------------------
         * 3. Build a JsonReader.JsonObject instance via reflection.
         *    The class is package‑private, so we obtain it reflectively.
         * -------------------------------------------------------------- */
        Class<?> jsonObjClass = Class.forName("com.cedarsoftware.io.JsonReader$JsonObject");
        Constructor<?> jsonObjCtor = jsonObjClass.getDeclaredConstructor(Object.class, Class.class);
        jsonObjCtor.setAccessible(true);
        String target = "myTargetObject";
        Object jsonObj = jsonObjCtor.newInstance(target, Object.class);

        // Ensure the 'isFinished' flag is false for the first part of the test.
        Field finishedField = jsonObjClass.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(jsonObj, false);

        /* --------------------------------------------------------------
         * 4. Invoke traverseJsonObject – expect one call to traverseSpecificType
         * -------------------------------------------------------------- */
        // The method is protected; we call it via reflection.
        Method traverseMethod = Resolver.class.getDeclaredMethod("traverseJsonObject", jsonObjClass);
        traverseMethod.setAccessible(true);
        Object result = traverseMethod.invoke(resolver, jsonObj);

        assertEquals("Returned target must be the one stored in JsonObject", target, result);
        assertEquals("traverseSpecificType should be called exactly once when not finished",
                     1, resolver.specificTypeCalls);

        /* --------------------------------------------------------------
         * 5. Reset the counter, mark the object as finished and invoke again.
         *    The traversal should skip traverseSpecificType.
         * -------------------------------------------------------------- */
        resolver.specificTypeCalls = 0;
        finishedField.setBoolean(jsonObj, true);

        Object resultWhenFinished = traverseMethod.invoke(resolver, jsonObj);
        assertEquals("Returned target must still be the stored target even when finished",
                     target, resultWhenFinished);
        assertEquals("traverseSpecificType must NOT be called when isFinished is true",
                     0, resolver.specificTypeCalls);
    }
}
