package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for the protected {@code ObjectResolver.traverseArray(JsonObject)} method.
 */
public class ObjectResolver_traverseArray_5_STest {

    @Test
    public void testTraverseArray() throws Exception {
        // ------------------------------------------------------------
        // 1. Build a JsonObject that represents a simple JSON array
        //    [1,2,3].  The JsonObject class stores the array in a
        //    private field named "list".  We set that field via
        //    reflection because the class does not expose a public
        //    setter.
        // ------------------------------------------------------------
        JsonObject json = new JsonObject();
        List<Object> original = new ArrayList<>();
        original.add(1);
        original.add(2);
        original.add(3);

        // JsonObject uses a field called "list" to hold array elements
        Field listField = JsonObject.class.getDeclaredField("list");
        listField.setAccessible(true);
        listField.set(json, original);

        // ------------------------------------------------------------
        // 2. Create an ObjectResolver instance.  The constructor of
        //    ObjectResolver is complex, but we do not need a fully‑
        //    initialised instance for this test because the array
        //    contains only primitive values.  Using Mockito we create
        //    a mock that calls real methods (CALLS_REAL_METHODS) without
        //    invoking any constructor.
        // ------------------------------------------------------------
        ObjectResolver resolver = Mockito.mock(ObjectResolver.class, Mockito.CALLS_REAL_METHODS);

        // ------------------------------------------------------------
        // 3. Invoke the protected method via reflection.
        // ------------------------------------------------------------
        Method traverseArray = ObjectResolver.class.getDeclaredMethod("traverseArray", JsonObject.class);
        traverseArray.setAccessible(true);
        traverseArray.invoke(resolver, json);

        // ------------------------------------------------------------
        // 4. Verify that the array stored inside the JsonObject is
        //    unchanged after traversal.  The method should leave
        //    primitive elements untouched.
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<Object> after = (List<Object>) listField.get(json);
        assertEquals("The array content should remain unchanged after traverseArray", original, after);
    }
}
