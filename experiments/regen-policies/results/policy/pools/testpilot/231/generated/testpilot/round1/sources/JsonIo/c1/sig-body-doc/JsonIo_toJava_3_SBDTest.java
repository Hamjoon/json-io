package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toJava_3_SBDTest {

    /**
     * Simple POJO used for JSON deserialization in the test.
     */
    public static class Person {
        private String name;
        private int age;

        // Default constructor required by JsonIo
        public Person() {
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }
    }

    @Test
    public void testToJava() {
        // JSON that matches the Person POJO
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Use the default ReadOptions by passing null
        Person result = JsonIo.toJava(json, null).asClass(Person.class);

        // Verify that the object was created and fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.getName());
        assertEquals("Age should be deserialized correctly", 30, result.getAge());
    }
}
