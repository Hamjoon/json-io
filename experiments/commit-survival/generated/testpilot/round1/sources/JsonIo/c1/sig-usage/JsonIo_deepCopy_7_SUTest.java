package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SUTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Employee {
        public String name;
        public int id;
        public Address address;
        public List<String> tags;

        public Employee() { }

        public Employee(String name, int id, Address address, List<String> tags) {
            this.name = name;
            this.id = id;
            this.address = address;
            this.tags = tags;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee employee = (Employee) o;
            return id == employee.id &&
                    Objects.equals(name, employee.name) &&
                    Objects.equals(address, employee.address) &&
                    Objects.equals(tags, employee.tags);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, id, address, tags);
        }
    }

    /** Nested POJO – also implements equals / hashCode for comparison. */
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
        // Arrange – create a populated object graph
        Employee original = new Employee(
                "John Doe",
                42,
                new Address("New York", "5th Avenue"),
                Arrays.asList("engineer", "team‑lead")
        );

        // Act – perform a deep copy using null ReadOptions / WriteOptions
        Employee copy = JsonIo.deepCopy(original, null, null);

        // Assert – the copy is a different instance but equal in content
        assertNotSame("deepCopy should return a new instance", original, copy);
        assertEquals("deepCopy should preserve object equality", original, copy);

        // Mutate the copy and verify the original remains unchanged (deep copy semantics)
        copy.name = "Jane Smith";
        copy.id = 99;
        copy.address.city = "Los Angeles";
        copy.tags = Arrays.asList("manager");

        // Original fields must stay as they were
        assertEquals("Original name must stay unchanged", "John Doe", original.name);
        assertEquals("Original id must stay unchanged", 42, original.id);
        assertEquals("Original address city must stay unchanged", "New York", original.address.city);
        assertEquals("Original tags must stay unchanged",
                Arrays.asList("engineer", "team‑lead"), original.tags);
    }
}
