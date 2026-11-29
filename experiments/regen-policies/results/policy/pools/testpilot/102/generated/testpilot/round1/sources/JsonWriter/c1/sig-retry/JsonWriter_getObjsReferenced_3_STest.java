package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonWriter#getObjsReferenced()} method.
 * The test creates an object graph with a shared reference and verifies that the
 * map returned by {@code getObjsReferenced()} contains exactly the objects that
 * were serialized (the root object and the shared reference) and that each
 * object is associated with a non‑null identifier.
 */
public class JsonWriter_getObjsReferenced_3_STest {

    @Test
    public void testGetObjsReferenced() throws Exception {
        // Arrange – create a simple object graph with a shared reference.
        String shared = new String("shared‑value");   // ensure a distinct object
        List<Object> root = new ArrayList<>();
        root.add(shared);
        root.add(shared);   // same instance added twice

        // Act – serialize the graph and obtain the map of referenced objects.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);          // use a valid constructor
        writer.write(root);                                // perform serialization
        Map<Object, Long> refs = writer.getObjsReferenced();

        // Assert – the map must contain exactly the root list and the shared string.
        assertNotNull("Reference map must not be null", refs);
        assertEquals("Reference map should contain exactly two entries", 2, refs.size());

        // Both objects must be present as keys.
        assertThat("Reference map should contain the root list", refs.keySet(), hasItem(root));
        assertThat("Reference map should contain the shared string", refs.keySet(), hasItem(shared));

        // Each entry must have a non‑null, positive identifier.
        for (Map.Entry<Object, Long> e : refs.entrySet()) {
            assertNotNull("Identifier for object " + e.getKey() + " must not be null", e.getValue());
            assertTrue("Identifier must be positive", e.getValue() > 0);
        }
    }
}
