package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonIo_deepCopy_7_SDUTest {

    /** Simple POJO used for deep‑copy verification. */
    static class Person {
        private String name;
        private int age;
        private Address address;
        private List<String> tags;
        private Map<String, Integer> scores;

        public Person() { } // needed for deserialization

        public Person(String name, int age, Address address,
                      List<String> tags, Map<String, Integer> scores) {
            this.name = name;
            this.age = age;
            this.address = address;
            this.tags = tags;
            this.scores = scores;
        }

        // getters / setters (used by JsonIo via reflection)
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
        public Address getAddress() { return address; }
        public void setAddress(Address address) { this.address = address; }
        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = tags; }
        public Map<String, Integer> getScores() { return scores; }
        public void setScores(Map<String, Integer> scores) { this.scores = scores; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age &&
                    Objects.equals(name, p.name) &&
                    Objects.equals(address, p.address) &&
                    Objects.equals(tags, p.tags) &&
                    Objects.equals(scores, p.scores);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age, address, tags, scores);
        }
    }

    static class Address {
        private String city;

        public Address() { }

        public Address(String city) { this.city = city; }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Address)) return false;
            Address a = (Address) o;
            return Objects.equals(city, a.city);
        }

        @Override
        public int hashCode() {
            return Objects.hash(city);
        }
    }

    @Test
    public void testDeepCopy() {
        // ----- arrange -----
        Address addr = new Address("Springfield");
        List<String> tags = new ArrayList<>(Arrays.asList("engineer", "blogger"));
        Map<String, Integer> scores = new HashMap<>();
        scores.put("math", 95);
        scores.put("science", 88);
        Person original = new Person("John Doe", 42, addr, tags, scores);

        // ----- act -----
        Person copy = JsonIo.deepCopy(original, null, null);

        // ----- assert -----
        // copy is a new instance
        assertNotNull("deepCopy should not return null for non‑null source", copy);
        assertNotSame("deepCopy must return a different object reference", original, copy);

        // fields are equal
        assertEquals("Copied object should be equal to original", original, copy);

        // nested objects are also deep‑copied (different references)
        assertNotSame("Address should be deep‑copied", original.getAddress(), copy.getAddress());
        assertEquals("Address content must be equal", original.getAddress(), copy.getAddress());

        // collections are deep‑copied
        assertNotSame("Tags list should be deep‑copied", original.getTags(), copy.getTags());
        assertEquals("Tags list content must be equal", original.getTags(), copy.getTags());

        assertNotSame("Scores map should be deep‑copied", original.getScores(), copy.getScores());
        assertEquals("Scores map content must be equal", original.getScores(), copy.getScores());

        // Mutate original and verify copy stays unchanged
        original.setName("Jane Smith");
        original.getAddress().setCity("Shelbyville");
        original.getTags().add("gamer");
        original.getScores().put("history", 77);

        assertEquals("Copy's name must remain unchanged", "John Doe", copy.getName());
        assertEquals("Copy's city must remain unchanged", "Springfield", copy.getAddress().getCity());
        assertFalse("Copy's tags must not contain newly added element", copy.getTags().contains("gamer"));
        assertFalse("Copy's scores must not contain newly added entry", copy.getScores().containsKey("history"));

        // ----- null source test -----
        Person nullCopy = JsonIo.deepCopy(null, null, null);
        assertNull("deepCopy should return null when source is null", nullCopy);
    }
}
