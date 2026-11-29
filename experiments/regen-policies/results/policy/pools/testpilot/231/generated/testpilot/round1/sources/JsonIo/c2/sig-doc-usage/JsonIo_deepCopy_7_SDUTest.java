package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SDUTest {

    // Simple POJO used for the deep‑copy test
    public static class Address {
        public String street;
        public String city;

        public Address() {} // needed for deserialization

        public Address(String street, String city) {
            this.street = street;
            this.city = city;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Address)) return false;
            Address that = (Address) o;
            return street.equals(that.street) && city.equals(that.city);
        }

        @Override
        public int hashCode() {
            return street.hashCode() * 31 + city.hashCode();
        }
    }

    public static class Employee {
        public String name;
        public int id;
        public Address address;

        public Employee() {} // needed for deserialization

        public Employee(String name, int id, Address address) {
            this.name = name;
            this.id = id;
            this.address = address;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee that = (Employee) o;
            return id == that.id &&
                    name.equals(that.name) &&
                    address.equals(that.address);
        }

        @Override
        public int hashCode() {
            int result = name.hashCode();
            result = 31 * result + id;
            result = 31 * result + address.hashCode();
            return result;
        }
    }

    @Test
    public void testDeepCopy() {
        // ----- 1. Normal deep copy -----
        Address originalAddress = new Address("123 Main St", "Springfield");
        Employee original = new Employee("Alice", 42, originalAddress);

        // Perform deep copy with default (null) options
        Employee copy = JsonIo.deepCopy(original, null, null);

        // Verify copy is not null and not the same instance
        assertNotNull("Copy should not be null", copy);
        assertNotSame("Copy should be a different instance", original, copy);

        // Verify primitive and immutable fields are equal
        assertEquals("Name should be equal", original.name, copy.name);
        assertEquals("Id should be equal", original.id, copy.id);

        // Verify nested object is also a deep copy (different instance but equal content)
        assertNotSame("Address should be a different instance", original.address, copy.address);
        assertEquals("Address content should be equal", original.address, copy.address);

        // Mutate the original nested object and ensure the copy does not change
        original.address.street = "999 Changed Ave";
        assertNotEquals("Copy's address should remain unchanged after original mutation",
                original.address.street, copy.address.street);

        // ----- 2. Null source handling -----
        Employee nullCopy = JsonIo.deepCopy(null, null, null);
        assertNull("Deep copy of null should return null", nullCopy);
    }
}
