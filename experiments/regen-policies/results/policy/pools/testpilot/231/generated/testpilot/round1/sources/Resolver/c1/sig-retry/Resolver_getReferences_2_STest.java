package com.cedarsoftware.io;

import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;

public class Resolver_getReferences_2_STest {

    @Test
    public void testGetReferences() throws Exception {
        // JSON that creates a list which contains a reference to itself.
        // The outermost JSON value is an array containing the self‑referencing list.
        String json = "[{\"@id\":1,\"@type\":\"java.util.ArrayList\",\"@items\":[{\"@ref\":1}]}]";

        // Prepare the input stream for JsonReader
        ByteArrayInputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Create the objects required by the JsonReader constructor
        ReadOptions options = new ReadOptions();          // default read options
        ReferenceTracker tracker = new ReferenceTracker(); // will collect the @id → object map

        // Construct the JsonReader with the stream, options and our tracker
        JsonReader reader = new JsonReader(in, options, tracker);

        // Perform the deserialization
        Object root = reader.read();

        // The root should be a List (the outer array)
        assertTrue("Root object should be a List", root instanceof List);
        List<?> outer = (List<?>) root;
        assertEquals("Outer list should contain exactly one element", 1, outer.size());

        // The inner object is the self‑referencing list with @id 1
        Object inner = outer.get(0);
        assertTrue("Inner element should be a List", inner instanceof List);

        // Verify that the ReferenceTracker can retrieve the object with id 1
        Object referenced = tracker.getReference(Integer.valueOf(1));
        assertSame("The object retrieved from ReferenceTracker should be the same as the deserialized inner list",
                inner, referenced);
    }
}
