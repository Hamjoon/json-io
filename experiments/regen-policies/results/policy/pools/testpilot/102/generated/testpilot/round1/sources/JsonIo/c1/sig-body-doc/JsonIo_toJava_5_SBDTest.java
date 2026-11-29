package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBDTest {

    // Simple POJO used for the round‑trip test
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for JsonIo deserialization
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJava() {
        // 1️⃣ Serialize a Person instance to JSON
        Person original = new Person("Alice", 30);
        String json = JsonIo.toJson(original);

        // 2️⃣ Parse the JSON back into a JsonObject (Map) using the “returnAsJsonObjects” option
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();
        // The result of this call is a JavaObjectBuilder; we immediately ask for a Map
        @SuppressWarnings("unchecked")
        java.util.Map<String, Object> jsonMap = JsonIo.toJava(json, mapOptions).asClass(java.util.Map.class);

        // 3️⃣ Convert the JsonObject (Map) to a concrete Person instance using the overload under test
        ReadOptions defaultOptions = new ReadOptionsBuilder().build(); // normal read options
        Person roundTrip = JsonIo.toJava(jsonMap, defaultOptions).asClass(Person.class);

        // 4️⃣ Verify that the round‑tripped object matches the original
        assertNotNull("Resulting Person should not be null", roundTrip);
        assertEquals("Name should be preserved", original.name, roundTrip.name);
        assertEquals("Age should be preserved", original.age, roundTrip.age);

        // 5️⃣ Verify that passing a null JsonObject throws IllegalArgumentException
        try {
            JsonIo.toJava(null, defaultOptions);
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException expected) {
            // expected path – nothing to do
        }
    }
}
