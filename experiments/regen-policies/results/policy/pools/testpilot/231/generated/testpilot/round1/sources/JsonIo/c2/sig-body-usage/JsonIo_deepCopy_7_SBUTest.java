package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SBUTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Employee {
        public String name;
        public int id;
        public Address address;

        public Employee() {} // required for JsonIo deserialization

        public Employee(String name, int id, Address address) {
            this.name = name;
            this.id = id;
            this.address = address;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee e = (Employee) o;
            return id == e.id &&
                    ((name == null && e.name == null) || (name != null && name.equals(e.name))) &&
                    ((address == null && e.address == null) || (address != null && address.equals(e.address)));
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + id;
            result = 31 * result + (address != null ? address.hashCode() : 0);
            return result;
        }
    }

    public static class Address {
        public String street;
        public String city;

        public Address() {} // required for JsonIo deserialization

        public Address(String street, String city) {
            this.street = street;
            this.city = city;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Address)) return false;
            Address a = (Address) o;
            return ((street == null && a.street == null) || (street != null && street.equals(a.street))) &&
                    ((city == null && a.city == null) || (city != null && city.equals(a.city)));
        }

        @Override
        public int hashCode() {
            int result = street != null ? street.hashCode() : 0;
            result = 31 * result + (city != null ? city.hashCode() : 0);
            return result;
        }
    }

    @Test
    public void testDeepCopy() {
        // 1. Verify that a null source returns null.
        assertNull(JsonIo.deepCopy(null, null, null));

        // 2. Create a populated object graph.
        Address addr = new Address("123 Main St", "Springfield");
        Employee original = new Employee("John Doe", 42, addr);

        // 3. Perform deep copy with null ReadOptions/WriteOptions (the method should handle defaults).
        Employee copy = JsonIo.deepCopy(original, null, null);

        // 4. The copy must be a different instance.
        assertNotSame("deepCopy should produce a new instance", original, copy);
        assertNotSame("nested address should also be a new instance", original.address, copy.address);

        // 5. The copy must be equal in content.
        assertEquals("deepCopy should preserve field values", original, copy);

        // 6. Mutating the copy must not affect the original (prove deep copy).
        copy.name = "Jane Smith";
        copy.address.street = "456 Oak Ave";

        assertNotEquals("Changing copy's primitive field must not affect original", original.name, copy.name);
        assertNotEquals("Changing copy's nested object must not affect original", original.address.street, copy.address.street);
        // original values stay unchanged
        assertEquals("Original name unchanged", "John Doe", original.name);
        assertEquals("Original address unchanged", "123 Main St", original.address.street);
    }
}
