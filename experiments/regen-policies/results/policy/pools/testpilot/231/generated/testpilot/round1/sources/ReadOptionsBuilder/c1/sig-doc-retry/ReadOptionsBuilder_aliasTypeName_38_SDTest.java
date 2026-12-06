package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_38_SDTest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and register an alias for java.util.ArrayList
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName("java.util.ArrayList", "list");

        // Build the ReadOptions that will be used by JsonReader
        ReadOptions options = builder.build();

        // Json that uses the alias "list" to denote an ArrayList instance
        String json = "{\"@type\":\"list\",\"@items\":[1,2,3]}";

        // Act: read the JSON using the options that contain the alias mapping
        // The correct static method on JsonReader is `jsonReader`, not `read`.
        Object result = JsonReader.jsonReader(json, options);

        // Assert: the result should be an ArrayList with the expected contents
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
        @SuppressWarnings("unchecked")
        ArrayList<Integer> list = (ArrayList<Integer>) result;
        assertEquals("ArrayList should contain three elements", 3, list.size());
        assertEquals(Integer.valueOf(1), list.get(0));
        assertEquals(Integer.valueOf(2), list.get(1));
        assertEquals(Integer.valueOf(3), list.get(2));
    }
}
