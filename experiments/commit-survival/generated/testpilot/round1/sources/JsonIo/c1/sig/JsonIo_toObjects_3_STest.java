package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toObjects_3_STest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for JsonIo deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToObjects() {
        // Arrange – a JSON representation of a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Act – deserialize using JsonIo.toObjects with default (null) ReadOptions
        Person result = JsonIo.toObjects(json, (ReadOptions) null, Person.class);

        // Assert – the resulting object should match the expected state
        assertNotNull("Deserialized object must not be null", result);
        assertThat("Name should be deserialized correctly", result.name, is("Alice"));
        assertThat("Age should be deserialized correctly", result.age, is(30));
    }
}
