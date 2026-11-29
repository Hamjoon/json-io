package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SDUTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Person {
        private String name;
        private int age;
        private Address address;

        public Person() { }                     // needed for JsonIo deserialization
        public Person(String name, int age, Address address) {
            this.name = name;
            this.age = age;
            this.address = address;
        }

        // getters / setters (JsonIo uses reflection, but they are handy for the test)
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
        public Address getAddress() { return address; }
        public void setAddress(Address address) { this.address = address; }
    }

    /** Nested POJO. */
    public static class Address {
        private String city;
        private String street;

        public Address() { }
        public Address(String city, String street) {
            this.city = city;
            this.street = street;
        }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }
    }

    @Test
    public void testDeepCopy() {
        // Build original object graph
        Address originalAddress = new Address("Springfield", "742 Evergreen Terrace");
        Person original = new Person("Homer", 39, originalAddress);

        // Perform deep copy using JsonIo (null options = defaults)
        Person copy = JsonIo.deepCopy(original, null, null);

        // Verify that a new instance was created
        assertNotNull("Copy should not be null", copy);
        assertNotSame("Copy should be a different instance", original, copy);

        // Verify primitive / immutable fields are equal
        assertEquals("Name should be copied", original.getName(), copy.getName());
        assertEquals("Age should be copied", original.getAge(), copy.getAge());

        // Verify nested object is also deep‑copied (different instance but same data)
        assertNotNull("Nested address should not be null", copy.getAddress());
        assertNotSame("Nested address should be a different instance", original.getAddress(), copy.getAddress());
        assertEquals("City should be copied", original.getAddress().getCity(), copy.getAddress().getCity());
        assertEquals("Street should be copied", original.getAddress().getStreet(), copy.getAddress().getStreet());

        // Mutate the original and ensure the copy remains unchanged
        original.setName("Marge");
        original.setAge(36);
        original.getAddress().setCity("Shelbyville");
        original.getAddress().setStreet("123 Fake Street");

        assertEquals("Copy's name must stay unchanged", "Homer", copy.getName());
        assertEquals("Copy's age must stay unchanged", 39, copy.getAge());
        assertEquals("Copy's city must stay unchanged", "Springfield", copy.getAddress().getCity());
        assertEquals("Copy's street must stay unchanged", "742 Evergreen Terrace", copy.getAddress().getStreet());

        // Verify that deepCopy returns null when source is null
        assertNull("deepCopy(null,…) must return null", JsonIo.deepCopy(null, null, null));
    }
}
