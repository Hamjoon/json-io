package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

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

        // Resolver is used by the factory to resolve each element; we simply return the element itself.
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.resolve(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act ----------------------------------------------------------------
        ArrayFactory factory = new ArrayFactory();
        Object result = factory.newInstance(arrayClass, json, resolver);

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

        // Verify that the resolver was called for each element.
        Mockito.verify(resolver, Mockito.times(values.size())).resolve(Mockito.any());
    }
}
