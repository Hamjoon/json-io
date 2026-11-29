package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonIo_deepCopy_7_SBDUTest {

    // Simple POJO used for deep‑copy verification
    public static class Employee {
        private String name;
        private int age;
        private List<String> friends;

        public Employee() { } // needed for JsonIo deserialization

        public Employee(String name, int age) {
            this.name = name;
            this.age = age;
            this.friends = new ArrayList<>();
        }

        // getters / setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        public List<String> getFriends() { return friends; }
        public void setFriends(List<String> friends) { this.friends = friends; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee employee = (Employee) o;
            return age == employee.age &&
                    Objects.equals(name, employee.name) &&
                    Objects.equals(friends, employee.friends);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age, friends);
        }
    }

    @Test
    public void testDeepCopy() {
        // ----- 1. Normal deep copy -----
        Employee original = new Employee("Alice", 30);
        original.getFriends().addAll(Arrays.asList("Bob", "Carol"));

        // deepCopy with default (null) options
        Employee copy = JsonIo.deepCopy(original, null, null);

        // Verify a new instance was created
        assertNotSame("Deep copy should produce a different object reference", original, copy);
        // Verify content equality
        assertEquals("Deep copy should preserve field values", original, copy);
        // Verify mutable collections are also deep‑copied
        assertNotSame("Friends list should be a different instance", original.getFriends(), copy.getFriends());

        // Mutate original after copy and ensure copy stays unchanged
        original.setName("Alicia");
        original.getFriends().add("Dave");

        assertNotEquals("Changing original name must not affect copy", original.getName(), copy.getName());
        assertFalse("Copy's friends list must not contain newly added element", copy.getFriends().contains("Dave"));
        assertEquals("Copy's name should remain the original value", "Alice", copy.getName());

        // ----- 2. Null source handling -----
        assertNull("deepCopy(null, ...) must return null", JsonIo.deepCopy(null, null, null));
    }
}
