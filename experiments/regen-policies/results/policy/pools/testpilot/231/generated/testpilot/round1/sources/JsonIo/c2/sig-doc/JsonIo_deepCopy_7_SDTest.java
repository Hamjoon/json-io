package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Tests for {@link JsonIo#deepCopy(Object, ReadOptions, WriteOptions)}.
 */
public class JsonIo_deepCopy_7_SDTest {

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

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person person = (Person) o;
            return age == person.age &&
                    Objects.equals(name, person.name) &&
                    Objects.equals(address, person.address);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age, address);
        }
    }

    /** Nested POJO to ensure the copy traverses object graphs. */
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

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Address)) return false;
            Address address = (Address) o;
            return Objects.equals(city, address.city) &&
                    Objects.equals(street, address.street);
        }

        @Override
        public int hashCode() {
            return Objects.hash(city, street);
        }
    }

    @Test
    public void testDeepCopy() {
        // ----- 1. Normal deep copy -----
        Address addr = new Address("Springfield", "742 Evergreen Terrace");
        Person original = new Person("Homer", 39, addr);

        // Perform deep copy with default options (null arguments)
        Person copy = JsonIo.deepCopy(original, (ReadOptions) null, (WriteOptions) null);

        // Verify a new instance was created and the content is equal
        assertNotNull("Copy should not be null", copy);
        assertNotSame("Copy should be a different instance", original, copy);
        assertEquals("Copy should be equal to original", original, copy);

        // Mutate original and ensure copy stays unchanged
        original.setName("Marge");
        original.getAddress().setCity("Shelbyville");
        assertNotEquals("After mutation, copy's name must stay unchanged",
                original.getName(), copy.getName());
        assertNotEquals("After mutation, copy's address must stay unchanged",
                original.getAddress().getCity(), copy.getAddress().getCity());

        // ----- 2. Null source handling -----
        Person nullCopy = JsonIo.deepCopy(null, (ReadOptions) null, (WriteOptions) null);
        assertNull("Deep copy of null should return null", nullCopy);
    }
}
