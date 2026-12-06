package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.options.ReadOptions;
import com.cedarsoftware.io.options.WriteOptions;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_STest {

    // Simple POJO used for the deep‑copy test
    public static class Person {
        public String name;
        public int age;
        public List<String> tags;
        public Address address;

        public Person() { }

        public Person(String name, int age, List<String> tags, Address address) {
            this.name = name;
            this.age = age;
            this.tags = tags;
            this.address = address;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age &&
                    (name == null ? p.name == null : name.equals(p.name)) &&
                    (tags == null ? p.tags == null : tags.equals(p.tags)) &&
                    (address == null ? p.address == null : address.equals(p.address));
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            result = 31 * result + (tags != null ? tags.hashCode() : 0);
            result = 31 * result + (address != null ? address.hashCode() : 0);
            return result;
        }
    }

    public static class Address {
        public String city;

        public Address() { }

        public Address(String city) {
            this.city = city;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Address)) return false;
            Address a = (Address) o;
            return city == null ? a.city == null : city.equals(a.city);
        }

        @Override
        public int hashCode() {
            return city != null ? city.hashCode() : 0;
        }
    }

    @Test
    public void testDeepCopy() {
        // Arrange – create a complex object graph
        List<String> tags = new ArrayList<>();
        tags.add("friend");
        tags.add("colleague");
        Address address = new Address("New York");
        Person original = new Person("Alice", 30, tags, address);

        // Act – deep copy using default read/write options
        Person copy = JsonIo.deepCopy(original, ReadOptions.DEFAULT, WriteOptions.DEFAULT);

        // Assert – copy is a different instance but equal in content
        assertNotSame("The copy should be a different instance", original, copy);
        assertEquals("The copy should be equal to the original", original, copy);

        // Assert – mutable collections are deep‑copied
        assertNotSame("The tags list should be a different instance", original.tags, copy.tags);
        assertEquals("The tags list contents should be equal", original.tags, copy.tags);

        // Mutate the copy and verify the original stays unchanged
        copy.tags.add("newTag");
        copy.address.city = "Los Angeles";

        assertFalse("Original tags list should not contain the new element", original.tags.contains("newTag"));
        assertEquals("Original address city should remain unchanged", "New York", original.address.city);
        assertEquals("Copy address city should reflect the mutation", "Los Angeles", copy.address.city);
    }
}
