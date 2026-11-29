package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.IdentityHashMap;

import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_STest {

    /** Simple POJO used for reference‑tracking tests. */
    public static class Node {
        public String name;
        public Node(String name) { this.name = name; }
    }

    @Test
    public void testTraceReferences() throws Exception {
        // Build an object graph that contains the same instance twice.
        Node shared = new Node("shared");
        Object[] root = new Object[] { shared, shared, new Node("unique") };

        // JsonWriter does not have a no‑arg constructor; use the OutputStream constructor.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // Invoke the protected traceReferences method via reflection.
        Method traceMethod = JsonWriter.class.getDeclaredMethod("traceReferences", Object.class);
        traceMethod.setAccessible(true);
        traceMethod.invoke(writer, root);

        // Retrieve the internal reference map that traceReferences populates.
        Field refMapField = JsonWriter.class.getDeclaredField("referenceMap");
        refMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        IdentityHashMap<Object, Integer> referenceMap =
                (IdentityHashMap<Object, Integer>) refMapField.get(writer);

        // The map should contain exactly one entry – the shared object.
        assertNotNull("referenceMap should not be null after tracing", referenceMap);
        assertEquals("referenceMap should contain a single repeated object", 1, referenceMap.size());
        assertTrue("referenceMap must contain the shared instance", referenceMap.containsKey(shared));

        // The count stored for the shared instance should be 2 (appears twice in the graph).
        Integer count = referenceMap.get(shared);
        assertNotNull("Count for shared instance should not be null", count);
        assertEquals("Shared instance should have a count of 2", Integer.valueOf(2), count);
    }
}
