package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_5_SBDTest {

    /**
     * Simple POJO used for the round‑trip test.
     */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for JsonIo deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToObjects() {
        // 1️⃣ Create a POJO instance.
        Person original = new Person("Alice", 30);

        // 2️⃣ Serialize it to a JSON string using default write options.
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOptions);

        // 3️⃣ Parse the JSON string back into a JsonObject (Map‑of‑Map) representation.
        //    The ReadOptions are configured to return JsonObjects rather than Java objects.
        ReadOptions jsonObjectOptions = new ReadOptionsBuilder()
                .returnJsonObjects()          // flag that tells JsonIo to produce JsonObject instances
                .build();

        // The three‑argument overload is required; we ask for a JsonObject explicitly.
        JsonObject jsonObject = JsonIo.toObjects(json, jsonObjectOptions, JsonObject.class);

        // 4️⃣ Now convert that JsonObject back into a concrete Java object.
        //    Pass null for ReadOptions to exercise the default‑options path inside JsonIo.toObjects.
        Person roundTrip = JsonIo.toObjects(jsonObject, null, Person.class);

        // 5️⃣ Verify that the round‑tripped object matches the original.
        assertNotNull("Resulting object must not be null", roundTrip);
        assertEquals("Name field should be preserved", original.name, roundTrip.name);
        assertEquals("Age field should be preserved", original.age, roundTrip.age);
        // Ensure we really got a new instance, not the original reference.
        assertNotSame("Should be a different instance", original, roundTrip);
    }
}
