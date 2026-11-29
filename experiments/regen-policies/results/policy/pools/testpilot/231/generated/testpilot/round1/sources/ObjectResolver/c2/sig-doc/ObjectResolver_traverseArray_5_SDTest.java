package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests the protected {@code traverseArray(JsonObject)} method of {@link ObjectResolver}.
 * The test creates a simple {@code Integer[]} target array, builds a {@code JsonObject}
 * that mimics the JSON representation of an array (using the {@code @items} key),
 * invokes the method via reflection and verifies that the array is populated correctly.
 */
public class ObjectResolver_traverseArray_5_SDTest {

    @Test
    public void testTraverseArray() throws Exception {
        // --- arrange ---------------------------------------------------------
        // target array that will receive the values
        Integer[] target = new Integer[3];

        // JsonObject that represents an array in the JSON stream.
        // The library stores the array elements under the "@items" key.
        JsonObject jsonArray = new JsonObject();
        List<Object> items = new ArrayList<>();
        items.add(10);
        items.add(20);
        items.add(30);
        jsonArray.put("@items", items);

        // Helper subclass that exposes a public method to call the protected
        // traverseArray method via reflection.
        class TestResolver extends ObjectResolver {
            TestResolver(Object targetArray) {
                // The constructor of ObjectResolver expects (parent, jsonObj, target, type, injector)
                // We pass null for parent, jsonObj and injector because they are not needed for this test.
                super(null, null, targetArray, targetArray.getClass(), (Injector) null);
            }

            /** Calls the protected {@code traverseArray} method. */
            void invokeTraverseArray(JsonObject jo) throws Exception {
                java.lang.reflect.Method m = ObjectResolver.class
                        .getDeclaredMethod("traverseArray", JsonObject.class);
                m.setAccessible(true);
                m.invoke(this, jo);
            }

            /** Forces the internal {@code array} field to point to the supplied array. */
            void setInternalArray(Object arr) throws Exception {
                java.lang.reflect.Field f = ObjectResolver.class.getDeclaredField("array");
                f.setAccessible(true);
                f.set(this, arr);
            }

            /** Forces the internal {@code target} field to point to the supplied array. */
            void setInternalTarget(Object tgt) throws Exception {
                java.lang.reflect.Field f = ObjectResolver.class.getDeclaredField("target");
                f.setAccessible(true);
                f.set(this, tgt);
            }
        }

        TestResolver resolver = new TestResolver(target);
        // Ensure the resolver's internal fields reference the same array instance.
        resolver.setInternalArray(target);
        resolver.setInternalTarget(target);

        // --- act -------------------------------------------------------------
        resolver.invokeTraverseArray(jsonArray);

        // --- assert ----------------------------------------------------------
        assertArrayEquals("The target array should be populated with the values from @items",
                new Integer[]{10, 20, 30}, target);
    }
}
