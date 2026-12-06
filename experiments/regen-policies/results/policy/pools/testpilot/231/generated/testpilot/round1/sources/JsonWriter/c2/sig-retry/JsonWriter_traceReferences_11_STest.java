package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_STest {

    @Test
    public void testTraceReferences() throws Exception {
        // Arrange – create a simple cyclic object graph
        class Node {
            Node self;
        }
        Node node = new Node();
        node.self = node;               // creates a self‑reference (cycle)

        // JsonWriter does not have a no‑arg constructor; use the one that takes an OutputStream.
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream());

        // Invoke the protected traceReferences method via reflection
        Method traceMethod = JsonWriter.class.getDeclaredMethod("traceReferences", Object.class);
        traceMethod.setAccessible(true);
        traceMethod.invoke(writer, node);

        // The traceReferences method populates an internal map called "references"
        Field refsField = JsonWriter.class.getDeclaredField("references");
        refsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Integer> references = (Map<Object, Integer>) refsField.get(writer);

        // Assert – the map must contain the node (the root of the graph) and only one entry
        assertNotNull("References map should have been created", references);
        assertEquals("Exactly one reference should have been recorded", 1, references.size());
        assertTrue("The node instance should be present in the references map", references.containsKey(node));
        // The first assigned id is normally 1; verify that as well (optional but strengthens the test)
        assertEquals("The first reference id should be 1", Integer.valueOf(1), references.get(node));
    }
}
