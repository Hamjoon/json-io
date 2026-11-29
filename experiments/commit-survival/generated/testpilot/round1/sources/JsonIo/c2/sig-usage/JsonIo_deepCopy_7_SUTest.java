package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SUTest {

    // Simple POJO used for the deep‑copy test
    public static class Employee {
        private String name;
        private int id;
        private List<String> skills;
        private Address address;

        public Employee() { }

        public Employee(String name, int id, List<String> skills, Address address) {
            this.name = name;
            this.id = id;
            this.skills = skills;
            this.address = address;
        }

        // getters / setters (generated)
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public List<String> getSkills() { return skills; }
        public void setSkills(List<String> skills) { this.skills = skills; }

        public Address getAddress() { return address; }
        public void setAddress(Address address) { this.address = address; }
    }

    public static class Address {
        private String city;
        private String street;

        public Address() { }

        public Address(String city, String street) {
            this.city = city;
            this.street = street;
        }

        // getters / setters (generated)
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }
    }

    @Test
    public void testDeepCopy() {
        // Arrange – create a populated Employee instance
        List<String> skills = new ArrayList<>();
        skills.add("Java");
        skills.add("JSON");
        Address address = new Address("Springfield", "742 Evergreen Terrace");
        Employee original = new Employee("Homer Simpson", 42, skills, address);

        // Act – perform a deep copy using JsonIo (null options = defaults)
        Employee copy = (Employee) JsonIo.deepCopy(original, (ReadOptions) null, (WriteOptions) null);

        // Assert – the copy is a different instance
        assertNotSame("Copy should be a different object reference", original, copy);

        // Assert – primitive and immutable fields are equal
        assertEquals("Name should be equal", original.getName(), copy.getName());
        assertEquals("Id should be equal", original.getId(), copy.getId());

        // Assert – mutable collection is deep‑copied (different list instance, same content)
        assertNotSame("Skills list should be a different instance", original.getSkills(), copy.getSkills());
        assertEquals("Skills content should be equal", original.getSkills(), copy.getSkills());

        // Assert – nested object is deep‑copied (different instance, same content)
        assertNotSame("Address should be a different object reference", original.getAddress(), copy.getAddress());
        assertEquals("City should be equal", original.getAddress().getCity(), copy.getAddress().getCity());
        assertEquals("Street should be equal", original.getAddress().getStreet(), copy.getAddress().getStreet());

        // Mutate the original and verify the copy remains unchanged
        original.setName("Marge Simpson");
        original.getSkills().add("Cooking");
        original.getAddress().setCity("Shelbyville");

        assertEquals("Copy's name must remain unchanged after original mutation", "Homer Simpson", copy.getName());
        assertFalse("Copy's skills list must not contain newly added skill", copy.getSkills().contains("Cooking"));
        assertEquals("Copy's address city must remain unchanged after original mutation",
                "Springfield", copy.getAddress().getCity());
    }
}
