package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link MapResolver#resolveArray(Type, List)}.
 * <p>
 * The original test failed because {@link MapResolver} does not have a no‑arg
 * constructor – it requires {@code ReadOptions}, {@code ReferenceTracker}
 * and {@code Converter}.  The test now supplies a simple constructor that
 * forwards {@code null} values for those dependencies (they are not used by
 * {@code resolveArray}) and keeps the rest of the logic unchanged.
 */
public class MapResolver_resolveArray_5_SBTest {

    /**
     * Subclass of {@link MapResolver} that makes the protected {@code resolveArray}
     * method publicly accessible for testing and overrides {@code createInstance}
     * so we can control the collection instance that is created when the suggested
     * type is a {@link java.util.Collection}.
     */
    private static class TestMapResolver extends MapResolver {
        /** Create a resolver with dummy dependencies – they are not needed for the test. */
        public TestMapResolver() {
            super(null, null, null);   // ReadOptions, ReferenceTracker, Converter
        }

        @Override
        protected Object createInstance(JsonObject jsonObject) {
            // For collection types we simply return a fresh ArrayList.
            return new ArrayList<>();
        }

        /** Expose the protected method for the unit test. */
        public Object callResolveArray(Type suggestedType, List<Object> list) {
            return resolveArray(suggestedType, list);
        }
    }

    @Test
    public void testResolveArray() throws Exception {
        TestMapResolver resolver = new TestMapResolver();

        // -----------------------------------------------------------------
        // 1. When suggestedType is null we expect a plain Object[] back.
        // -----------------------------------------------------------------
        List<Object> numbers = Arrays.asList(1, 2, 3);
        Object result1 = resolver.callResolveArray(null, numbers);
        assertTrue("Result should be an Object[] when suggestedType is null", result1 instanceof Object[]);
        assertArrayEquals("Object[] content must match the original list",
                numbers.toArray(), (Object[]) result1);

        // -----------------------------------------------------------------
        // 2. When suggestedType is an array type (e.g. String[]) we expect a
        //    JsonObject that contains:
        //      - type   = the suggested type
        //      - target = a newly created array of the component type
        //      - items  = the original list converted to an array
        // -----------------------------------------------------------------
        List<Object> strings = Arrays.asList("a", "b", "c");
        Type stringArrayType = String[].class;
        Object result2 = resolver.callResolveArray(stringArrayType, strings);

        // The method should return a JsonObject instance.
        assertTrue("Result should be a JsonObject for array types", result2 instanceof JsonObject);
        JsonObject json = (JsonObject) result2;

        // Verify the stored type matches the suggested type.
        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        assertEquals("JsonObject.type must be the suggested type", stringArrayType, typeField.get(json));

        // Verify the target is an array of the correct component type and length.
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Object target = targetField.get(json);
        assertTrue("JsonObject.target must be an array", target.getClass().isArray());
        assertEquals("Target array length must match list size", strings.size(), Array.getLength(target));
        assertEquals("Target array component type must be String", String.class, target.getClass().getComponentType());

        // Verify the items stored in the JsonObject are the same as the original list.
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object items = itemsField.get(json);
        assertTrue("JsonObject.items must be an array", items.getClass().isArray());
        assertArrayEquals("Items array must match the original list",
                strings.toArray(), (Object[]) items);
    }
}
