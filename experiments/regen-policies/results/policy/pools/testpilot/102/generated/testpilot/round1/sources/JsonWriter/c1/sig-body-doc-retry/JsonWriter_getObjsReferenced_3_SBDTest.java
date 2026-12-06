package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjsReferenced_3_SBDTest {

    @Test
    public void testGetObjsReferenced() throws Exception {
        // Arrange – create an object graph with duplicate references
        class Simple {
            public String name;
            Simple(String name) { this.name = name; }
        }

        Simple a = new Simple("first");
        List<Object> list = new ArrayList<>();
        list.add(a);
        list.add(a);               // duplicate reference to the same object
        list.add("string literal"); // a primitive value, should not appear in the map

        // Act – write the graph with JsonWriter
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(list);        // serialize the list

        // Retrieve the map of referenced objects
        Map<Object, Long> objsReferenced = writer.getObjsReferenced();

        // Assert – the map should contain exactly the distinct non‑primitive objects
        assertNotNull("The returned map must not be null", objsReferenced);
        // Expected distinct objects: the list itself and the Simple instance 'a'
        assertEquals("Map should contain exactly two entries (list and Simple instance)", 2, objsReferenced.size());

        // Both the list and the Simple instance must be present as keys
        assertTrue("Map must contain the list as a key", objsReferenced.containsKey(list));
        assertTrue("Map must contain the Simple instance as a key", objsReferenced.containsKey(a));

        // Verify that each entry has a non‑null, positive ID and that IDs differ
        Long listId = objsReferenced.get(list);
        Long aId = objsReferenced.get(a);
        assertNotNull("List ID must not be null", listId);
        assertNotNull("Simple instance ID must not be null", aId);
        assertTrue("List ID must be positive", listId > 0);
        assertTrue("Simple instance ID must be positive", aId > 0);
        assertNotEquals("List and Simple instance must have different IDs", listId, aId);
    }
}
