package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link JsonIo#toObjects(String, ReadOptions, Class)} method.
 */
public class JsonIo_toObjects_3_SUTest {

    /**
     * Verify that an object can be round‑tripped through JSON using the default {@link ReadOptions}.
     */
    @Test
    public void testToObjects() {
        // Arrange – create a simple POJO and obtain its JSON representation.
        Employee original = new Employee(42, "Jane Doe", new Address("123 Main St", "Springfield"));
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOptions);

        // Act – deserialize the JSON back to an Employee instance.
        ReadOptions options = new ReadOptionsBuilder().build();
        Employee deserialized = JsonIo.toObjects(json, options, Employee.class);

        // Assert – the deserialized object must be equal to the original.
        assertEquals("Deserialized employee should be equal to the original", original, deserialized);
    }

    // -------------------------------------------------------------------------
    // Test support types
    // -------------------------------------------------------------------------

    /** Simple POJO used for the round‑trip test. */
    public static class Employee {
        private int id;
        private String name;
        private Address address;

        // No‑arg constructor required for JsonIo deserialization
        public Employee() {}

        public Employee(int id, String name, Address address) {
            this.id = id;
            this.name = name;
            this.address = address;
        }

        // Getters / setters (used by JsonIo via reflection)
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public Address getAddress() { return address; }
        public void setAddress(Address address) { this.address = address; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee that = (Employee) o;
            return id == that.id &&
                   (name == null ? that.name == null : name.equals(that.name)) &&
                   (address == null ? that.address == null : address.equals(that.address));
        }

        @Override
        public int hashCode() {
            int result = Integer.hashCode(id);
            result = 31 * result + (name != null ? name.hashCode() : 0);
            result = 31 * result + (address != null ? address.hashCode() : 0);
            return result;
        }
    }

    /** Nested POJO to ensure complex objects are handled correctly. */
    public static class Address {
        private String street;
        private String city;

        public Address() {}

        public Address(String street, String city) {
            this.street = street;
            this.city = city;
        }

        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Address)) return false;
            Address that = (Address) o;
            return (street == null ? that.street == null : street.equals(that.street)) &&
                   (city == null ? that.city == null : city.equals(that.city));
        }

        @Override
        public int hashCode() {
            int result = (street != null ? street.hashCode() : 0);
            result = 31 * result + (city != null ? city.hashCode() : 0);
            return result;
        }
    }
}
