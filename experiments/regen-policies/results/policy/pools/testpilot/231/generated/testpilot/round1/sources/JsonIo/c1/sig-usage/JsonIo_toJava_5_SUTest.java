package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SUTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        private String name;
        private int age;

        // Default constructor required by JsonIo
        public Person() {}

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
    }

    @Test
    public void testToJava() {
        // Build a JsonObject that represents a Person instance
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put("age", 30);

        // Use default read options (no special features)
        ReadOptions opts = new ReadOptionsBuilder().build();

        // Convert the JsonObject back to a Java object
        Person result = JsonIo.toJava(json, opts).asClass(Person.class);

        // Verify that the fields were correctly populated
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.getName());
        assertEquals(30, result.getAge());
    }
}
