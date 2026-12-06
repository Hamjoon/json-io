package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonIo_deepCopy_7_SBDUTest {

    // Simple POJO hierarchy used for the deep‑copy test
    public static class Address {
        public String city;

        public Address() {}                     // no‑arg constructor required by JsonIo
        public Address(String city) { this.city = city; }
    }

    public static class Person {
        public String name;
        public int age;
        public Address address;
        public List<String> tags;

        public Person() {}                      // no‑arg constructor required by JsonIo
        public Person(String name, int age, Address address, List<String> tags) {
            this.name = name;
            this.age = age;
            this.address = address;
            this.tags = tags;
        }
    }

    @Test
    public void testDeepCopy() {
        // ----- arrange -------------------------------------------------------
        Address addr = new Address("Springfield");
        List<String> tags = new ArrayList<>(Arrays.asList("engineer", "gamer"));
        Person original = new Person("John Doe", 42, addr, tags);

        // ----- act -----------------------------------------------------------
        // deep copy with default (null) options
        Person copy = JsonIo.deepCopy(original, null, null);

        // ----- assert --------------------------------------------------------
        // 1. copy is a different instance
        assertNotSame("deepCopy should return a new instance", original, copy);
        // 2. primitive / immutable fields are equal
        assertEquals(original.name, copy.name);
        assertEquals(original.age, copy.age);
        // 3. nested mutable objects are also deep‑copied (different instances)
        assertNotSame("Address should be deep‑copied", original.address, copy.address);
        assertEquals(original.address.city, copy.address.city);
        // 4. collections are deep‑copied (different list instance, same content)
        assertNotSame("Tags list should be deep‑copied", original.tags, copy.tags);
        assertEquals(original.tags, copy.tags);

        // 5. modifications to the original after copying must NOT affect the copy
        original.name = "Jane Smith";
        original.age = 99;
        original.address.city = "Shelbyville";
        original.tags.add("traveler");

        // original changes are reflected only in the original
        assertEquals("Jane Smith", original.name);
        assertEquals(99, original.age);
        assertEquals("Shelbyville", original.address.city);
        assertTrue(original.tags.contains("traveler"));

        // copy remains unchanged
        assertEquals("John Doe", copy.name);
        assertEquals(42, copy.age);
        assertEquals("Springfield", copy.address.city);
        assertFalse(copy.tags.contains("traveler"));
        assertEquals(2, copy.tags.size());

        // 6. null source should return null
        assertNull("deepCopy(null, …) must return null", JsonIo.deepCopy(null, null, null));
    }
}
