package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedFields(Class, java.util.Collection)}.
 */
public class WriteOptionsBuilder_addExcludedFields_39_SDTest {

    /** Simple POJO used for serialization tests. */
    public static class Person {
        public String name;
        public int age;
        public String secret;

        public Person(String name, int age, String secret) {
            this.name = name;
            this.age = age;
            this.secret = secret;
        }
    }

    @Test
    public void testAddExcludedFields() {
        // Arrange: create a person instance with all fields populated
        Person p = new Person("Alice", 30, "myPassword");

        // Build WriteOptions that exclude the "secret" field for Person.class
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(Person.class, Collections.singleton("secret"));
        WriteOptions options = builder.build();

        // Act: serialize the object using the options
        // JsonWriter provides a toJson method that accepts WriteOptions.
        String json = JsonWriter.toJson(p, options);

        // Assert: the JSON must contain name and age, but must NOT contain the secret field/value
        assertThat("JSON should contain the name field", json, containsString("\"name\""));
        assertThat("JSON should contain the age field", json, containsString("\"age\""));
        assertThat("JSON should NOT contain the secret field", json, not(containsString("secret")));
        assertThat("JSON should NOT contain the secret value", json, not(containsString("myPassword")));
    }
}
