package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_SBDTest {

    /**
     * Verify that {@link JsonWriter#traceReferences(Object)} correctly detects
     * objects that are referenced more than once (including cycles) and records
     * them in the internal {@code objsReferenced} map.
     */
    @Test
    public void testTraceReferences() throws Exception {
        /* -------------------------------------------------------------
         * 1. Create a JsonWriter instance whose {@code writeOptions}
         *    reports that every class is reference‑able.  This forces the
         *    algorithm to walk the whole object graph.
         * ------------------------------------------------------------- */
        TestableJsonWriter writer = new TestableJsonWriter(new ByteArrayOutputStream());

        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        // treat every class as reference‑able
        Mockito.when(mockOptions.isNonReferenceableClass(Mockito.any(Class.class))).thenReturn(false);

        // inject the mock into the writer (the field is protected in JsonWriter)
        Field writeOptionsField = JsonWriter.class.getDeclaredField("writeOptions");
        writeOptionsField.setAccessible(true);
        writeOptionsField.set(writer, mockOptions);

        /* -------------------------------------------------------------
         * 2. Build a small object graph with a cycle and a shared node:
         *
         *    a --> b --> a   (cycle)
         *    a.shared = c
         *    b.shared = c   (c is referenced twice)
         * ------------------------------------------------------------- */
        Node a = new Node();
        Node b = new Node();
        Node c = new Node();

        a.next = b;
        b.next = a;      // creates a cycle
        a.shared = c;
        b.shared = c;    // c is referenced from two different places

        /* -------------------------------------------------------------
         * 3. Invoke the method under test.
         * ------------------------------------------------------------- */
        writer.publicTrace(a);

        /* -------------------------------------------------------------
         * 4. Retrieve the internal {@code objsReferenced} map and assert
         *    that it contains entries for objects that were seen more than
         *    once.  In this graph both {@code a} (second encounter via the
         *    cycle) and {@code c} (shared) should be recorded with a non‑zero
         *    identifier.
         * ------------------------------------------------------------- */
        Field objsRefField = JsonWriter.class.getDeclaredField("objsReferenced");
        objsRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> objsReferenced = (Map<Object, Long>) objsRefField.get(writer);

        // The map must not be empty – at least one object was referenced twice.
        assertFalse("objsReferenced should contain entries", objsReferenced.isEmpty());

        // Verify that at least one entry has a non‑zero id (the first duplicate gets an id > 0).
        boolean foundNonZero = objsReferenced.values().stream().anyMatch(id -> id != 0L);
        assertTrue("At least one referenced object should have a non‑zero id", foundNonZero);

        // Additionally, ensure that the shared node 'c' is present in the map.
        assertTrue("Shared node should be recorded as referenced", objsReferenced.containsKey(c));
    }

    /** Simple POJO used to build the test graph. */
    static class Node {
        Node next;
        Node shared;
    }

    /**
     * Subclass of {@link JsonWriter} that exposes the protected {@code traceReferences}
     * method for testing purposes.
     */
    private static class TestableJsonWriter extends JsonWriter {
        TestableJsonWriter(java.io.OutputStream out) {
            super(out);
        }

        /** Delegates to the protected {@code traceReferences} method. */
        public void publicTrace(Object root) {
            traceReferences(root);
        }
    }
}
