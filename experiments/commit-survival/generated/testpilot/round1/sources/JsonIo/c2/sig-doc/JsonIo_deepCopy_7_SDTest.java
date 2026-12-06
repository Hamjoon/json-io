package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SDTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Person {
        private String name;
        private int age;
        private List<Person> friends = new ArrayList<>();

        public Person() { }                     // required for JsonIo deserialization
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public void addFriend(Person p) {
            friends.add(p);
        }

        // Getters / setters (used by JsonIo via reflection)
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
        public List<Person> getFriends() { return friends; }
        public void setFriends(List<Person> friends) { this.friends = friends; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person person = (Person) o;
            return age == person.age &&
                    Objects.equals(name, person.name) &&
                    Objects.equals(friends, person.friends);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age, friends);
        }
    }

    @Test
    public void testDeepCopy() {
        // Build an object graph
        Person alice = new Person("Alice", 30);
        Person bob   = new Person("Bob",   28);
        Person carol = new Person("Carol", 25);
        alice.addFriend(bob);
        alice.addFriend(carol);
        bob.addFriend(carol); // create a nested reference

        // Perform deep copy with default options (null)
        Person copy = JsonIo.deepCopy(alice, (ReadOptions) null, (WriteOptions) null);

        // Verify that a new instance was created
        assertNotSame("Deep copy should produce a different instance", alice, copy);

        // Verify structural equality
        assertEquals("Deep copy should be equal in content", alice, copy);

        // Verify that nested objects are also distinct instances
        assertNotSame("Nested friend should be a different instance", alice.getFriends().get(0), copy.getFriends().get(0));
        assertEquals("Nested friend should be equal in content", alice.getFriends().get(0), copy.getFriends().get(0));

        // Mutate the copy and ensure original is unchanged
        copy.setName("Alicia");
        copy.getFriends().get(0).setAge(99);
        assertNotEquals("Changing copy's name must not affect original", alice.getName(), copy.getName());
        assertNotEquals("Changing copy's nested friend age must not affect original",
                alice.getFriends().get(0).getAge(), copy.getFriends().get(0).getAge());

        // Ensure the original graph remains intact
        assertEquals("Original name should stay the same", "Alice", alice.getName());
        assertEquals("Original friend's age should stay the same", 28, alice.getFriends().get(0).getAge());
    }
}
