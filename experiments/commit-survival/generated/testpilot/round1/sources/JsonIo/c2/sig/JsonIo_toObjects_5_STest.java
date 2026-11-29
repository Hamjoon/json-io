package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toObjects_5_STest {

    // Simple POJO used for the conversion test
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testToObjects() {
        // ----- Normal conversion -------------------------------------------------
        JsonObject json = new JsonObject();
        json.put("name", "Bob");
        json.put("age", 42);

        Person result = JsonIo.toObjects(json, ReadOptions.DEFAULT, Person.class);

        assertNotNull("Resulting object should not be null", result);
        assertEquals("Name field should be mapped correctly", "Bob", result.name);
        assertEquals("Age field should be mapped correctly", 42, result.age);

        // ----- Null JsonObject handling -----------------------------------------
        Person nullResult = JsonIo.toObjects(null, ReadOptions.DEFAULT, Person.class);
        assertNull("Passing a null JsonObject should return null", nullResult);
    }
}
