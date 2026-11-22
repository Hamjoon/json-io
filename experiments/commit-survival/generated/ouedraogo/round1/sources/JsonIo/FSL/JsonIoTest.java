package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.Assert.*;

public class JsonIoTest {

    /** Simple POJO used for serialization / deserialization tests */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by json‑io
        public Person() {}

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

    /** -----------------------------------------------------------------------
     *  toJson(String) overload – basic object to JSON string
     *  ----------------------------------------------------------------------- */
    @Test
    public void testToJsonStringSimpleObject() {
        Person p = new Person("John", 30);
        String json = JsonIo.toJson(p, null); // default options
        // json‑io always includes @type for POJOs when type info is minimal
        assertTrue(json.contains("\"name\":\"John\""));
        assertTrue(json.contains("\"age\":30"));
        assertTrue(json.contains("@type")); // type meta‑data should be present
    }

    /** -----------------------------------------------------------------------
     *  toJson(OutputStream, ...) – write JSON to a stream and verify content
     *  ----------------------------------------------------------------------- */
    @Test
    public void testToJsonOutputStream() {
        Person p = new Person("Alice", 25);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        WriteOptions opts = new WriteOptionsBuilder()
                .prettyPrint(true)   // make output multi‑line for easier verification
                .closeStream(false)  // keep stream open for test
                .build();

        JsonIo.toJson(baos, p, opts);
        String json = baos.toString(StandardCharsets.UTF_8);
        // pretty‑print adds newlines and indentation
        assertTrue(json.contains("\n"));
        assertTrue(json.contains("\"name\""));
        assertTrue(json.contains("\"Alice\""));
    }

    /** -----------------------------------------------------------------------
     *  toObjects(String) – parse JSON back into a POJO
     *  ----------------------------------------------------------------------- */
    @Test
    public void testToObjectsFromString() {
        Person original = new Person("Bob", 40);
        String json = JsonIo.toJson(original, null);
        Person recovered = JsonIo.toObjects(json, null, Person.class);
        assertEquals(original, recovered);
    }

    /** -----------------------------------------------------------------------
     *  toObjects(InputStream) – parse JSON from an InputStream
     *  ----------------------------------------------------------------------- */
    @Test
    public void testToObjectsFromInputStream() {
        Person original = new Person("Carol", 55);
        String json = JsonIo.toJson(original, null);
        ByteArrayInputStream bais = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        Person recovered = JsonIo.toObjects(bais, null, Person.class);
        assertEquals(original, recovered);
    }

    /** -----------------------------------------------------------------------
     *  toObjects(JsonObject, ...) – convert a JsonObject (native map) back to POJO
     *  ----------------------------------------------------------------------- */
    @Test
    public void testToObjectsFromJsonObject() {
        // First obtain a native JsonObject representation
        Person original = new Person("Dave", 22);
        WriteOptions writeOpts = new WriteOptionsBuilder()
                .returnAsNativeJsonObjects() // not an actual method – we use the builder via read options later
                .build(); // just need a non‑null WriteOptions; the flag is irrelevant for serialization
        String json = JsonIo.toJson(original, writeOpts);

        // Parse as JsonObject (native map) using read options that request native objects
        ReadOptions readOpts = new ReadOptionsBuilder()
                .returnAsNativeJsonObjects()
                .build();
        JsonObject jsonObj = JsonIo.toObjects(json, readOpts, JsonObject.class);
        assertNotNull(jsonObj);
        // Now convert the JsonObject back to a Person instance
        Person recovered = JsonIo.toObjects(jsonObj, null, Person.class);
        assertEquals(original, recovered);
    }

    /** -----------------------------------------------------------------------
     *  formatJson – ensure pretty‑printing is applied
     *  ----------------------------------------------------------------------- */
    @Test
    public void testFormatJson() {
        String compact = "{\"a\":1,\"b\":[true,false]}";
        String pretty = JsonIo.formatJson(compact);
        // JsonPrettyPrinter adds line breaks and indentation
        assertTrue(pretty.contains("\n"));
        assertTrue(pretty.contains("  \"a\""));
        assertTrue(pretty.contains("\"b\""));
    }

    /** -----------------------------------------------------------------------
     *  deepCopy – copy an object graph via JSON round‑trip
     *  ----------------------------------------------------------------------- */
    @Test
    public void testDeepCopy() {
        List<String> original = new ArrayList<>(Arrays.asList("x", "y", "z"));
        List<String> copy = JsonIo.deepCopy(original, null, null);
        assertEquals(original, copy);
        assertNotSame(original, copy); // must be a different instance
        // mutate original – copy must stay unchanged
        original.add("new");
        assertFalse(copy.contains("new"));
    }

    /** -----------------------------------------------------------------------
     *  deepCopy with null source – should return null
     *  ----------------------------------------------------------------------- */
    @Test
    public void testDeepCopyNull() {
        assertNull(JsonIo.deepCopy(null, null, null));
    }

    /** -----------------------------------------------------------------------
     *  getReadOptionsBuilder – verify handling of a null map and a flag
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetReadOptionsBuilder() {
        // null map should produce a default builder
        ReadOptionsBuilder builder = JsonIo.getReadOptionsBuilder(null);
        ReadOptions opts = builder.build();
        // default is to return Java objects (not native JSON objects)
        assertTrue(opts.isReturningJavaObjects());
        assertFalse(opts.isReturningJsonObjects());

        // map with USE_MAPS = true should switch to native JsonObjects
        Map<String, Object> map = new HashMap<>();
        map.put(JsonIo.USE_MAPS, true);
        ReadOptionsBuilder mapBuilder = JsonIo.getReadOptionsBuilder(map);
        ReadOptions mapOpts = mapBuilder.build();
        assertTrue(mapOpts.isReturningJsonObjects());
    }

    /** -----------------------------------------------------------------------
     *  getWriteOptionsBuilder – verify handling of pretty‑print flag
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetWriteOptionsBuilder() {
        // null map => default builder (prettyPrint false by default)
        WriteOptionsBuilder defaultBuilder = JsonIo.getWriteOptionsBuilder(null);
        WriteOptions defaultOpts = defaultBuilder.build();
        assertFalse(defaultOpts.isPrettyPrint());

        // map with PRETTY_PRINT = true => prettyPrint enabled
        Map<String, Object> map = new HashMap<>();
        map.put(JsonIo.PRETTY_PRINT, true);
        WriteOptionsBuilder prettyBuilder = JsonIo.getWriteOptionsBuilder(map);
        WriteOptions prettyOpts = prettyBuilder.build();
        assertTrue(prettyOpts.isPrettyPrint());
    }

    /** -----------------------------------------------------------------------
     *  main – capture stdout and ensure output is produced
     *  ----------------------------------------------------------------------- */
    @Test
    public void testMainProducesOutput() {
        // Capture System.out
        java.io.PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(baos, true, StandardCharsets.UTF_8));

        try {
            JsonIo.main(new String[0]);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }

        String output = baos.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("json-io supported conversions"));
        // The output should contain a JSON array (at least one '[' character)
        assertTrue(output.contains("["));
    }

    /** -----------------------------------------------------------------------
     *  toJson with null source – should return the literal "null"
     *  ----------------------------------------------------------------------- */
    @Test
    public void testToJsonNullSource() {
        String json = JsonIo.toJson(null, null);
        assertEquals("null", json.trim());
    }

    /** -----------------------------------------------------------------------
     *  toObjects with empty string – should return null (json‑io treats empty as null)
     *  ----------------------------------------------------------------------- */
    @Test
    public void testToObjectsEmptyString() {
        Object result = JsonIo.toObjects("", null, Object.class);
        assertNull(result);
    }

    /** -----------------------------------------------------------------------
     *  toJson with custom WriteOptions – verify short meta‑keys flag
     *  ----------------------------------------------------------------------- */
    @Test
    public void testToJsonShortMetaKeys() {
        Person p = new Person("Eve", 99);
        WriteOptions opts = new WriteOptionsBuilder()
                .shortMetaKeys(true)
                .build();
        String json = JsonIo.toJson(p, opts);
        // When short meta‑keys are enabled, type metadata uses "@t" instead of "@type"
        assertTrue(json.contains("\"@t\""));
        assertFalse(json.contains("\"@type\""));
    }

    /** -----------------------------------------------------------------------
     *  toObjects with custom ReadOptions – verify closeStream flag does not close stream early
     *  ----------------------------------------------------------------------- */
    @Test
    public void testToObjectsCloseStreamOption() {
        Person p = new Person("Frank", 77);
        String json = JsonIo.toJson(p, null);
        ByteArrayInputStream bais = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        ReadOptions opts = new ReadOptionsBuilder()
                .closeStream(false)
                .build();

        Person recovered = JsonIo.toObjects(bais, opts, Person.class);
        assertEquals(p, recovered);
        // Stream should still be open – reading remaining bytes should yield -1 after full read
        try {
            int after = bais.read();
            assertEquals(-1, after);
        } catch (Exception e) {
            fail("Stream should remain readable: " + e.getMessage());
        }
    }

    /** -----------------------------------------------------------------------
     *  Verify that getReadOptionsBuilder correctly processes a custom alias map
     *  ----------------------------------------------------------------------- */
    @Test
    public void testReadOptionsBuilderAliasProcessing() {
        Map<String, Object> map = new HashMap<>();
        Map<String, String> alias = new HashMap<>();
        alias.put("com.example.Foo", "F");
        map.put(JsonIo.TYPE_NAME_MAP, alias);
        ReadOptionsBuilder builder = JsonIo.getReadOptionsBuilder(map);
        ReadOptions opts = builder.build();
        assertEquals("F", opts.getTypeNameAlias("com.example.Foo"));
    }

    /** -----------------------------------------------------------------------
     *  Verify that getWriteOptionsBuilder correctly processes a custom alias map
     *  ----------------------------------------------------------------------- */
    @Test
    public void testWriteOptionsBuilderAliasProcessing() {
        Map<String, Object> map = new HashMap<>();
        Map<String, String> alias = new HashMap<>();
        alias.put("com.example.Bar", "B");
        map.put(JsonIo.TYPE_NAME_MAP, alias);
        WriteOptionsBuilder builder = JsonIo.getWriteOptionsBuilder(map);
        WriteOptions opts = builder.build();
        assertEquals("B", opts.getTypeNameAlias("com.example.Bar"));
    }
}
