package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
public class JsonWriter_writeObject_15_SDTest {

    /** Simple POJO used for serialization tests. */
    public static class Person {
        public String name;
        public int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWriteObject() throws IOException {
        // -------------------------------------------------
        // 1. writeObject with type information and full object
        // -------------------------------------------------
        Person p = new Person("Alice", 25);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jw = new JsonWriter(baos);
        jw.writeObject(p, true, false);
        String json = baos.toString(StandardCharsets.UTF_8.name());

        // basic structural checks
        assertThat(json, Matchers.containsString("@type"));
        assertThat(json, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(json, Matchers.containsString("\"age\":25"));
        // the @type value must be the fully‑qualified class name
        assertThat(json, Matchers.containsString(Person.class.getName()));

        // -------------------------------------------------
        // 2. writeObject without type information
        // -------------------------------------------------
        baos = new ByteArrayOutputStream();
        jw = new JsonWriter(baos);
        jw.writeObject(p, false, false);
        json = baos.toString(StandardCharsets.UTF_8.name());

        assertThat(json, Matchers.not(Matchers.containsString("@type")));
        assertThat(json, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(json, Matchers.containsString("\"age\":25"));

        // -------------------------------------------------
        // 3. writeObject with bodyOnly = true (no surrounding braces)
        // -------------------------------------------------
        baos = new ByteArrayOutputStream();
        jw = new JsonWriter(baos);
        jw.writeObject(p, true, true);
        json = baos.toString(StandardCharsets.UTF_8.name());

        // bodyOnly should omit the outermost braces
        assertThat(json, Matchers.not(Matchers.startsWith("{")));
        assertThat(json, Matchers.not(Matchers.endsWith("}")));
        // but still contain the fields and type information
        assertThat(json, Matchers.containsString("@type"));
        assertThat(json, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(json, Matchers.containsString("\"age\":25"));
    }
}
