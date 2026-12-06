package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link ObjectResolver#resolveArray(Type, List)}.
 * <p>
 * The original test failed because {@code ObjectResolver} does not have a no‑arg constructor.
 * It requires {@code ReadOptions}, {@code ReferenceTracker} and {@code Converter} instances.
 * This version supplies those dependencies via a simple subclass that forwards the call to the
 * protected method.
 * </p>
 */
public class ObjectResolver_resolveArray_7_SBTest {

    /**
     * Subclass that makes the protected {@code resolveArray} method visible for testing.
     * It supplies the required constructor arguments to {@link ObjectResolver}.
     */
    private static class TestResolver extends ObjectResolver {
        TestResolver() {
            super(
                // ReadOptions – use the default options
                new ReadOptionsBuilder().build(),
                // ReferenceTracker – a fresh instance is sufficient for this test
                new ReferenceTracker(),
                // Converter – the default converter works for primitive and simple types
                new Converter()
            );
        }

        @Override
        public Object resolveArray(Type suggestedType, List<Object> list) {
            return super.resolveArray(suggestedType, list);
        }
    }

    @Test
    public void testResolveArray() {
        TestResolver resolver = new TestResolver();

        // -----------------------------------------------------------------
        // 1) When the suggested type is null (or Object) the method should
        //    simply return a plain Object[] containing the list elements.
        // -----------------------------------------------------------------
        List<Object> source = Arrays.asList("first", "second");
        Object resultNoType = resolver.resolveArray(null, source);
        assertTrue("Result should be an Object[] when no type is supplied", resultNoType instanceof Object[]);
        Object[] arrayNoType = (Object[]) resultNoType;
        assertArrayEquals("Array contents must match the source list", source.toArray(), arrayNoType);

        // -----------------------------------------------------------------
        // 2) When the suggested type is an array class (e.g. String[].class)
        //    the method should return a JsonObject whose target is an array
        //    of the requested component type, and whose items match the list.
        // -----------------------------------------------------------------
        Type stringArrayType = String[].class;
        Object resultArray = resolver.resolveArray(stringArrayType, source);
        assertTrue("Result should be a JsonObject for an array type", resultArray instanceof JsonObject);
        JsonObject json = (JsonObject) resultArray;

        // Verify that the stored type is exactly the one we passed in.
        assertEquals("JsonObject must retain the suggested type", stringArrayType, json.getType());

        // Verify that the target is a String[] of the correct length and content.
        Object target = json.getTarget();
        assertTrue("Target must be an array", target.getClass().isArray());
        assertEquals("Target component type must be String", String.class, target.getClass().getComponentType());
        assertEquals("Target array length must match source list size", source.size(), Array.getLength(target));

        // Convert the target array back to a Java array for easy comparison.
        String[] targetArray = (String[]) target;
        assertArrayEquals("Target array contents must match the source list", source.toArray(new String[0]), targetArray);

        // Verify that the items stored in the JsonObject are the same as the source list.
        Object[] items = json.getItems();
        assertArrayEquals("JsonObject items must match the source list", source.toArray(), items);
    }
}
