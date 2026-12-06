package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonIo_deepCopy_7_SBDTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Address {
        public String street;
        public String city;

        public Address() {} // needed for deserialization

        public Address(String street, String city) {
            this.street = street;
            this.city = city;
        }
    }

    /** Simple POJO that contains a nested object. */
    public static class Person {
        public String name;
        public int age;
        public Address address;

        public Person() {} // needed for deserialization

        public Person(String name, int age, Address address) {
            this.name = name;
            this.age = age;
            this.address = address;
        }
    }

    @Test
    public void testDeepCopy() {
        // ----- arrange ---------------------------------------------------------
        Address addr = new Address("123 Main St", "Springfield");
        Person original = new Person("John Doe", 42, addr);

        // ----- act -------------------------------------------------------------
        Person copy = JsonIo.deepCopy(original, null, null);
        Person nullCopy = JsonIo.deepCopy(null, null, null);

        // ----- assert -----------------------------------------------------------
        // copy is a different instance
        assertThat(copy, not(sameInstance(original)));
        // fields are equal in value
        assertEquals(original.name, copy.name);
        assertEquals(original.age, copy.age);
        // nested object is also a different instance
        assertThat(copy.address, not(sameInstance(original.address)));
        assertEquals(original.address.street, copy.address.street);
        assertEquals(original.address.city, copy.address.city);

        // mutating the original does not affect the copy
        original.name = "Jane Smith";
        original.address.street = "456 Oak Ave";
        assertThat(copy.name, is("John Doe"));
        assertThat(copy.address.street, is("123 Main St"));

        // null source returns null
        assertNull(nullCopy);
    }
}
