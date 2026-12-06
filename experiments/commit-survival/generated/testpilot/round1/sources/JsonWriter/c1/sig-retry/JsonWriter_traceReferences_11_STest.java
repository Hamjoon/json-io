package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_STest {

    // Simple class that references itself to create a cycle.
    private static class Node {
        Node next;
    }

    @Test
    public void testTraceReferences() throws Exception {
        // Arrange – create a JsonWriter instance and a cyclic object graph.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);   // use the available constructor

        Node root = new Node();
        root.next = root;                          // self‑reference creates a cycle

        // Act – invoke the protected traceReferences method via reflection.
        Method traceMethod = JsonWriter.class.getDeclaredMethod("traceReferences", Object.class);
        traceMethod.setAccessible(true);
        traceMethod.invoke(writer, root);

        // Assert – the writer must have recorded the root object in its internal reference map.
        // The field name used by JsonWriter for reference tracking is "references".
        Field refsField = JsonWriter.class.getDeclaredField("references");
        refsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Integer> references = (Map<Object, Integer>) refsField.get(writer);

        assertNotNull("Reference map should have been created", references);
        assertTrue("Reference map should contain the root object", references.containsKey(root));
        // The map should contain exactly one entry for this simple self‑referencing graph.
        assertEquals("Reference map should contain exactly one entry", 1, references.size());
    }
}
