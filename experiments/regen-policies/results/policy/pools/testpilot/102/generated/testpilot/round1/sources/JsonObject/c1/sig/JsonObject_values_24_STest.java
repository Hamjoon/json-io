package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class JsonObject_values_24_STest {

    @Test
    public void testValues() {
        // Arrange: create a JsonObject and populate it with a variety of values
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("first", 42);
        jsonObject.put("second", "hello");
        jsonObject.put("third", null);
        jsonObject.put("fourth", true);

        // Act: retrieve the collection of values
        Collection<Object> values = jsonObject.values();

        // Assert: size matches the number of entries added
        assertEquals("Collection size should match number of entries", 4, values.size());

        // Assert: collection contains each of the inserted values
        assertTrue("Values should contain the integer 42", values.contains(42));
        assertTrue("Values should contain the string \"hello\"", values.contains("hello"));
        assertTrue("Values should contain a null entry", values.contains(null));
        assertTrue("Values should contain the boolean true", values.contains(true));

        // Assert: order of values is the insertion order (JsonObject preserves order)
        List<Object> expectedOrder = Arrays.asList(42, "hello", null, true);
        List<Object> actualOrder = new ArrayList<>(values);
        assertEquals("Values should be returned in insertion order", expectedOrder, actualOrder);
    }
}
