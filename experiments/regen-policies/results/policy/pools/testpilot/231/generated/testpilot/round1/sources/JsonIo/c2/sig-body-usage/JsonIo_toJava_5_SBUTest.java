package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBUTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by json‑io
        public Person() { }
    }

    @Test
    public void testToJava() {
        // Build a JsonObject that mimics the JSON representation produced by json‑io
        JsonObject json = new JsonObject();
        json.put("@type", Person.class.getName()); // type hint for deserialization
        json.put("name", "Alice");
        json.put("age", 30);

        // Default read options (no special features)
        ReadOptions opts = new ReadOptionsBuilder().build();

        // Convert the JsonObject back to a Java object
        Person result = JsonIo.toJava(json, opts).asClass(Person.class);

        // Verify that the fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }
}
