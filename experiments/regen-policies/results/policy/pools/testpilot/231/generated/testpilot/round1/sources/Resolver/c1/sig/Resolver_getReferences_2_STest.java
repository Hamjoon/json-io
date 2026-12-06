package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReferenceTracker;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class Resolver_getReferences_2_STest {

    @Test
    public void testGetReferences() {
        // JSON that creates a list which contains a reference to itself.
        // The outermost JSON value is an array containing the self‑referencing list.
        String json = "[{\"@id\":1,\"@type\":\"java.util.ArrayList\",\"@items\":[{\"@ref\":1}]}]";

        JsonReader reader = new JsonReader();
        Object root = reader.read(json);

        // The root should be a List (the outer array)
        assertTrue(root instanceof List);
        List<?> outer = (List<?>) root;
        assertEquals(1, outer.size());

        // The inner object is the self‑referencing list with @id 1
        Object inner = outer.get(0);
        assertTrue(inner instanceof List);

        // Obtain the Resolver used during deserialization
        Resolver resolver = reader.getResolver();
        assertNotNull("Resolver should not be null after reading", resolver);

        // Get the ReferenceTracker from the Resolver
        ReferenceTracker tracker = resolver.getReferences();
        assertNotNull("ReferenceTracker should not be null", tracker);

        // Verify that the tracker can retrieve the object with id 1
        Object referenced = tracker.getReference(1);
        assertSame("The object retrieved from ReferenceTracker should be the same as the deserialized inner list",
                inner, referenced);
    }
}
