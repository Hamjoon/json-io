package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class Resolver_traverseMap_10_SDTest {

    /**
     * Simple sanity‑check for {@link Resolver#traverseMap(JsonObject)}.
     *
     * The method is {@code protected}, therefore we expose it via a tiny
     * concrete subclass that simply forwards the call.  The test builds a
     * minimal {@link JsonObject} that contains a regular key/value pair,
     * invokes {@code traverseMap} and then verifies that the map content
     * is left untouched – i.e. the method does not corrupt ordinary map
     * entries when no special JSON‑IO keywords (such as $id, $ref, $type)
     * are present.
     *
     * The {@link JsonReader} required by {@link Resolver} is mocked because
     * the traversal logic does not depend on any of its behaviour for a
     * plain map.
     */
    @Test
    public void testTraverseMap() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a simple JsonObject that mimics a normal map entry.
        // ------------------------------------------------------------
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("alpha", "beta");

        // ------------------------------------------------------------
        // 2. Mock a JsonReader – Resolver only needs a non‑null instance.
        // ------------------------------------------------------------
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        // The resolver may ask the reader for a MissingFieldHandler; return null.
        Mockito.when(mockReader.getMissingFieldHandler()).thenReturn(null);

        // ------------------------------------------------------------
        // 3. Create a concrete subclass that makes the protected method
        //    publicly accessible.
        // ------------------------------------------------------------
        class TestResolver extends Resolver {
            TestResolver(JsonReader r) { super(r); }
            void callTraverseMap(JsonObject o) { super.traverseMap(o); }
        }

        TestResolver resolver = new TestResolver(mockReader);

        // ------------------------------------------------------------
        // 4. Invoke the method under test.
        // ------------------------------------------------------------
        resolver.callTraverseMap(jsonObj);

        // ------------------------------------------------------------
        // 5. Verify that the original entry is still present and unchanged.
        // ------------------------------------------------------------
        assertEquals("beta", jsonObj.get("alpha"));
        // No extra keys should have been added.
        assertEquals(1, jsonObj.size());
    }
}
