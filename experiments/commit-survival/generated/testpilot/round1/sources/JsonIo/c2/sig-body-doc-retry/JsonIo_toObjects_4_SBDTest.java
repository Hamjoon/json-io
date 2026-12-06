package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

import static org.junit.Assert.*;

public class JsonIo_toObjects_4_SBDTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        private String name;
        private int age;

        // No‑arg constructor required for JsonIo deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // getters / setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person person = (Person) o;
            return age == person.age && Objects.equals(name, person.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }

        @Override
        public String toString() {
            return "Person{name='" + name + '\'' + ", age=" + age + '}';
        }
    }

    @Test
    public void testToObjects() throws IOException {
        // ------------------------------------------------------------
        // 1. Prepare a JSON representation of a Person instance.
        // ------------------------------------------------------------
        Person original = new Person("Ada Lovelace", 36);
        // JsonIo now requires explicit WriteOptions; use the default builder.
        String json = JsonIo.toJson(original, WriteOptions.builder().build());
        byte[] bytes = json.getBytes("UTF-8");

        // ------------------------------------------------------------
        // 2. Verify normal behaviour (null ReadOptions => default, stream closed)
        // ------------------------------------------------------------
        InputStream inDefault = new ByteArrayInputStream(bytes);
        Person fromDefault = JsonIo.toObjects(inDefault, null, Person.class);
        assertEquals("Deserialized object must equal the original", original, fromDefault);

        // after the call the stream should be closed (default closeStream = true)
        try {
            inDefault.read(); // any read attempt must fail
            fail("Expected IOException because the stream should have been closed");
        } catch (IOException expected) {
            // expected path
        }

        // ------------------------------------------------------------
        // 3. Verify behaviour when closeStream is explicitly disabled.
        // ------------------------------------------------------------
        ReadOptions opts = new ReadOptionsBuilder()
                .closeStream(false)          // keep the stream open after reading
                .build();

        InputStream inOpen = new ByteArrayInputStream(bytes);
        Person fromOpen = JsonIo.toObjects(inOpen, opts, Person.class);
        assertEquals("Deserialized object must equal the original (open stream case)", original, fromOpen);

        // the stream must still be readable – we read the remaining bytes (should be empty)
        int remaining = inOpen.read();
        assertEquals("Stream should not be closed; reading after deserialization should return -1 (EOF)", -1, remaining);
    }
}
