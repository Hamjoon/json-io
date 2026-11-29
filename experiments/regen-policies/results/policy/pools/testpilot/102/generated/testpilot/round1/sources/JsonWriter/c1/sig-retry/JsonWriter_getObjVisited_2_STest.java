package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjVisited_2_STest {

    @Test
    public void testGetObjVisited() throws Exception {
        // Arrange: create a JsonWriter that writes to a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // Act: write a simple object so that the writer records it as visited
        Object obj = new Object();
        writer.write(obj);

        // Use reflection to access the protected getObjVisited() method
        Method getObjVisited = JsonWriter.class.getDeclaredMethod("getObjVisited");
        getObjVisited.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> visited = (Map<Object, Long>) getObjVisited.invoke(writer);

        // Assert: the visited map should contain the object we just wrote
        assertNotNull("Visited map should not be null", visited);
        assertEquals("Visited map should contain exactly one entry", 1, visited.size());
        assertTrue("Visited map should contain the written object as a key", visited.containsKey(obj));

        // The value should be a positive Long identifier (the first visited object is usually 1L)
        Long id = visited.get(obj);
        assertNotNull("Identifier for visited object should not be null", id);
        assertTrue("Identifier should be positive", id > 0);

        // Write the same object again and ensure the map does not grow and the id stays the same
        writer.write(obj);
        @SuppressWarnings("unchecked")
        Map<Object, Long> visitedAfterSecondWrite = (Map<Object, Long>) getObjVisited.invoke(writer);
        assertEquals("Visited map size should remain 1 after writing the same object again", 1, visitedAfterSecondWrite.size());
        assertEquals("Identifier should remain unchanged after second write", id, visitedAfterSecondWrite.get(obj));
    }
}
