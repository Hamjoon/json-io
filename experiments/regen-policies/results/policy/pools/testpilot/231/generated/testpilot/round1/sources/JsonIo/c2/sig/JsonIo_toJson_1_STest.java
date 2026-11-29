package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toJson_1_STest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for deserialization
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create a test object and configure WriteOptions to omit the @type metadata
        Person original = new Person("John", 30);
        WriteOptions options = WriteOptions.builder()
                                           .writeRootClassName(false) // produce clean JSON without type info
                                           .build();

        // Act – serialize the object using the overloaded toJson method
        String json = JsonIo.toJson(original, options);

        // Assert – deserialize back and verify the data round‑trips correctly
        Person roundTrip = JsonIo.fromJson(json, Person.class);
        assertNotNull("Deserialized object should not be null", roundTrip);
        assertEquals("Name should be preserved through serialization", original.name, roundTrip.name);
        assertEquals("Age should be preserved through serialization", original.age, roundTrip.age);
    }
}
