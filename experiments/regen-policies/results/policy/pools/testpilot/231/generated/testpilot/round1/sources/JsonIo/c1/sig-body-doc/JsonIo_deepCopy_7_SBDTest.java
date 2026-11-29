package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SBDTest {

    /** Simple nested POJO used for deep‑copy verification. */
    static class Address {
        public String city;

        public Address() { }

        public Address(String city) {
            this.city = city;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Address)) return false;
            Address that = (Address) o;
            return city != null ? city.equals(that.city) : that.city == null;
        }

        @Override
        public int hashCode() {
            return city != null ? city.hashCode() : 0;
        }
    }

    /** Simple POJO that contains a nested object. */
    static class Person {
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
            Person that = (Person) o;
            return age == that.age &&
                    (name != null ? name.equals(that.name) : that.name == null) &&
                    (address != null ? address.equals(that.address) : that.address == null);
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            result = 31 * result + (address != null ? address.hashCode() : 0);
            return result;
        }
    }

    @Test
    public void testDeepCopy() {
        // 1. Null source must return null.
        assertNull(JsonIo.deepCopy(null, null, null));

        // 2. Create a complex object graph.
        Address originalAddress = new Address("New York");
        Person original = new Person("John", 30, originalAddress);

        // 3. Perform the deep copy using default options.
        Person copy = JsonIo.deepCopy(original, null, null);

        // 4. Verify that a new instance was created.
        assertNotSame("The copy should be a different instance", original, copy);
        assertEquals("The copy should be equal in state to the original", original, copy);

        // 5. Verify that nested objects are also deep‑copied.
        assertNotSame("Nested address should also be a different instance",
                original.address, copy.address);
        assertEquals("Nested address state should be equal",
                original.address, copy.address);

        // 6. Mutate the original and ensure the copy remains unchanged.
        original.name = "Jane";
        original.address.city = "Los Angeles";

        assertEquals("Copy's name must remain unchanged after original mutation",
                "John", copy.name);
        assertEquals("Copy's nested address must remain unchanged after original mutation",
                "New York", copy.address.city);
    }
}
