package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#writeImpl(Object, boolean)}.
 */
public class JsonWriter_writeImpl_13_STest {

    /**
     * Verifies that {@code writeImpl} correctly serialises an object both with and without
     * explicit type information. The JSON output is examined for the presence (or absence)
     * of the Cedar‑JSON type marker {@code "@type"} and for the expected field values.
     */
    @Test
    public void testWriteImpl() throws Exception {
        // --- arrange ---------------------------------------------------------
        Person alice = new Person("Alice", 30);

        // writer that will capture the JSON output (type information included)
        ByteArrayOutputStream baosWithType = new ByteArrayOutputStream();
        JsonWriter writerWithType = new JsonWriter(baosWithType);

        // writer that will capture the JSON output (type information omitted)
        ByteArrayOutputStream baosWithoutType = new ByteArrayOutputStream();
        JsonWriter writerWithoutType = new JsonWriter(baosWithoutType);

        // --- act -------------------------------------------------------------
        // 1. Write with explicit type information
        writerWithType.writeImpl(alice, true);
        // 2. Write without explicit type information
        writerWithoutType.writeImpl(alice, false);

        String jsonWithType = baosWithType.toString(StandardCharsets.UTF_8.name());
        String jsonWithoutType = baosWithoutType.toString(StandardCharsets.UTF_8.name());

        // --- assert ----------------------------------------------------------
        // The JSON with type should contain the Cedar‑JSON type marker and the field values.
        assertThat("JSON with type should contain the @type marker",
                jsonWithType, Matchers.containsString("@type"));
        assertThat("JSON with type should contain the name field",
                jsonWithType, Matchers.containsString("\"name\":\"Alice\""));
        assertThat("JSON with type should contain the age field",
                jsonWithType, Matchers.containsString("\"age\":30"));

        // The JSON without type should NOT contain the @type marker but still contain the fields.
        assertThat("JSON without type must NOT contain the @type marker",
                jsonWithoutType, Matchers.not(Matchers.containsString("@type")));
        assertThat("JSON without type should contain the name field",
                jsonWithoutType, Matchers.containsString("\"name\":\"Alice\""));
        assertThat("JSON without type should contain the age field",
                jsonWithoutType, Matchers.containsString("\"age\":30"));
    }

    // -----------------------------------------------------------------------
    // Simple POJO used for the test.  It must be public so that JsonWriter can
    // reflectively access its fields.
    // -----------------------------------------------------------------------
    public static class Person {
        private String name;
        private int age;

        // No‑arg constructor required by the library for deserialization (not used here)
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters / setters – JsonWriter uses reflection, but they are useful for
        // readability and potential future tests.
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
    }
}
