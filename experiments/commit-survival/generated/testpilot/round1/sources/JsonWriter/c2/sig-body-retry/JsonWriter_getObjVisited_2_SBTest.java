package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.util.Map;

public class JsonWriter_getObjVisited_2_SBTest {

    @Test
    public void testGetObjVisited() throws Exception {
        // Arrange: create a JsonWriter that will serialize a simple object
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        String root = "hello world";

        // JsonWriter expects an OutputStream as the second argument
        JsonWriter writer = new JsonWriter(root, out);

        // Act: serialize the object – this should populate the internal visited map.
        // The writeObject method requires three arguments (object, isArray, isMap).
        // For a simple scalar value we can pass false for both flags.
        writer.writeObject(root, false, false);

        // Use reflection to call the protected getObjVisited() method
        Method getVisitedMethod = JsonWriter.class.getDeclaredMethod("getObjVisited");
        getVisitedMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> visited = (Map<Object, Long>) getVisitedMethod.invoke(writer);

        // Assert: the map is non‑null, contains the root object, and the stored index is non‑negative
        assertNotNull("Visited map should not be null", visited);
        assertTrue("Visited map should contain the root object", visited.containsKey(root));
        assertThat("Visited index should be >= 0", visited.get(root), Matchers.greaterThanOrEqualTo(0L));
    }
}
