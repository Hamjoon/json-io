package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_10_SBTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for deserialization
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToObjects() {
        // Arrange – create a POJO and serialize it to a JSON string
        Person original = new Person("Alice", 30);
        String json = JsonIo.toJson(original, new WriteOptions());

        // Act – parse the JSON string into a JsonObject and convert it back to a POJO
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        JsonObject jsonObject = JsonIo.readJsonObject(json, readOptions);
        Person roundTrip = JsonIo.toObjects(jsonObject, readOptions, Person.class);

        // Assert – the resulting object should be non‑null and equal in content to the original
        assertNotNull("Resulting Person should not be null", roundTrip);
        assertEquals("Name should be preserved through toObjects", original.name, roundTrip.name);
        assertEquals("Age should be preserved through toObjects", original.age, roundTrip.age);
    }
}
