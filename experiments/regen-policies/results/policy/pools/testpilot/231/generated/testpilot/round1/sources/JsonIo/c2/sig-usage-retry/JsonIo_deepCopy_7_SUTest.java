package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SUTest {

    // Simple POJOs used for the test
    public static class Employee {
        public String name;
        public int id;
        public List<String> skills;
        public Address address;

        public Employee() { } // needed for deserialization

        public Employee(String name, int id) {
            this.name = name;
            this.id = id;
        }
    }

    public static class Address {
        public String city;

        public Address() { }

        public Address(String city) {
            this.city = city;
        }
    }

    @Test
    public void testDeepCopy() {
        // -------------------------------------------------
        // 1. Build a source object with nested mutable state
        // -------------------------------------------------
        Employee source = new Employee("John Doe", 101);
        source.skills = new ArrayList<>(Arrays.asList("Java", "SQL"));
        source.address = new Address("New York");

        // -------------------------------------------------
        // 2. Deep‑copy using the overload that accepts null options
        // -------------------------------------------------
        Employee copyNullOpts = JsonIo.deepCopy(source, null, null);

        // Verify that a new instance was created
        assertNotSame("deepCopy should return a new instance", source, copyNullOpts);

        // Verify that primitive / immutable fields are equal
        assertEquals(source.name, copyNullOpts.name);
        assertEquals(source.id, copyNullOpts.id);

        // Verify that mutable collections and nested objects are equal but not the same reference
        assertEquals(source.skills, copyNullOpts.skills);
        assertNotSame("Skills list must be a different object", source.skills, copyNullOpts.skills);

        assertEquals(source.address.city, copyNullOpts.address.city);
        assertNotSame("Address object must be a different instance", source.address, copyNullOpts.address);

        // Mutate the copy and ensure the source is unchanged
        copyNullOpts.skills.add("Python");
        assertFalse("Original skills list must not contain the newly added element",
                source.skills.contains("Python"));
        copyNullOpts.address.city = "Los Angeles";
        assertEquals("Original address city must stay unchanged", "New York", source.address.city);

        // -------------------------------------------------
        // 3. Deep‑copy using explicit (but default) ReadOptions and WriteOptions
        // -------------------------------------------------
        // Use the concrete builders supplied by json‑io to obtain default options
        ReadOptions readOpts = new ReadOptionsBuilder().build();   // default configuration
        WriteOptions writeOpts = new WriteOptionsBuilder().build(); // default configuration

        Employee copyWithOpts = JsonIo.deepCopy(source, readOpts, writeOpts);

        // Basic sanity checks – should behave the same as the null‑options case
        assertNotSame(source, copyWithOpts);
        assertEquals(source.name, copyWithOpts.name);
        assertEquals(source.id, copyWithOpts.id);
        assertEquals(source.skills, copyWithOpts.skills);
        assertNotSame(source.skills, copyWithOpts.skills);
        assertEquals(source.address.city, copyWithOpts.address.city);
        assertNotSame(source.address, copyWithOpts.address);
    }
}
