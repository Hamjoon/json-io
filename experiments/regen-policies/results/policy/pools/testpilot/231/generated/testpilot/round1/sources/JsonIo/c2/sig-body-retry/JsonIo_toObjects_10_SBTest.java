package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toObjects_10_SBTest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;

        // Needed for Json-io to instantiate via reflection
        public Person() { }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age && (name == null ? p.name == null : name.equals(p.name));
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testToObjects() {
        // Build a JsonObject that represents a Person instance.
        JsonObject jsonObject = new JsonObject();
        // Json-io uses the special "@type" key to store the fully‑qualified class name.
        jsonObject.put("@type", Person.class.getName());
        jsonObject.put("name", "Alice");
        jsonObject.put("age", 30);

        // Use the default read options (an empty ReadOptions instance).
        ReadOptions readOptions = new ReadOptions();

        // Convert the JsonObject back to a Person instance.
        Person result = JsonIo.toObjects(jsonObject, readOptions, Person.class);

        // Verify that the conversion succeeded and the fields are correctly populated.
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);

        // Additionally, verify that the returned object is equal to a manually constructed Person.
        Person expected = new Person();
        expected.name = "Alice";
        expected.age = 30;
        assertEquals("Deserialized Person should equal expected instance", expected, result);
    }
}
