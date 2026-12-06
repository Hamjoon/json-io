package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjsReferenced_3_SDTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public Person friend;
    }

    @Test
    public void testGetObjsReferenced() throws Exception {
        // Build an object graph with shared / circular references
        Person alice = new Person();
        alice.name = "Alice";

        Person bob = new Person();
        bob.name = "Bob";

        // alice references bob, bob references itself (circular)
        alice.friend = bob;
        bob.friend = bob;

        // Serialize the graph using a JsonWriter that writes to a byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(alice);               // the JSON output is not needed for this test

        // Retrieve the map of referenced objects
        Map<Object, Long> refs = writer.getObjsReferenced();

        // Verify that the map is populated correctly
        assertNotNull("Reference map must not be null", refs);
        // Both alice and bob should be present in the map
        assertEquals("Exactly two distinct objects should be referenced", 2, refs.size());
        assertTrue("Map must contain the root object (alice)", refs.containsKey(alice));
        assertTrue("Map must contain the shared/circular object (bob)", refs.containsKey(bob));

        // The IDs should be non‑null and non‑negative
        Long aliceId = refs.get(alice);
        Long bobId   = refs.get(bob);
        assertNotNull("Alice's reference ID must not be null", aliceId);
        assertNotNull("Bob's reference ID must not be null", bobId);
        assertTrue("Alice's reference ID must be non‑negative", aliceId >= 0);
        assertTrue("Bob's reference ID must be non‑negative", bobId >= 0);
    }
}
