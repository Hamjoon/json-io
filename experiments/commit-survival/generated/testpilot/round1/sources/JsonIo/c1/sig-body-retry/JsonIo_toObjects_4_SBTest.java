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
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static org.junit.Assert.*;

public class JsonIo_toObjects_4_SBTest {

    /** Simple POJO used for serialization / deserialization round‑trip. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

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
    }

    @Test
    public void testToObjects() throws IOException {
        // Arrange – create a Person, serialize it to JSON, and wrap the JSON in an InputStream.
        Person original = new Person("Alice", 30);

        // JsonIo requires a WriteOptions instance; use the default builder.
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOptions);

        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Use a ReadOptions that requests the stream be closed after reading.
        ReadOptions options = new ReadOptionsBuilder()
                                    .withCloseStream(true)
                                    .build();

        // Act – deserialize the JSON back into a Person instance.
        Person result = JsonIo.toObjects(in, options, Person.class);

        // Assert – the deserialized object must be equal to the original.
        assertEquals("Deserialized object should equal the original", original, result);

        // Additionally verify that the InputStream has been closed (available() should throw IOException).
        try {
            in.available();
            fail("Expected IOException because the InputStream should be closed");
        } catch (IOException expected) {
            // Expected path – stream is closed.
        }
    }
}
