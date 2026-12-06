package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the protected {@code traverseArray(JsonObject)} method of {@link ObjectResolver}.
 * The test creates a minimal {@link JsonObject} that represents an empty JSON array,
 * invokes the method via reflection and verifies that the method completes without
 * throwing an exception and leaves the underlying list unchanged.
 */
public class ObjectResolver_traverseArray_5_STest {

    @Test
    public void testTraverseArray() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a JsonObject that mimics an empty JSON array.
        // --------------------------------------------------------------------
        JsonObject jsonArray = new JsonObject();

        // The JsonObject class used by json‑io stores its type in the public field
        // "type".  The constant JsonObject.Type.ARRAY (value 2) denotes an array.
        // The "value" field holds the actual Java representation – for an array it
        // is a List.
        // These fields are package‑private in the library, so we set them via
        // reflection to avoid compile‑time visibility issues.
        // --------------------------------------------------------------------
        Class<?> jsonObjectClass = JsonObject.class;

        // set jsonArray.type = JsonObject.Type.ARRAY
        java.lang.reflect.Field typeField = jsonObjectClass.getDeclaredField("type");
        typeField.setAccessible(true);
        // JsonObject.Type is an inner enum; its ARRAY constant has ordinal 2.
        // We can obtain the enum constant reflectively.
        Object arrayEnum = Enum.valueOf((Class<Enum>) Class.forName("com.cedarsoftware.io.JsonObject$Type"), "ARRAY");
        typeField.set(jsonArray, arrayEnum);

        // set jsonArray.value = new ArrayList<>()
        java.lang.reflect.Field valueField = jsonObjectClass.getDeclaredField("value");
        valueField.setAccessible(true);
        List<Object> backingList = new ArrayList<>();
        valueField.set(jsonArray, backingList);

        // --------------------------------------------------------------------
        // Act – invoke the protected method using reflection.
        // --------------------------------------------------------------------
        ObjectResolver resolver = new ObjectResolver();

        // The method we want to test is protected, so we obtain it via reflection.
        Method traverseArray = ObjectResolver.class.getDeclaredMethod("traverseArray", JsonObject.class);
        traverseArray.setAccessible(true);
        traverseArray.invoke(resolver, jsonArray);

        // --------------------------------------------------------------------
        // Assert – the method should have completed without exception and the
        // underlying list should still be the same (empty) list we supplied.
        // --------------------------------------------------------------------
        // Verify that the backing list reference has not been replaced.
        List<?> after = (List<?>) valueField.get(jsonArray);
        assertSame("The backing list should remain unchanged after traversal", backingList, after);
        // Verify that the list is still empty (no elements were added).
        assertTrue("The array should still be empty", after.isEmpty());
    }
}
