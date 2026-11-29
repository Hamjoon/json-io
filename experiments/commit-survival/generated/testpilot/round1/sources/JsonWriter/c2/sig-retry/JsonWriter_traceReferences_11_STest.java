package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.IdentityHashMap;
import java.util.List;

/**
 * Tests the protected {@code traceReferences(Object)} method of {@link JsonWriter}.
 */
public class JsonWriter_traceReferences_11_STest {

    /** Simple node class used to create a shared reference graph. */
    public static class Node {
        public Node next;
    }

    @Test
    public void testTraceReferences() throws Exception {
        // Build an object graph with a shared reference.
        Node shared = new Node();
        Node a = new Node();
        Node b = new Node();
        a.next = shared;
        b.next = shared;
        Object[] root = new Object[]{a, b};

        // Create a JsonWriter instance. JsonWriter does not have a no‑arg constructor,
        // so we supply a dummy OutputStream (ByteArrayOutputStream) which is never used
        // in this test because we only invoke traceReferences via reflection.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // Invoke the protected traceReferences method via reflection.
        Method traceMethod = JsonWriter.class.getDeclaredMethod("traceReferences", Object.class);
        traceMethod.setAccessible(true);
        traceMethod.invoke(writer, root);

        // Access the private fields that traceReferences populates.
        Field referenceMapField = JsonWriter.class.getDeclaredField("referenceMap");
        referenceMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        IdentityHashMap<Object, Integer> referenceMap =
                (IdentityHashMap<Object, Integer>) referenceMapField.get(writer);

        Field referencesField = JsonWriter.class.getDeclaredField("references");
        referencesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> references = (List<Object>) referencesField.get(writer);

        // The shared node should be the only entry recorded as a reference.
        assertEquals("Exactly one reference should be recorded", 1, referenceMap.size());
        assertEquals("Exactly one reference should be recorded in the list", 1, references.size());

        // The reference map should map the shared instance to index 0.
        Integer idx = referenceMap.get(shared);
        assertNotNull("Shared node must be present in referenceMap", idx);
        assertEquals("Shared node should be at index 0", Integer.valueOf(0), idx);

        // The references list should contain the shared instance at position 0.
        assertSame("References list should contain the shared node", shared, references.get(0));

        // The root objects (a and b) must NOT be recorded as references.
        assertNull("Root object a must not be in referenceMap", referenceMap.get(a));
        assertNull("Root object b must not be in referenceMap", referenceMap.get(b));
    }
}
