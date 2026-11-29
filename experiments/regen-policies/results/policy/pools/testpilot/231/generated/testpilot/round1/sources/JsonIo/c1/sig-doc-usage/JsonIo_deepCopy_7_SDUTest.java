package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.options.ReadOptions;
import com.cedarsoftware.io.options.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SDUTest {

    // Simple POJO used for deep‑copy verification
    public static class Person {
        private String name;
        private int age;
        private Address address;

        public Person() { } // needed for JsonIo deserialization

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
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            result = 31 * result + (address != null ? address.hashCode() : 0);
            return result;
        }
    }

    public static class Address {
        private String street;

        public Address() { }

        public Address(String street) {
            this.street = street;
        }

        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Address)) return false;
            Address a = (Address) o;
            return street == null ? a.street == null : street.equals(a.street);
        }

        @Override
        public int hashCode() {
            return street != null ? street.hashCode() : 0;
        }
    }

    @Test
    public void testDeepCopy() {
        // 1. Verify that a null source returns null
        assertNull(JsonIo.deepCopy(null, null, null));

        // 2. Create an object graph with nested objects
        Address addr = new Address("123 Main St");
        Person original = new Person("John", 30, addr);

        // 3. Perform deep copy using default options (null arguments)
        Person copy = JsonIo.deepCopy(original, (ReadOptions) null, (WriteOptions) null);

        // 4. The copy must be a different instance but equal in state
        assertNotSame("Copy should be a different instance", original, copy);
        assertEquals("Copy should be equal in content", original, copy);

        // 5. Changing a top‑level field in the original must not affect the copy
        original.setName("Jane");
        assertNotEquals("Changing original name must not affect copy", original.getName(), copy.getName());

        // 6. Changing a nested object must not affect the copy (deep copy verification)
        original.getAddress().setStreet("456 Oak Ave");
        assertNotEquals("Changing original nested address must not affect copy",
                original.getAddress().getStreet(),
                copy.getAddress().getStreet());

        // 7. Ensure the copy still matches the original state at the time of copying
        Person expected = new Person("John", 30, new Address("123 Main St"));
        assertEquals("Copy should retain the original state", expected, copy);
    }
}
