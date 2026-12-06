package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonIo_deepCopy_7_SBDUTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Employee {
        private String name;
        private int id;
        private List<String> skills;
        private Department department;

        public Employee() { } // needed for JsonIo deserialization

        public Employee(String name, int id, List<String> skills, Department department) {
            this.name = name;
            this.id = id;
            this.skills = skills;
            this.department = department;
        }

        // getters / setters (used by JsonIo via reflection)
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public List<String> getSkills() { return skills; }
        public void setSkills(List<String> skills) { this.skills = skills; }

        public Department getDepartment() { return department; }
        public void setDepartment(Department department) { this.department = department; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee e = (Employee) o;
            return id == e.id &&
                   Objects.equals(name, e.name) &&
                   Objects.equals(skills, e.skills) &&
                   Objects.equals(department, e.department);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, id, skills, department);
        }
    }

    /** Nested POJO to ensure deep graph copying. */
    public static class Department {
        private String deptName;
        private Map<String, Integer> budgetByYear;

        public Department() { }

        public Department(String deptName, Map<String, Integer> budgetByYear) {
            this.deptName = deptName;
            this.budgetByYear = budgetByYear;
        }

        public String getDeptName() { return deptName; }
        public void setDeptName(String deptName) { this.deptName = deptName; }

        public Map<String, Integer> getBudgetByYear() { return budgetByYear; }
        public void setBudgetByYear(Map<String, Integer> budgetByYear) { this.budgetByYear = budgetByYear; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Department)) return false;
            Department d = (Department) o;
            return Objects.equals(deptName, d.deptName) &&
                   Objects.equals(budgetByYear, d.budgetByYear);
        }

        @Override
        public int hashCode() {
            return Objects.hash(deptName, budgetByYear);
        }
    }

    @Test
    public void testDeepCopy() {
        // Build original object graph
        Department dept = new Department("Engineering",
                new HashMap<String, Integer>() {{
                    put("2022", 1_000_000);
                    put("2023", 1_200_000);
                }});
        Employee original = new Employee("Alice", 42,
                new ArrayList<>(Arrays.asList("Java", "Kotlin")),
                dept);

        // Perform deep copy with default (null) options
        Employee copy = JsonIo.deepCopy(original, null, null);

        // Basic sanity checks
        assertNotNull("Copy should not be null", copy);
        assertNotSame("Copy must be a different instance", original, copy);
        assertEquals("Copy should be equal in content", original, copy);
        assertEquals("Copy class must match original class", Employee.class, copy.getClass());

        // Mutate original and verify copy stays unchanged
        original.setName("Bob");
        original.getSkills().add("Scala");
        original.getDepartment().setDeptName("Research");
        original.getDepartment().getBudgetByYear().put("2024", 1_500_000);

        // The copy must retain the original values
        assertEquals("Copy name should remain unchanged", "Alice", copy.getName());
        assertFalse("Copy skills list should not contain newly added skill",
                copy.getSkills().contains("Scala"));
        assertEquals("Copy department name should remain unchanged",
                "Engineering", copy.getDepartment().getDeptName());
        assertFalse("Copy budget map should not contain new year entry",
                copy.getDepartment().getBudgetByYear().containsKey("2024"));

        // Verify that null source returns null
        assertNull("deepCopy(null, ...) must return null", JsonIo.deepCopy(null, null, null));
    }
}
