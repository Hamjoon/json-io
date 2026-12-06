package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toJava_5_SUTest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by json‑io
        public Person() {}
    }

    @Test
    public void testToJava() {
        // Build a JsonObject that represents a Person instance
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put("age", 30);

        // Default read options (no special features)
        ReadOptions options = new ReadOptionsBuilder().build();

        // Convert the JsonObject to a Java object via JsonIo
        Person person = JsonIo.toJava(json, options).asClass(Person.class);

        // Verify the conversion succeeded and the fields are populated correctly
        assertNotNull("Resulting Person should not be null", person);
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);
    }
}
