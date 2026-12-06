package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.util.Map;
import static org.junit.Assert.*;

public class JsonWriter_getObjVisited_2_SDTest {

    @Test
    public void testGetObjVisited() throws Exception {
        // Arrange – create a writer that writes to a StringWriter
        StringWriter out = new StringWriter();
        JsonWriter writer = new JsonWriter(out);

        // Create a simple object graph (a single object)
        Object testObject = new Object();

        // Act – write the object so that JsonWriter records it as visited
        // The write method is public in JsonWriter
        writer.write(testObject);

        // Use reflection to access the protected getObjVisited() method
        Method getVisitedMethod = JsonWriter.class.getDeclaredMethod("getObjVisited");
        getVisitedMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> visited = (Map<Object, Long>) getVisitedMethod.invoke(writer);

        // Assert – the visited map should contain the testObject with a non‑null id
        assertNotNull("Visited map must not be null", visited);
        assertTrue("Visited map should contain the written object", visited.containsKey(testObject));
        assertNotNull("The id for the visited object should not be null", visited.get(testObject));
        // The map should contain exactly one entry for this simple case
        assertEquals("Visited map should contain exactly one entry", 1, visited.size());
    }
}
