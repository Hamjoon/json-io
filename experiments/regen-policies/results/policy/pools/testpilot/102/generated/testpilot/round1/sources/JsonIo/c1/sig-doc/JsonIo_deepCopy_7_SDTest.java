package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SDTest {

    // Simple POJO used for the deep‑copy test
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
            Person p = (Person) o;
            return age == p.age &&
                    (name == null ? p.name == null : name.equals(p.name)) &&
                    (address == null ? p.address == null : address.equals(p.address));
        }

        @Override
        public int hashCode() {
            int result = (name != null ? name.hashCode() : 0);
            result = 31 * result + age;
            result = 31 * result + (address != null ? address.hashCode() : 0);
            return result;
        }
    }

    public static class Address {
        private String street;
        private String city;

        public Address() { } // needed for deserialization

        public Address(String street, String city) {
            this.street = street;
            this.city = city;
        }

        // getters / setters
        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Address)) return false;
            Address a = (Address) o;
            return (street == null ? a.street == null : street.equals(a.street)) &&
                    (city == null ? a.city == null : city.equals(a.city));
        }

        @Override
        public int hashCode() {
            int result = (street != null ? street.hashCode() : 0);
            result = 31 * result + (city != null ? city.hashCode() : 0);
            return result;
        }
    }

    @Test
    public void testDeepCopy() {
        // 1. Normal deep copy
        Person original = new Person("John", 30, new Address("123 Main", "NY"));
        Person copy = JsonIo.deepCopy(original, (ReadOptions) null, (WriteOptions) null);

        // Verify a new instance was created and that it is equal to the original
        assertNotSame("deepCopy should return a different instance", original, copy);
        assertEquals("deepCopy should preserve object state", original, copy);

        // Mutate the original and ensure the copy remains unchanged (deep copy semantics)
        original.setName("Jane");
        original.getAddress().setCity("LA");
        assertEquals("Copy's name must stay as original value", "John", copy.getName());
        assertEquals("Copy's nested address must stay as original value", "NY", copy.getAddress().getCity());

        // 2. Null source handling
        Person nullCopy = JsonIo.deepCopy(null, (ReadOptions) null, (WriteOptions) null);
        assertNull("deepCopy(null, ...) should return null", nullCopy);
    }
}
