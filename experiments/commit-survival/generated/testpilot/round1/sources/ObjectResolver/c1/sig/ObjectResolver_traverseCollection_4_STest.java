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
import java.util.Arrays;
import java.util.List;

/**
 * Tests the protected {@code traverseCollection(JsonObject)} method of {@link ObjectResolver}.
 * The test creates a {@link JsonObject} that mimics the internal representation of a collection
 * (a {@code "values"} list).  A spy of {@link ObjectResolver} is used so that the protected
 * {@code resolve(JsonObject)} method can be stubbed to return a predictable sentinel value.
 * After invoking {@code traverseCollection} via reflection the {@code "values"} list is
 * inspected to ensure each element was replaced by the value returned from the stubbed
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
        // 2. Create a spy of ObjectResolver so we can stub the protected resolve()
        //    method.  The default (no‑arg) constructor is accessible via reflection.
        // --------------------------------------------------------------------
        Method ctor = ObjectResolver.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ObjectResolver resolver = (ObjectResolver) ctor.newInstance();

        ObjectResolver spyResolver = Mockito.spy(resolver);

        // Stub resolve(JsonObject) to return a deterministic string based on the
        // original element's "value" field.
        Mockito.doAnswer(invocation -> {
            JsonObject arg = (JsonObject) invocation.getArgument(0);
            return "resolved-" + arg.get("value");
        }).when(spyResolver).resolve(Mockito.any(JsonObject.class));

        // --------------------------------------------------------------------
        // 3. Invoke the protected traverseCollection(JsonObject) method via reflection.
        // --------------------------------------------------------------------
        Method traverse = ObjectResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(spyResolver, collectionJson);

        // --------------------------------------------------------------------
        // 4. Verify that each entry in the "values" list has been replaced by the
        //    stubbed resolve() result.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<Object> resolvedValues = (List<Object>) collectionJson.get("values");
        assertNotNull("The 'values' list should still be present", resolvedValues);
        assertEquals("The list should contain exactly two resolved elements", 2, resolvedValues.size());
        assertEquals("resolved-first", resolvedValues.get(0));
        assertEquals("resolved-second", resolvedValues.get(1));

        // Additionally verify that resolve() was called exactly twice – once per element.
        Mockito.verify(spyResolver, Mockito.times(2)).resolve(Mockito.any(JsonObject.class));
    }
}
