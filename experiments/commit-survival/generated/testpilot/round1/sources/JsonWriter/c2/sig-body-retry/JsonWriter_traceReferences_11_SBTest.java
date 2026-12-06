package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the protected {@code JsonWriter#traceReferences(Object)} method.
 */
public class JsonWriter_traceReferences_11_SBTest {

    /** Simple POJO used for creating reference cycles. */
    public static class Node {
        public Node next;
        public Node() {}
    }

    /**
     * Subclass of {@link JsonWriter} that exposes the protected {@code traceReferences}
     * method and the internal maps used for tracking visited and referenced objects.
     */
    private static class JsonWriterTester extends JsonWriter {
        JsonWriterTester() {
            // JsonWriter does not have a no‑arg constructor.  Use a dummy OutputStream.
            super(new ByteArrayOutputStream());

            // Mock WriteOptions so that no class is considered non‑referenceable.
            WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
            Mockito.when(mockOptions.isNonReferenceableClass(Mockito.any(Class.class))).thenReturn(false);

            // Inject the mock into the protected field 'writeOptions'.
            try {
                Field f = JsonWriter.class.getDeclaredField("writeOptions");
                f.setAccessible(true);
                f.set(this, mockOptions);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Public wrapper to invoke the protected method. */
        public void callTraceReferences(Object root) {
            super.traceReferences(root);
        }

        /** Accessor for the visited map (objVisited). */
        @SuppressWarnings("unchecked")
        public Map<Object, Long> getVisitedMap() {
            try {
                Field f = JsonWriter.class.getDeclaredField("objVisited");
                f.setAccessible(true);
                return (Map<Object, Long>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Accessor for the referenced map (objsReferenced). */
        @SuppressWarnings("unchecked")
        public Map<Object, Long> getReferencedMap() {
            try {
                Field f = JsonWriter.class.getDeclaredField("objsReferenced");
                f.setAccessible(true);
                return (Map<Object, Long>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Accessor for the ZERO constant used by JsonWriter. */
        public Long getZeroConstant() {
            try {
                Field f = JsonWriter.class.getDeclaredField("ZERO");
                f.setAccessible(true);
                return (Long) f.get(null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testTraceReferences() {
        JsonWriterTester writer = new JsonWriterTester();

        // --------------------------------------------------------------------
        // 1. Verify that a simple reference cycle is detected and recorded.
        // --------------------------------------------------------------------
        Node a = new Node();
        Node b = new Node();
        a.next = b;
        b.next = a;               // creates a cycle a -> b -> a

        writer.callTraceReferences(a);

        Map<Object, Long> visited = writer.getVisitedMap();
        Map<Object, Long> referenced = writer.getReferencedMap();
        Long ZERO = writer.getZeroConstant();

        // Both nodes should be present in the visited map.
        assertThat("Both nodes should be visited", visited.keySet(), Matchers.hasItems(a, b));
        // Exactly one of them should have been promoted to a non‑ZERO id (the second encounter).
        long nonZeroCount = visited.values().stream().filter(v -> !v.equals(ZERO)).count();
        assertEquals("Exactly one object should have a non‑ZERO id", 1, nonZeroCount);
        // The referenced map should contain the same object that received the non‑ZERO id.
        assertEquals("Referenced map should contain exactly one entry", 1, referenced.size());
        assertThat("Referenced map key should be one of the nodes", referenced.keySet(),
                Matchers.anyOf(Matchers.hasItem(a), Matchers.hasItem(b)));

        // --------------------------------------------------------------------
        // 2. Verify that a non‑referenceable (primitive wrapper) object does not
        //    cause any entries in the internal maps.
        // --------------------------------------------------------------------
        writer = new JsonWriterTester(); // fresh instance to avoid leftover state
        writer.callTraceReferences("plain string"); // String is treated as referenceable by our mock

        // Since we mocked WriteOptions to treat every class as referenceable, a String will be visited.
        // However, strings are immutable and have no fields, so only the root object is visited.
        visited = writer.getVisitedMap();
        referenced = writer.getReferencedMap();

        assertThat("Visited map should contain exactly the string root", visited.keySet(),
                Matchers.hasItem("plain string"));
        assertEquals("No objects should be marked as referenced for a simple string", 0, referenced.size());
    }
}
