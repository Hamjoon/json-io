package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjVisited_2_SBTest {

    @Test
    public void testGetObjVisited() throws Exception {
        // JsonWriter does not have a public no‑arg constructor.
        // It provides a protected constructor that takes a JsonWriterSettings instance.
        // We create an anonymous subclass to invoke that protected constructor.
        JsonWriter writer = new JsonWriter(new JsonWriterSettings()) {};

        // The protected method getObjVisited() is visible because this test class is in the same package.
        Map<Object, Long> visitedMapFirst = writer.getObjVisited();

        // Verify the map is non‑null and initially empty.
        assertNotNull("The visited map should not be null", visitedMapFirst);
        assertTrue("The visited map should be empty initially", visitedMapFirst.isEmpty());

        // Add a dummy entry directly to the map.
        Object dummyKey = new Object();
        Long dummyValue = 123L;
        visitedMapFirst.put(dummyKey, dummyValue);

        // Retrieve the map again and verify it is the same instance and contains the entry.
        Map<Object, Long> visitedMapSecond = writer.getObjVisited();
        assertSame("Subsequent calls should return the same map instance", visitedMapFirst, visitedMapSecond);
        assertEquals("The map should contain the previously added entry", dummyValue, visitedMapSecond.get(dummyKey));
    }
}
