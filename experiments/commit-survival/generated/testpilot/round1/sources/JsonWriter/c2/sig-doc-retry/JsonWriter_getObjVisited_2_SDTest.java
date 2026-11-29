package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests the protected {@code getObjVisited()} method of {@link JsonWriter}.
 */
public class JsonWriter_getObjVisited_2_SDTest {

    @Test
    public void testGetObjVisited() throws Exception {
        // Arrange – create a writer and a simple object graph
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        List<Object> rootList = new ArrayList<>();
        Map<String, Integer> innerMap = new HashMap<>();
        innerMap.put("a", 1);
        rootList.add(innerMap);
        rootList.add("test");

        // Act – serialize the graph (this populates the visited map)
        writer.write(rootList);

        // Use reflection to call the protected getObjVisited() method
        Method getVisited = JsonWriter.class.getDeclaredMethod("getObjVisited");
        getVisited.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> visited = (Map<Object, Long>) getVisited.invoke(writer);

        // Assert – the visited map is correctly populated
        assertNotNull("Visited map should not be null", visited);
        assertTrue("Visited map should contain the root list", visited.containsKey(rootList));
        assertTrue("Visited map should contain the inner map", visited.containsKey(innerMap));
        // At least the two objects we added should be present
        assertThat("Visited map should contain at least two entries", visited.size(),
                Matchers.greaterThanOrEqualTo(2));
    }
}
