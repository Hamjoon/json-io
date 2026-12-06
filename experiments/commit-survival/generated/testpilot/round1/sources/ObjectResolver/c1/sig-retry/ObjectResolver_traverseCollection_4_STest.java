package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the protected {@code traverseCollection(JsonObject)} method of {@link ObjectResolver}.
 * The test creates a {@link JsonObject} that mimics the internal representation of a collection
 * (a {@code "values"} list).  A custom subclass of {@link ObjectResolver} is used so that the
 * protected {@code resolve(JsonObject)} method returns a predictable sentinel value.
 * After invoking {@code traverseCollection} via reflection the {@code "values"} list is
 * inspected to ensure each element was replaced by the value returned from the overridden
 * {@code resolve} method.
 */
public class ObjectResolver_traverseCollection_4_STest {

    @Test
    public void testTraverseCollection() throws Exception {
        // --------------------------------------------------------------------
        // 1. Build a JsonObject that represents a collection with two elements.
        // --------------------------------------------------------------------
        JsonObject collectionJson = new JsonObject();
        JsonObject element1 = new JsonObject();
        element1.put("value", "first");
        JsonObject element2 = new JsonObject();
        element2.put("value", "second");

        List<JsonObject> rawValues = new ArrayList<>(Arrays.asList(element1, element2));
        collectionJson.put("values", rawValues);

        // --------------------------------------------------------------------
        // 2. Create a concrete subclass of ObjectResolver that overrides the
        //    protected resolve(JsonObject) method.  The overridden method returns
        //    a deterministic string and records how many times it has been called.
        // --------------------------------------------------------------------
        class TestResolver extends ObjectResolver {
            int resolveCalls = 0;

            @Override
            protected Object resolve(JsonObject json) {
                resolveCalls++;
                return "resolved-" + json.get("value");
            }
        }

        TestResolver resolver = new TestResolver();

        // --------------------------------------------------------------------
        // 3. Invoke the protected traverseCollection(JsonObject) method via reflection.
        // --------------------------------------------------------------------
        Method traverse = ObjectResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, collectionJson);

        // --------------------------------------------------------------------
        // 4. Verify that each entry in the "values" list has been replaced by the
        //    overridden resolve() result.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<Object> resolvedValues = (List<Object>) collectionJson.get("values");
        assertNotNull("The 'values' list should still be present", resolvedValues);
        assertEquals("The list should contain exactly two resolved elements", 2, resolvedValues.size());
        assertEquals("resolved-first", resolvedValues.get(0));
        assertEquals("resolved-second", resolvedValues.get(1));

        // Additionally verify that resolve() was called exactly twice – once per element.
        assertEquals("resolve(JsonObject) should have been called twice", 2, resolver.resolveCalls);
    }
}
