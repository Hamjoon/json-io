package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_SBTest {

    /** Simple node class to create a cyclic object graph. */
    static class Node {
        Node next;
    }

    @Test
    public void testTraceReferences() throws Exception {
        // ------------------------------------------------------------
        // Build a tiny object graph with a cycle:
        // a -> b -> a
        // ------------------------------------------------------------
        Node a = new Node();
        Node b = new Node();
        a.next = b;
        b.next = a;

        // ------------------------------------------------------------
        // Create a JsonWriter instance. The writer writes to a dummy
        // ByteArrayOutputStream – we never actually output JSON in this test.
        // ------------------------------------------------------------
        ByteArrayOutputStream dummy = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(dummy);   // JsonWriter expects an OutputStream

        // ------------------------------------------------------------
        // Invoke the protected traceReferences method. Because this test
        // class lives in the same package (com.cedarsoftware.io) the
        // protected method is directly accessible.
        // ------------------------------------------------------------
        writer.traceReferences(a);

        // ------------------------------------------------------------
        // Pull out the internal maps that the algorithm populates.
        // They are private fields, so we reach for reflection.
        // ------------------------------------------------------------
        Field visitedField = JsonWriter.class.getDeclaredField("objVisited");
        visitedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> visited = (Map<Object, Long>) visitedField.get(writer);

        Field referencedField = JsonWriter.class.getDeclaredField("objsReferenced");
        referencedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> referenced = (Map<Object, Long>) referencedField.get(writer);

        // ------------------------------------------------------------
        // Verify the state after tracing:
        //   * Both objects must be present in the visited map.
        //   * The first encounter of an object stores ZERO (0L);
        //     the second encounter replaces ZERO with a generated id.
        //   * Only the object that was seen a second time appears in
        //     the referenced map.
        // ------------------------------------------------------------
        assertNotNull("visited map should not be null", visited);
        assertNotNull("referenced map should not be null", referenced);

        // Both a and b should be recorded as visited.
        assertEquals("visited map should contain exactly two entries", 2, visited.size());
        assertTrue("visited map should contain object a", visited.containsKey(a));
        assertTrue("visited map should contain object b", visited.containsKey(b));

        Long aId = visited.get(a);
        Long bId = visited.get(b);
        assertNotNull("a's id should be present", aId);
        assertNotNull("b's id should be present", bId);

        // a is the object that was encountered a second time, so it must have a non‑zero id.
        assertTrue("a's id should be > 0 (second encounter)", aId > 0L);
        // b was only seen once, therefore its id stays at ZERO (0L).
        assertEquals("b's id should be ZERO (first encounter only)", Long.valueOf(0L), bId);

        // Only a should be in the referenced map.
        assertEquals("referenced map should contain exactly one entry", 1, referenced.size());
        assertTrue("referenced map should contain object a", referenced.containsKey(a));
        assertEquals("referenced map should store the same id for a", aId, referenced.get(a));
    }
}
