package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_SBDTest {

    /**
     * Simple node class that can form a cyclic graph.
     */
    private static class Node {
        Node next;
    }

    /**
     * Subclass of JsonWriter that exposes the protected {@code traceReferences} method
     * and the internal maps used during tracing via reflection.
     */
    private static class TestableJsonWriter extends JsonWriter {
        TestableJsonWriter() {
            // JsonWriter expects an OutputStream; the actual content is irrelevant for this test.
            super(new ByteArrayOutputStream());
        }

        /** expose the protected method for testing */
        void trace(Object root) {
            super.traceReferences(root);
        }

        /** expose the visited map via reflection */
        @SuppressWarnings("unchecked")
        Map<Object, Long> getVisited() {
            try {
                java.lang.reflect.Field f = JsonWriter.class.getDeclaredField("objVisited");
                f.setAccessible(true);
                return (Map<Object, Long>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** expose the referenced map via reflection */
        @SuppressWarnings("unchecked")
        Map<Object, Long> getReferenced() {
            try {
                java.lang.reflect.Field f = JsonWriter.class.getDeclaredField("objsReferenced");
                f.setAccessible(true);
                return (Map<Object, Long>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testTraceReferences() {
        // Build a cyclic object graph: a <-> b
        Node a = new Node();
        Node b = new Node();
        a.next = b;
        b.next = a;

        // Create the testable writer and run the trace
        TestableJsonWriter writer = new TestableJsonWriter();
        writer.trace(a);

        // Retrieve the internal state after tracing
        Map<Object, Long> visited = writer.getVisited();
        Map<Object, Long> referenced = writer.getReferenced();

        // Both nodes must have been visited
        assertEquals("Two distinct objects should be visited", 2, visited.size());

        // Both nodes must be marked as referenced (i.e., have a non‑zero id)
        for (Map.Entry<Object, Long> entry : visited.entrySet()) {
            Long id = entry.getValue();
            assertNotNull("Visited entry id must not be null", id);
            assertTrue("Visited entry id must be non‑zero (reference generated)", id > 0);
        }

        // The referenced map should contain the same entries as visited
        assertEquals("Referenced map should contain the same number of entries as visited",
                visited.size(), referenced.size());
        for (Object key : visited.keySet()) {
            assertTrue("Each visited object must also appear in referenced map", referenced.containsKey(key));
            assertEquals("Referenced id must match visited id for the same object",
                    visited.get(key), referenced.get(key));
        }
    }
}
