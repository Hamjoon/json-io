package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SDUTest {

    /**
     * Simple POJO used for the deep‑copy test.
     */
    public static class Employee {
        private String name;
        private Employee manager;
        private List<Employee> subordinates = new ArrayList<>();

        public Employee() { }

        public Employee(String name) {
            this.name = name;
        }

        // getters / setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public Employee getManager() { return manager; }
        public void setManager(Employee manager) { this.manager = manager; }

        public List<Employee> getSubordinates() { return subordinates; }
        public void setSubordinates(List<Employee> subordinates) { this.subordinates = subordinates; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee that = (Employee) o;
            // Only compare name for simplicity – the graph structure is verified separately.
            return name != null ? name.equals(that.name) : that.name == null;
        }

        @Override
        public int hashCode() {
            return name != null ? name.hashCode() : 0;
        }
    }

    @Test
    public void testDeepCopy() {
        // Build a small object graph with a cycle:
        // Alice -> manager Bob
        // Bob   -> manager Alice
        // Alice's subordinates list contains Bob, Bob's subordinates list contains Alice
        Employee alice = new Employee("Alice");
        Employee bob   = new Employee("Bob");

        alice.setManager(bob);
        bob.setManager(alice);

        alice.setSubordinates(Arrays.asList(bob));
        bob.setSubordinates(Arrays.asList(alice));

        // Perform deep copy using default (null) options
        Employee copy = (Employee) JsonIo.deepCopy(alice, (ReadOptions) null, (WriteOptions) null);

        // Verify that the copy is a distinct instance
        assertNotSame("Copy should not be the same instance as the original", alice, copy);
        assertEquals("Copy should have the same name as the original", "Alice", copy.getName());

        // Verify manager relationship is preserved and distinct
        Employee copyBob = copy.getManager();
        assertNotSame("Manager copy should not be the same instance as original manager", bob, copyBob);
        assertEquals("Manager copy should have the same name as original manager", "Bob", copyBob.getName());

        // Verify the cyclic reference (Bob's manager points back to Alice copy)
        assertSame("Bob's manager in the copy should be the Alice copy (cycle preserved)",
                copy, copyBob.getManager());

        // Verify subordinates lists are deep‑copied and maintain the same structure
        List<Employee> aliceSubs = copy.getSubordinates();
        assertNotNull("Alice's subordinates list should not be null", aliceSubs);
        assertEquals("Alice should have exactly one subordinate", 1, aliceSubs.size());

        Employee copyBobFromSubs = aliceSubs.get(0);
        assertSame("Subordinate reference should be the same manager instance as earlier", copyBob, copyBobFromSubs);

        List<Employee> bobSubs = copyBob.getSubordinates();
        assertNotNull("Bob's subordinates list should not be null", bobSubs);
        assertEquals("Bob should have exactly one subordinate", 1, bobSubs.size());

        Employee copyAliceFromBobSubs = bobSubs.get(0);
        assertSame("Bob's subordinate should be the Alice copy (cycle preserved)", copy, copyAliceFromBobSubs);
    }
}
