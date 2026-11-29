package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SUTest {

    /** Simple POJO used for the conversion test */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() { }

        // Convenience constructor for readability (not used by the test)
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJava() {
        // 1️⃣ Build a JsonObject that mimics the JSON representation of a Person
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "Alice");
        jsonObj.put("age", 30);

        // 2️⃣ Create default read options (no special features enabled)
        ReadOptions opts = new ReadOptionsBuilder().build();

        // 3️⃣ Convert the JsonObject back to a Java object using JsonIo.toJava(...)
        Person result = JsonIo.toJava(jsonObj, opts).asClass(Person.class);

        // 4️⃣ Verify the conversion produced a correctly populated Person instance
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);
    }
}
