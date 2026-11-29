package com.cedarsoftware.io;

import com.cedarsoftware.io.TypeReference;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

public class JsonReader_readObject_2_SDTest {

    @Test
    public void testReadObject() throws Exception {
        // JSON representing a generic List<Integer>
        String json = "[1,2,3]";

        // Build ReadOptions with the JSON string (the current JsonReader API expects ReadOptions)
        ReadOptions options = new ReadOptions().setJson(json);

        // Create a JsonReader using the ReadOptions
        JsonReader reader = new JsonReader(options);

        // Obtain a Type token for List<Integer> using Json-IO's TypeReference helper
        Type listOfIntegerType = new TypeReference<List<Integer>>() {}.getType();

        // Invoke the method under test
        List<Integer> result = reader.readObject(listOfIntegerType);

        // Verify the result
        assertNotNull("Result should not be null", result);
        assertEquals("List should contain three elements", 3, result.size());
        assertEquals(Integer.valueOf(1), result.get(0));
        assertEquals(Integer.valueOf(2), result.get(1));
        assertEquals(Integer.valueOf(3), result.get(2));
        // Ensure the returned object is indeed a List (implementation may be ArrayList)
        assertTrue("Result should be a List", result instanceof List);
    }
}
