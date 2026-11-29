package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SBDTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Person {
        private String name;
        private int age;
        private Address address;

        public Person() { } // needed for deserialization

        public Person(String name, int age, Address address) {
            this.name = name;
            this.age = age;
            this.address = address;
        }

        // getters / setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        public Address getAddress() { return address; }
        public void setAddress(Address address) { this.address = address; }
    }

    /** Nested object to ensure the copy is truly deep. */
    public static class Address {
        private String city;

        public Address() { }

        public Address(String city) {
            this.city = city;
        }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
    }

    @Test
    public void testDeepCopy() {
        // ----- arrange -----
        Address originalAddress = new Address("Springfield");
        Person original = new Person("John Doe", 42, originalAddress);

        // ----- act -----
        Person copy = JsonIo.deepCopy(original, (ReadOptions) null, (WriteOptions) null);
        Person nullCopy = JsonIo.deepCopy(null, (ReadOptions) null, (WriteOptions) null);

        // ----- assert basic contract -----
        assertNotNull("Copy of non‑null source must not be null", copy);
        assertNull("Copy of null source must be null", nullCopy);

        // Verify that the copy is a different instance
        assertNotSame("Copy should be a different instance", original, copy);
        // Verify that nested objects are also different instances
        assertNotSame("Nested address should be a different instance", original.getAddress(), copy.getAddress());

        // Verify field values are equal
        assertEquals("Name should be copied", original.getName(), copy.getName());
        assertEquals("Age should be copied", original.getAge(), copy.getAge());
        assertEquals("City should be copied", original.getAddress().getCity(), copy.getAddress().getCity());

        // ----- mutate original and ensure copy is unchanged -----
        original.setName("Jane Smith");
        original.setAge(99);
        original.getAddress().setCity("Shelbyville");

        // Original has changed
        assertEquals("Original name should be updated", "Jane Smith", original.getName());
        assertEquals("Original age should be updated", 99, original.getAge());
        assertEquals("Original city should be updated", "Shelbyville", original.getAddress().getCity());

        // Copy must remain with original values
        assertEquals("Copy name must remain unchanged", "John Doe", copy.getName());
        assertEquals("Copy age must remain unchanged", 42, copy.getAge());
        assertEquals("Copy city must remain unchanged", "Springfield", copy.getAddress().getCity());
    }
}
