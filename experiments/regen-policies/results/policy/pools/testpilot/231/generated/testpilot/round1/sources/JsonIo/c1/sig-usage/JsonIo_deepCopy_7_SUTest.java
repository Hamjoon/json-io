package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SUTest {

    // Simple POJO hierarchy used for the deep‑copy test
    public static class Employee {
        public String name;
        public int id;
        public List<String> skills;
        public Address address;

        public Employee() { }

        public Employee(String name, int id, List<String> skills, Address address) {
            this.name = name;
            this.id = id;
            this.skills = skills;
            this.address = address;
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
    }

    @Test
    public void testDeepCopy() {
        // ----- arrange -------------------------------------------------------
        List<String> skillList = new ArrayList<>();
        skillList.add("Java");
        skillList.add("SQL");

        Address originalAddress = new Address("New York", "5th Avenue");
        Employee original = new Employee("John Doe", 42, skillList, originalAddress);

        // ----- act -----------------------------------------------------------
        // deepCopy with null ReadOptions and WriteOptions (the typical usage)
        Employee copy = (Employee) JsonIo.deepCopy(original, (ReadOptions) null, (WriteOptions) null);

        // ----- assert --------------------------------------------------------
        // 1. copy is a different instance
        assertNotSame("The copy should be a different object reference", original, copy);

        // 2. primitive and immutable fields are equal
        assertEquals("Name should be copied", original.name, copy.name);
        assertEquals("Id should be copied", original.id, copy.id);

        // 3. mutable fields are deep‑copied (different instances but equal content)
        assertNotSame("Skills list should be a different instance", original.skills, copy.skills);
        assertEquals("Skills content should be equal", original.skills, copy.skills);

        assertNotSame("Address should be a different instance", original.address, copy.address);
        assertEquals("City should be copied", original.address.city, copy.address.city);
        assertEquals("Street should be copied", original.address.street, copy.address.street);

        // 4. Mutating the copy must NOT affect the original
        copy.name = "Jane Smith";
        copy.skills.add("Python");
        copy.address.city = "Los Angeles";

        assertEquals("Original name must stay unchanged", "John Doe", original.name);
        assertFalse("Original skills must not contain the new skill", original.skills.contains("Python"));
        assertEquals("Original city must stay unchanged", "New York", original.address.city);

        // 5. Passing a null source should return null (edge case)
        assertNull("deepCopy(null, ...) must return null", JsonIo.deepCopy(null, (ReadOptions) null, (WriteOptions) null));
    }
}
