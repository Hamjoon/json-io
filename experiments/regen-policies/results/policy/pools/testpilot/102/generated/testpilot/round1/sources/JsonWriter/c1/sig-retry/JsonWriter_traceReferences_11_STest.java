package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_STest {

    /** Simple POJO used to build a cyclic object graph. */
    static class TestNode {
        String name;
        TestNode next;
        TestNode(String name) { this.name = name; }
    }

    @Test
    public void testTraceReferences() throws Exception {
        // Build a graph where two objects reference each other (a cycle)
        TestNode nodeA = new TestNode("A");
        TestNode nodeB = new TestNode("B");
        nodeA.next = nodeB;
        nodeB.next = nodeA;

        // Create a JsonWriter instance (use a ByteArrayOutputStream as required by the constructor)
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream());

        // Invoke the protected traceReferences method via reflection
        Method traceMethod = JsonWriter.class.getDeclaredMethod("traceReferences", Object.class);
        traceMethod.setAccessible(true);
        traceMethod.invoke(writer, nodeA);

        // The writer keeps an internal map of objects to reference ids.
        // The field is named "references" in the current implementation.
        Field referencesField = JsonWriter.class.getDeclaredField("references");
        referencesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Integer> references = (Map<Object, Integer>) referencesField.get(writer);

        // Verify that both nodes are present in the reference map and that the map size is 2
        assertNotNull("Reference map should not be null after tracing", references);
        assertEquals("Reference map should contain exactly two entries", 2, references.size());
        assertTrue("Reference map should contain nodeA", references.containsKey(nodeA));
        assertTrue("Reference map should contain nodeB", references.containsKey(nodeB));

        // Verify that the ids assigned are positive integers and distinct
        Integer idA = references.get(nodeA);
        Integer idB = references.get(nodeB);
        assertNotNull("Id for nodeA should not be null", idA);
        assertNotNull("Id for nodeB should not be null", idB);
        assertTrue("Id for nodeA should be positive", idA > 0);
        assertTrue("Id for nodeB should be positive", idB > 0);
        assertNotEquals("Ids for nodeA and nodeB should be different", idA, idB);
    }
}
