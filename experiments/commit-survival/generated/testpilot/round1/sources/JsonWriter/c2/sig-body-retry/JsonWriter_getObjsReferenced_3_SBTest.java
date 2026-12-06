package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;
import java.io.ByteArrayOutputStream;

public class JsonWriter_getObjsReferenced_3_SBTest {

    // Simple POJO used for the test
    public static class MyObj {
        public String name;
        public MyObj(String name) { this.name = name; }
    }

    @Test
    public void testGetObjsReferenced() throws Exception {
        // Build an object graph that contains a repeated reference
        MyObj shared = new MyObj("shared");
        List<Object> container = new ArrayList<>();
        container.add(shared);
        container.add(shared);               // same instance added twice
        container.add("a simple string");    // another distinct object

        // Serialize the graph – this populates the internal objsReferenced map
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(container);   // the actual JSON output is irrelevant for this test

        // Retrieve the map of objects that were referenced during serialization
        Map<Object, Long> refs = writer.getObjsReferenced();

        // Basic sanity checks
        assertNotNull("Reference map must not be null", refs);
        // The map should contain the container list itself and the shared object (the string is a primitive and not tracked)
        assertEquals("Reference map should contain exactly two entries (list + shared object)", 2, refs.size());
        assertTrue("Reference map must contain the container list", refs.containsKey(container));
        assertTrue("Reference map must contain the shared object", refs.containsKey(shared));

        // The IDs assigned start at 1 and increase; verify that the shared object received a positive ID
        Long sharedId = refs.get(shared);
        assertNotNull("Shared object must have an assigned ID", sharedId);
        assertThat("Shared object ID should be a positive number", sharedId, Matchers.greaterThan(0L));
    }
}
