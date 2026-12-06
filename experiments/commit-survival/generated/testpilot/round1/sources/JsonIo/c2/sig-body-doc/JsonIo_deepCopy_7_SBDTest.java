package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonIo_deepCopy_7_SBDTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Person {
        public String name;
        public int age;
        public Address address;
        public List<String> nicknames;

        public Person() {} // needed for deserialization

        public Person(String name, int age, Address address, List<String> nicknames) {
            this.name = name;
            this.age = age;
            this.address = address;
            this.nicknames = nicknames;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age &&
                    Objects.equals(name, p.name) &&
                    Objects.equals(address, p.address) &&
                    Objects.equals(nicknames, p.nicknames);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age, address, nicknames);
        }
    }

    public static class Address {
        public String city;
        public String street;

        public Address() {}

        public Address(String city, String street) {
            this.city = city;
            this.street = street;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Address)) return false;
            Address a = (Address) o;
            return Objects.equals(city, a.city) &&
                    Objects.equals(street, a.street);
        }

        @Override
        public int hashCode() {
            return Objects.hash(city, street);
        }
    }

    @Test
    public void testDeepCopy() {
        // Build original object graph
        Address addr = new Address("Springfield", "742 Evergreen Terrace");
        List<String> nick = new ArrayList<>(Arrays.asList("Homer", "Simpson"));
        Person original = new Person("Homer Simpson", 39, addr, nick);

        // Perform deep copy using default options (null arguments)
        Person copy = JsonIo.deepCopy(original, null, null);

        // Verify that the copy is a different instance
        assertNotSame("Copy should be a different instance", original, copy);
        // Verify that top‑level fields are equal
        assertEquals("Names should be equal", original.name, copy.name);
        assertEquals("Ages should be equal", original.age, copy.age);
        // Verify that nested objects are also deep‑copied
        assertNotSame("Address should be a different instance", original.address, copy.address);
        assertEquals("Addresses should be equal", original.address, copy.address);
        // Verify collection is deep‑copied (different list instance but same content)
        assertNotSame("Nicknames list should be a different instance", original.nicknames, copy.nicknames);
        assertEquals("Nicknames content should be equal", original.nicknames, copy.nicknames);

        // Mutate the original and ensure the copy does not change
        original.name = "Changed Name";
        original.address.city = "Changed City";
        original.nicknames.add("NewNick");

        assertNotEquals("Copy name should remain unchanged", original.name, copy.name);
        assertNotEquals("Copy address city should remain unchanged", original.address.city, copy.address.city);
        assertEquals("Copy nicknames size should remain unchanged", 2, copy.nicknames.size());
        assertFalse("Copy nicknames should not contain the new nickname",
                copy.nicknames.contains("NewNick"));
    }
}
