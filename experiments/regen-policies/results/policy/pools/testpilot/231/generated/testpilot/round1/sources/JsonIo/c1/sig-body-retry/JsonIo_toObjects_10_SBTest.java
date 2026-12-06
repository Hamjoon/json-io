package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonIo#toObjects(JsonObject, ReadOptions, Class)}.
 */
public class JsonIo_toObjects_10_SBTest {

    /** Simple POJO used for deserialization. */
    public static class Person {
        public String name;
        // default constructor required for reflection‑based deserialization
        public Person() {}
    }

    @Test
    public void testToObjects() {
        // Arrange – build a JsonObject that represents {"name":"Alice"}
        JsonObject json = new JsonObject();
        json.put("name", "Alice");

        // Act – deserialize the JsonObject into a Person instance
        // Use a new ReadOptions instance (the library does not provide a DEFAULT constant)
        Person result = JsonIo.toObjects(json, new ReadOptions(), Person.class);

        // Assert – the resulting object should have the expected field value
        assertNotNull("Resulting Person should not be null", result);
        assertThat("Person.name should be deserialized correctly", result.name, Matchers.is("Alice"));
    }
}
