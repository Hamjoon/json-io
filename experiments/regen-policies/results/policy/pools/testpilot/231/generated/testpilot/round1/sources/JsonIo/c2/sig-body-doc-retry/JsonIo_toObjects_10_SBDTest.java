package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toObjects_10_SBDTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;
        public Address address;
    }

    /** Nested POJO to verify deep conversion. */
    public static class Address {
        public String city;
        public String zip;
    }

    @Test
    public void testToObjects() {
        // Build a JsonObject representation (a Map) that matches the Person structure.
        Map<String, Object> addressMap = new HashMap<>();
        addressMap.put("city", "Wonderland");
        addressMap.put("zip", "12345");

        Map<String, Object> personMap = new HashMap<>();
        personMap.put("name", "Alice");
        personMap.put("age", 30);
        personMap.put("address", addressMap);

        // Convert the map to JSON text first, then let JsonIo deserialize it.
        String json = JsonIo.toJson(personMap);
        Person result = JsonIo.toObjects(json, (ReadOptions) null, Person.class);

        // Verify that the conversion populated all fields correctly.
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);

        assertNotNull("Nested Address should not be null", result.address);
        assertEquals("Wonderland", result.address.city);
        assertEquals("12345", result.address.zip);
    }
}
