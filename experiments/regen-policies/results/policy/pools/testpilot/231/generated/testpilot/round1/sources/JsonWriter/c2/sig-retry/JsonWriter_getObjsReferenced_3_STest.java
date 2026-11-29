package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.util.Map;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonWriter#getObjsReferenced()}.
 */
public class JsonWriter_getObjsReferenced_3_STest {

    @Test
    public void testGetObjsReferenced() {
        // Simple cyclic object graph
        class Node {
            Node next;
        }

        Node a = new Node();
        Node b = new Node();
        a.next = b;
        b.next = a;   // creates a cycle

        // JsonWriter populates its internal reference map while writing
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);   // use a valid constructor
        writer.write(a);                           // trigger serialization

        Map<Object, Long> refs = writer.getObjsReferenced();

        // The map must be non‑null and contain exactly the two distinct objects
        assertNotNull("Reference map should not be null", refs);
        assertEquals("Reference map should contain two entries", 2, refs.size());
        assertTrue("Reference map should contain object 'a'", refs.containsKey(a));
        assertTrue("Reference map should contain object 'b'", refs.containsKey(b));

        // All IDs should be positive longs
        for (Long id : refs.values()) {
            assertThat("Reference IDs should be positive", id, Matchers.greaterThan(0L));
        }
    }
}
