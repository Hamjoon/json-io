package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonWriterSettings;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_getObjsReferenced_3_SDTest {

    /** Simple POJO used for the test graph. */
    public static class Person {
        public String name;
        public Person friend;
    }

    @Test
    public void testGetObjsReferenced() {
        // Build a small object graph with a cycle (p1 ↔ p2)
        Person p1 = new Person();
        p1.name = "Alice";
        Person p2 = new Person();
        p2.name = "Bob";
        p1.friend = p2;
        p2.friend = p1;   // creates a circular reference

        // Serialize the graph with JsonWriter
        StringWriter out = new StringWriter();
        JsonWriterSettings settings = new JsonWriterSettings();   // default settings
        JsonWriter writer = new JsonWriter(p1, out, settings);

        // Retrieve the map of objects that were referenced during serialization
        Map<Object, Long> refs = writer.getObjsReferenced();

        // Basic sanity checks
        assertNotNull("Reference map must not be null", refs);
        assertEquals("Exactly two distinct objects should be tracked", 2, refs.size());

        // Both original objects must be present as keys
        assertThat("Reference map must contain p1 and p2",
                refs.keySet(), hasItems(p1, p2));

        // All generated IDs should be positive longs
        for (Long id : refs.values()) {
            assertNotNull("ID must not be null", id);
            assertTrue("ID must be positive", id > 0);
        }
    }
}
