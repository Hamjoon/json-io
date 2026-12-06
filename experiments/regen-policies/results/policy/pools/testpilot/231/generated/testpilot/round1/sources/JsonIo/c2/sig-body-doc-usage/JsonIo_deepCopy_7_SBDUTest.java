package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SBDUTest {

    // Simple POJO used for deep‑copy testing
    static class Person {
        private String name;
        private int age;
        private Address address;

        Person(String name, int age, Address address) {
            this.name = name;
            this.age = age;
            this.address = address;
        }

        // getters / setters (used by JsonIo via reflection)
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
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            result = 31 * result + (address != null ? address.hashCode() : 0);
            return result;
        }
    }

    static class Address {
        private String city;
        private String street;

        Address(String city, String street) {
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
        // 1. Verify that a non‑null object is deep‑copied correctly
        Address addr = new Address("Springfield", "742 Evergreen Terrace");
        Person original = new Person("Homer", 39, addr);

        Person copy = JsonIo.deepCopy(original, null, null);

        // The copy must be a different instance but equal in state
        assertNotSame("Deep copy should be a different instance", original, copy);
        assertEquals("Deep copy should be equal to the original", original, copy);

        // Changing the original's nested object must not affect the copy
        original.getAddress().setCity("Shelbyville");
        original.setName("Marge");
        assertNotEquals("Modified original should no longer be equal to copy", original, copy);
        assertEquals("Copy's address city should remain unchanged", "Springfield", copy.getAddress().getCity());
        assertEquals("Copy's name should remain unchanged", "Homer", copy.getName());

        // 2. Verify that passing null returns null (no exception)
        assertNull("deepCopy(null, ...) should return null", JsonIo.deepCopy(null, null, null));
    }
}
