package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SDTest {

    /** Simple POJO used for the deep‑copy test. */
    public static class Person {
        public String name;
        public int age;
        public Address address;

        public Person() { }

        public Person(String name, int age, Address address) {
            this.name = name;
            this.age = age;
            this.address = address;
        }
    }

    /** Nested POJO to verify that inner objects are also copied. */
    public static class Address {
        public String city;

        public Address() { }

        public Address(String city) {
            this.city = city;
        }
    }

    @Test
    public void testDeepCopy() {
        // ----- arrange -------------------------------------------------------
        Person original = new Person("John", 30, new Address("New York"));

        // ----- act -----------------------------------------------------------
        // deepCopy with default (null) options
        Person copy = JsonIo.deepCopy(original, (ReadOptions) null, (WriteOptions) null);
        // deepCopy with a null source should return null
        Person nullCopy = JsonIo.deepCopy(null, (ReadOptions) null, (WriteOptions) null);

        // ----- assert --------------------------------------------------------
        // 1. The copy is a different instance
        assertNotSame("Copy should be a different instance", original, copy);
        // 2. Primitive / immutable fields are equal
        assertEquals("Name should be equal", original.name, copy.name);
        assertEquals("Age should be equal", original.age, copy.age);
        // 3. Nested object is also a different instance but with equal data
        assertNotSame("Nested address should be a different instance", original.address, copy.address);
        assertEquals("City should be equal", original.address.city, copy.address.city);
        // 4. Modifying the original does not affect the copy
        original.name = "Jane";
        original.address.city = "Los Angeles";
        assertEquals("Copy's name must remain unchanged after original mutation", "John", copy.name);
        assertEquals("Copy's city must remain unchanged after original mutation", "New York", copy.address.city);
        // 5. Null source returns null
        assertNull("Deep copy of null should be null", nullCopy);
    }
}
