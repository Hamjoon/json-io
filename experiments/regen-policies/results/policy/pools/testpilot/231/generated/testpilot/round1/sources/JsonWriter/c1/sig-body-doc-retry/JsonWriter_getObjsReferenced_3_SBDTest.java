package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_getObjsReferenced_3_SBDTest {

    /** Simple POJO used for testing object identity handling. */
    public static class Person {
        public String name;
        public Person(String name) { this.name = name; }
    }

    @Test
    public void testGetObjsReferenced() {
        // Arrange – create a graph where the same Person instance appears twice.
        Person shared = new Person("Alice");
        List<Object> graph = new ArrayList<>();
        graph.add(shared);
        graph.add(shared);               // duplicate reference to the same object

        // Act – serialize the graph with JsonWriter.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        writer.write(graph);             // triggers the internal reference tracking

        // Retrieve the map of referenced objects.
        Map<Object, Long> refs = writer.getObjsReferenced();

        // Assert – the map must be non‑null and contain the shared instance exactly once.
        assertNotNull("Reference map should not be null", refs);
        assertTrue("Reference map should contain the shared Person instance", refs.containsKey(shared));

        // The ID assigned by JsonWriter should be a non‑negative long (usually starts at 1).
        Long id = refs.get(shared);
        assertNotNull("ID for the shared Person should not be null", id);
        assertThat("ID should be a non‑negative value", id, greaterThanOrEqualTo(0L));

        // The map should not contain duplicate entries for the same object.
        // Its size must be at least 1 (the shared object) and typically also includes the root list.
        assertThat("Reference map size should be at least 1", refs.size(), greaterThanOrEqualTo(1));
    }
}
