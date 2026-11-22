package com.cedarsoftware.io;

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

public class JsonIoTest {

    /** Simple POJO used for serialization / deserialization tests */
    public static class Person {
        public String name;
        public int age;

        // default constructor required for deserialization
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

    /** -------------------------------------------------------------------------
     *  toJson(Object, WriteOptions) – basic serialization
     * --------------------------------------------------------------------------*/
    @Test
    public void testToJsonWithDefaults() {
        Person p = new Person("Alice", 30);
        String json = JsonIo.toJson(p, null); // null => default options
        assertNotNull(json);
        assertTrue(json.contains("\"name\""));
        assertTrue(json.contains("\"Alice\""));
        assertTrue(json.contains("\"age\""));
        assertTrue(json.contains("30"));
    }

    /** -------------------------------------------------------------------------
     *  toJson(OutputStream, Object, WriteOptions) – stream handling and close option
     * --------------------------------------------------------------------------*/
    @Test
    public void testToJsonToOutputStreamAndCloseControl() throws Exception {
        Person p = new Person("Bob", 45);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Build options that *do not* close the stream
        WriteOptions writeOptions = new WriteOptionsBuilder()
                .closeStream(false)
                .prettyPrint(true)
                .build();

        JsonIo.toJson(baos, p, writeOptions);
        // stream should still be open – we can write more data
        baos.write('\n');
        String result = baos.toString(StandardCharsets.UTF_8.name());

        // Verify pretty‑print produced newlines and indentation
        assertThat(result, org.hamcrest.Matchers.containsString("\n"));
        assertTrue(result.contains("\"name\""));
        assertTrue(result.contains("\"Bob\""));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToJsonOutputStreamNullThrows() {
        JsonIo.toJson((OutputStream) null, new Person(), null);
    }

    /** -------------------------------------------------------------------------
     *  toObjects(String, ReadOptions, Class<T>) – deserialization from String
     * --------------------------------------------------------------------------*/
    @Test
    public void testToObjectsFromString() {
        Person original = new Person("Charlie", 22);
        String json = JsonIo.toJson(original, null);
        Person deserialized = JsonIo.toObjects(json, null, Person.class);
        assertEquals(original, deserialized);
    }

    /** -------------------------------------------------------------------------
     *  toObjects(InputStream, ReadOptions, Class<T>) – deserialization from InputStream
     * --------------------------------------------------------------------------*/
    @Test
    public void testToObjectsFromInputStream() {
        Person original = new Person("Dana", 55);
        String json = JsonIo.toJson(original, null);
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        Person deserialized = JsonIo.toObjects(in, null, Person.class);
        assertEquals(original, deserialized);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToObjectsInputStreamNullThrows() {
        JsonIo.toObjects((InputStream) null, null, Person.class);
    }

    /** -------------------------------------------------------------------------
     *  toObjects(JsonObject, ReadOptions, Class<T>) – map‑of‑maps round‑trip
     * --------------------------------------------------------------------------*/
    @Test
    public void testToObjectsFromJsonObject() {
        // 1) Serialize a Person to a JsonObject (native JSON objects)
        Person original = new Person("Eve", 40);
        String json = JsonIo.toJson(original, null);
        JsonObject jsonObject = JsonIo.toObjects(json, new ReadOptionsBuilder().returnAsNativeJsonObjects().build(), JsonObject.class);
        assertNotNull(jsonObject);
        assertTrue(jsonObject.isMap());

        // 2) Convert that JsonObject back to a Person using the JsonObject overload
        Person roundTrip = JsonIo.toObjects(jsonObject, null, Person.class);
        assertEquals(original, roundTrip);
    }

    /** -------------------------------------------------------------------------
     *  formatJson(String) – pretty‑print helper
     * --------------------------------------------------------------------------*/
    @Test
    public void testFormatJson() {
        String compact = "{\"a\":1,\"b\":[true,false]}";
        String pretty = JsonIo.formatJson(compact);
        // The pretty version should contain line‑breaks and indentation
        assertThat(pretty, org.hamcrest.Matchers.containsString("\n"));
        assertTrue(pretty.contains("\"a\""));
        assertTrue(pretty.contains("\"b\""));
    }

    /** -------------------------------------------------------------------------
     *  deepCopy(Object, ReadOptions, WriteOptions) – copy via JSON
     * --------------------------------------------------------------------------*/
    @Test
    public void testDeepCopyCreatesEqualButDistinctInstance() {
        Person original = new Person("Frank", 77);
        Person copy = JsonIo.deepCopy(original, null, null);
        assertEquals(original, copy);
        // Ensure they are not the same instance
        assertNotSame(original, copy);
    }

    @Test
    public void testDeepCopyOfNullReturnsNull() {
        assertNull(JsonIo.deepCopy(null, null, null));
    }

    /** -------------------------------------------------------------------------
     *  main(String[]) – sanity check that it runs and prints something
     * --------------------------------------------------------------------------*/
    @Test
    public void testMainPrintsSupportedConversions() {
        // Capture System.out
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.PrintStream originalOut = System.out;
        System.setOut(new java.io.PrintStream(baos));
        try {
            JsonIo.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }
        String output = baos.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("json-io supported conversions"));
        // At least one JSON object should be present
        assertTrue(output.contains("{"));
    }

    /** -------------------------------------------------------------------------
     *  getReadOptionsBuilder(Map<String,Object>) – old‑style map conversion
     * --------------------------------------------------------------------------*/
    @Test
    public void testGetReadOptionsBuilderProcessesMap() {
        Map<String, Object> oldMap = new HashMap<>();
        oldMap.put(JsonIo.MAX_PARSE_DEPTH, 5);
        oldMap.put(JsonIo.USE_MAPS, Boolean.TRUE);
        oldMap.put(JsonIo.FAIL_ON_UNKNOWN_TYPE, Boolean.FALSE);
        oldMap.put(JsonIo.CLASSLOADER, JsonIoTest.class.getClassLoader());

        ReadOptionsBuilder builder = JsonIo.getReadOptionsBuilder(oldMap);
        // Verify that the builder reflects the supplied options
        ReadOptions opts = builder.build();
        assertEquals(5, opts.getMaxDepth());
        // When USE_MAPS is true we expect the builder to be set to return native JsonObjects
        assertTrue(opts.isReturningJsonObjects());
        // failOnUnknownType should be false per the map
        assertFalse(opts.isFailOnUnknownType());
    }

    /** -------------------------------------------------------------------------
     *  getWriteOptionsBuilder(Map<String,Object>) – old‑style map conversion
     * --------------------------------------------------------------------------*/
    @Test
    public void testGetWriteOptionsBuilderProcessesMap() {
        Map<String, Object> oldMap = new HashMap<>();
        oldMap.put(JsonIo.PRETTY_PRINT, Boolean.TRUE);
        oldMap.put(JsonIo.SHORT_META_KEYS, Boolean.TRUE);
        oldMap.put(JsonIo.TYPE, Boolean.TRUE); // show type info always
        oldMap.put(JsonIo.DATE_FORMAT, "yyyy-MM-dd");

        WriteOptionsBuilder builder = JsonIo.getWriteOptionsBuilder(oldMap);
        WriteOptions opts = builder.build();

        assertTrue(opts.isPrettyPrint());
        assertTrue(opts.isShortMetaKeys());
        assertTrue(opts.isAlwaysShowingType());
        // date format influences internal writer behaviour – we can only assert that the option was accepted
        // by checking that no exception is thrown when we use it for serialization
        Person p = new Person("Grace", 33);
        String json = JsonIo.toJson(p, opts);
        assertNotNull(json);
        // Type info should be present (e.g., "@type")
        assertTrue(json.contains("@type"));
    }

    /** -------------------------------------------------------------------------
     *  Additional edge case: empty JSON string should be treated as empty input
     * --------------------------------------------------------------------------*/
    @Test
    public void testToObjectsWithNullOrEmptyString() {
        // null string becomes empty string internally
        Object result = JsonIo.toObjects((String) null, null, Object.class);
        assertNull(result); // parsing empty string yields null (JsonReader returns null)
    }
}
