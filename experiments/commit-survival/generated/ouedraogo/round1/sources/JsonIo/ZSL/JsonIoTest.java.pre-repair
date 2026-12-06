package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonIoTest {

    /** Simple POJO used for serialization / deserialization tests. */
    public static class Person {
        private String name;
        private int age;

        // Default constructor needed for deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // getters / setters (used by json‑io via reflection)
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
    }

    @Test
    public void testToJsonStringSimple() {
        Person p = new Person("Alice", 30);
        // pass null WriteOptions – should use defaults
        String json = JsonIo.toJson(p, null);
        assertNotNull(json);
        assertThat(json, containsString("\"name\""));
        assertThat(json, containsString("\"Alice\""));
        assertThat(json, containsString("\"age\""));
        assertThat(json, containsString("30"));
    }

    @Test
    public void testToJsonOutputStreamCloseOption() throws Exception {
        Person p = new Person("Bob", 45);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // closeStream = false, so the stream should remain open after the call
        WriteOptions opts = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        JsonIo.toJson(baos, p, opts);
        // stream must still be usable – write something more
        baos.write("\n".getBytes(StandardCharsets.UTF_8));
        String result = baos.toString(StandardCharsets.UTF_8.name());

        assertThat(result, containsString("\"Bob\""));
        assertThat(result, containsString("\n"));
    }

    @Test
    public void testToObjectsFromString() {
        Person original = new Person("Carol", 22);
        String json = JsonIo.toJson(original, null);
        Person restored = JsonIo.toObjects(json, null, Person.class);
        assertEquals(original, restored);
    }

    @Test
    public void testToObjectsFromInputStream() {
        Person original = new Person("Dave", 55);
        String json = JsonIo.toJson(original, null);
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        Person restored = JsonIo.toObjects(in, null, Person.class);
        assertEquals(original, restored);
    }

    @Test
    public void testToObjectsFromJsonObject() {
        // First, read JSON as native JsonObject (Map‑of‑Map)
        Person original = new Person("Eve", 40);
        String json = JsonIo.toJson(original, null);
        ReadOptions readOpts = new ReadOptionsBuilder()
                .returnAsNativeJsonObjects()
                .build();

        JsonObject jsonObject = JsonIo.toObjects(json, readOpts, JsonObject.class);
        assertNotNull(jsonObject);
        assertTrue(jsonObject.isMap());

        // Now convert the JsonObject back to a Person instance
        Person restored = JsonIo.toObjects(jsonObject, null, Person.class);
        assertEquals(original, restored);
    }

    @Test
    public void testFormatJson() {
        String compact = "{\"x\":1,\"y\":2}";
        String pretty = JsonIo.formatJson(compact);
        assertNotNull(pretty);
        // pretty printed JSON should contain line breaks and indentation
        assertThat(pretty, containsString("\n"));
        assertThat(pretty, containsString("  "));
        // Verify that pretty version still contains the original data
        assertThat(pretty, containsString("\"x\""));
        assertThat(pretty, containsString("\"y\""));
        assertThat(pretty, containsString("1"));
        assertThat(pretty, containsString("2"));
    }

    @Test
    public void testDeepCopy() {
        Person original = new Person("Frank", 27);
        // Use default options for both read and write
        Person copy = JsonIo.deepCopy(original, null, null);
        assertNotNull(copy);
        assertEquals(original, copy);
        assertNotSame(original, copy);
    }

    @Test
    public void testDeepCopyNull() {
        Object copy = JsonIo.deepCopy(null, null, null);
        assertNull(copy);
    }

    @Test
    public void testGetReadOptionsBuilder() {
        Map<String, Object> map = new HashMap<>();
        map.put(JsonIo.DATE_FORMAT, "yyyy-MM-dd");
        map.put(JsonIo.TYPE, Boolean.TRUE);
        map.put(JsonIo.PRETTY_PRINT, Boolean.TRUE);
        map.put("CUSTOM_KEY", "customValue");

        ReadOptionsBuilder builder = JsonIo.getReadOptionsBuilder(map);
        assertNotNull(builder);
        ReadOptions opts = builder.build();

        // Verify that the custom option is stored and retrievable
        assertEquals("customValue", opts.getCustomOption("CUSTOM_KEY"));

        // Verify that prettyPrint flag is honoured (it influences WriteOptions, not ReadOptions,
        // but the builder should have recorded the custom option)
        // As we cannot directly inspect prettyPrint on ReadOptions, we just ensure no exception.
    }

    @Test
    public void testGetWriteOptionsBuilder() {
        Map<String, Object> map = new HashMap<>();
        map.put(JsonIo.DATE_FORMAT, "yyyy-MM-dd");
        map.put(JsonIo.TYPE, Boolean.TRUE);          // show type info always
        map.put(JsonIo.PRETTY_PRINT, Boolean.TRUE); // pretty print
        map.put(JsonIo.SHORT_META_KEYS, Boolean.TRUE);
        map.put("CUSTOM_WRITE_KEY", "writeValue");

        WriteOptionsBuilder builder = JsonIo.getWriteOptionsBuilder(map);
        assertNotNull(builder);
        WriteOptions opts = builder.build();

        // Verify that custom option is present
        assertEquals("writeValue", opts.getCustomOption("CUSTOM_WRITE_KEY"));

        // Verify that prettyPrint flag is active
        assertTrue(opts.isPrettyPrint());

        // Verify that short meta‑keys flag is active
        assertTrue(opts.isShortMetaKeys());
    }

    @Test
    public void testMainMethodExecutesWithoutError() {
        // Capture System.out to ensure the main method runs
        java.io.PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(baos));
        try {
            JsonIo.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }
        String output = baos.toString(StandardCharsets.UTF_8);
        assertThat(output, containsString("json-io supported conversions"));
    }
}
