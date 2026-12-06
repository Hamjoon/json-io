package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonWriter#getObjsReferenced()}.
 */
public class JsonWriter_getObjsReferenced_3_SBDTest {

    /** Simple POJO used to create a cyclic object graph. */
    public static class Node {
        public String name;
        public Node child;
        public Node(String name) { this.name = name; }
    }

    @Test
    public void testGetObjsReferenced() {
        // Build a cyclic graph: a -> b -> a
        Node a = new Node("A");
        Node b = new Node("B");
        a.child = b;
        b.child = a;

        // Serialize the graph. The writer records every object it encounters.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        writer.write(a);                     // produce JSON (ignored here)

        // Retrieve the map of referenced objects.
        Map<Object, Long> refs = writer.getObjsReferenced();

        // Basic sanity checks
        assertNotNull("Reference map must not be null", refs);
        // The map should contain at least the two Node instances we created.
        assertTrue("Reference map should contain object 'a'", refs.containsKey(a));
        assertTrue("Reference map should contain object 'b'", refs.containsKey(b));
        // The IDs assigned should be positive longs.
        Long idA = refs.get(a);
        Long idB = refs.get(b);
        assertNotNull("ID for object 'a' must not be null", idA);
        assertNotNull("ID for object 'b' must not be null", idB);
        assertThat("ID for object 'a' should be > 0", idA, Matchers.greaterThan(0L));
        assertThat("ID for object 'b' should be > 0", idB, Matchers.greaterThan(0L));
        // IDs should be distinct for distinct objects.
        assertNotEquals("Distinct objects must have distinct IDs", idA, idB);
    }
}
