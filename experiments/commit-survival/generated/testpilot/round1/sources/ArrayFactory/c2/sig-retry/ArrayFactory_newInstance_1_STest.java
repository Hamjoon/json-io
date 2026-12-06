package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ArrayFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange ------------------------------------------------------------
        // The component type we want to create an array for
        Class<?> componentType = String.class;
        Class<?> arrayClass = java.lang.reflect.Array.newInstance(componentType, 0).getClass();

        // Build a JsonObject that mimics the structure produced by JsonReader for an array.
        // The factory looks for a "value" entry that contains a List of the array elements.
        JsonObject json = new JsonObject();
        List<Object> values = new ArrayList<>();
        values.add("first");
        values.add("second");
        json.put("value", values);

        // The factory's newInstance method expects a Resolver, but for this simple
        // test we can safely pass null because the factory only uses the resolver
        // to resolve individual elements, and the default behaviour (returning the
        // element unchanged) is sufficient for primitive/String values.
        // Passing null also avoids the need to mock a Resolver whose API may have
        // changed between library versions.
        // (If a non‑null resolver is required by a future version, replace null
        // with a simple lambda: o -> o.)
        // Resolver resolver = null;
        // Act ----------------------------------------------------------------
        // The ArrayFactory constructor requires the component type class.
        ArrayFactory<?> factory = new ArrayFactory<>(componentType);
        Object result = factory.newInstance(arrayClass, json, null);

        // Assert -------------------------------------------------------------
        // The result must be an array of the expected component type.
        assertNotNull("Factory returned null", result);
        assertTrue("Result is not an array", result.getClass().isArray());
        assertEquals("Array component type mismatch", componentType, result.getClass().getComponentType());

        // Verify length and contents.
        int length = java.lang.reflect.Array.getLength(result);
        assertEquals("Array length is incorrect", values.size(), length);
        assertEquals("First element mismatch", "first", java.lang.reflect.Array.get(result, 0));
        assertEquals("Second element mismatch", "second", java.lang.reflect.Array.get(result, 1));
    }
}
