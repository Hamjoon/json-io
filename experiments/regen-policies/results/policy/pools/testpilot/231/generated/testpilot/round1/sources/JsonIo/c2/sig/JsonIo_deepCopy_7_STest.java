package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_STest {

    // Simple POJO used for the deep‑copy test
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

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age &&
                    (name == null ? p.name == null : name.equals(p.name)) &&
                    (address == null ? p.address == null : address.equals(p.address));
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            result = 31 * result + (address != null ? address.hashCode() : 0);
            return result;
        }
    }

    public static class Address {
        public String city;
        public String street;

        public Address() { }

        public Address(String city, String street) {
            this.city = city;
            this.street = street;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Address)) return false;
            Address a = (Address) o;
            return (city == null ? a.city == null : city.equals(a.city)) &&
                    (street == null ? a.street == null : street.equals(a.street));
        }

        @Override
        public int hashCode() {
            int result = city != null ? city.hashCode() : 0;
            result = 31 * result + (street != null ? street.hashCode() : 0);
            return result;
        }
    }

    @Test
    public void testDeepCopy() {
        // Arrange – create a source object with nested state
        Address originalAddress = new Address("Springfield", "742 Evergreen Terrace");
        Person original = new Person("Homer Simpson", 39, originalAddress);

        // Act – perform a deep copy using default read/write options
        Person copy = JsonIo.deepCopy(
                original,
                ReadOptions.builder().build(),
                WriteOptions.builder().build()
        );

        // Assert – the copy is a different instance but equal in content
        assertNotSame("deepCopy should return a new instance", original, copy);
        assertEquals("deepCopy should preserve field values", original, copy);
        assertNotSame("Nested objects must also be distinct instances", original.address, copy.address);
        assertEquals("Nested object values must be preserved", original.address, copy.address);

        // Mutate the original and verify the copy remains unchanged (proving deep copy)
        original.name = "Marge Simpson";
        original.age = 36;
        original.address.city = "Shelbyville";

        assertNotEquals("Changing original name should not affect copy", original.name, copy.name);
        assertNotEquals("Changing original age should not affect copy", original.age, copy.age);
        assertNotEquals("Changing original nested city should not affect copy", original.address.city, copy.address.city);
    }
}
