package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.util.io.TypeReference;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Type;
import java.util.List;

public class JsonReader_readObject_2_STest {

    @Test
    public void testReadObject() {
        // JSON representing a simple List<String>
        String json = "[\"alpha\",\"beta\",\"gamma\"]";

        // Create a JsonReader for the JSON string
        JsonReader reader = new JsonReader(json);

        // Obtain a Type instance for List<String> using TypeReference
        Type listStringType = new TypeReference<List<String>>() {}.getType();

        // Deserialize the JSON into the expected type
        List<String> result = reader.readObject(listStringType);

        // Verify the deserialization result
        assertNotNull("Resulting list should not be null", result);
        assertThat("List should contain the expected elements in order",
                result, Matchers.contains("alpha", "beta", "gamma"));
        assertEquals("List size should be 3", 3, result.size());
    }
}
