package com.cedarsoftware.io;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.*;

import static org.junit.Assert.*;

public class JsonIoTest {

    /** Simple POJO used throughout the tests. */
    public static class Person {
        private String name;
        private int age;

        // Default constructor required for deserialization
        public Person() {}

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
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }
    }

    /** -----------------------------------------------------------------------
     *  Test toJson(String) overload – object → JSON string
     * ----------------------------------------------------------------------- */
    @Test
    public void testToJsonString_DefaultOptions() {
        Person p = new Person("Alice", 30);
        String json = JsonIo.toJson(p, null);
        assertNotNull(json);
        assertTrue(json.contains("\"name\":\"Alice\""));
        assertTrue(json.contains("\"age\":30"));
    }

    /** -----------------------------------------------------------------------
     *  Test toJson(OutputStream) overload – ensure stream is written and closed
     * ----------------------------------------------------------------------- */
    @Test
    public void testToJsonOutputStream_CloseStreamTrue() {
        Person p = new Person("Bob", 45);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // Use default options → closeStream defaults to true
        JsonIo.toJson(baos, p, null);
        String result = baos.toString();
        assertTrue(result.contains("\"name\":\"Bob\""));
        // After the call the stream should be closed – writing again must fail
        try {
            baos.write('x');
            fail("Expected IOException because stream should be closed");
        } catch (Exception ignored) {
            // Expected
        }
    }

    /** -----------------------------------------------------------------------
     *  Test toJson(OutputStream) with closeStream = false
     * ----------------------------------------------------------------------- */
    @Test
    public void testToJsonOutputStream_CloseStreamFalse() {
        Person p = new Person("Carol", 22);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Build WriteOptions that disables automatic closing
        WriteOptions writeOptions = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        JsonIo.toJson(baos, p, writeOptions);
        String json = baos.toString();
        assertTrue(json.contains("\"name\":\"Carol\""));
        // Stream must still be open – we can write more data
        try {
            baos.write('x');
        } catch (Exception e) {
            fail("Stream should remain open when closeStream=false");
        }
    }

    /** -----------------------------------------------------------------------
     *  Test that passing a null OutputStream throws IllegalArgumentException
     * ----------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testToJsonOutputStream_NullStream() {
        JsonIo.toJson((OutputStream) null, new Person(), null);
    }

    /** -----------------------------------------------------------------------
     *  Test formatJson – minified JSON becomes pretty printed
     * ----------------------------------------------------------------------- */
    @Test
    public void testFormatJson() {
        String minified = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"NY\",\"zip\":\"10001\"}}";
        String pretty = JsonIo.formatJson(minified);
        // The pretty version must contain line breaks and indentation
        assertTrue(pretty.contains("\n"));
        assertTrue(pretty.contains("  \"name\""));
        assertTrue(pretty.contains("\"address\" : {"));
        // Verify that the pretty version is still valid JSON via a round‑trip
        Person p = JsonIo.toJava(pretty, null).asClass(Person.class);
        assertEquals("John", p.getName());
        assertEquals(30, p.getAge());
    }

    /** -----------------------------------------------------------------------
     *  Test deepCopy – non‑null source returns a distinct but equal object
     * ----------------------------------------------------------------------- */
    @Test
    public void testDeepCopy_NonNull() {
        Person original = new Person("Dave", 55);
        Person copy = JsonIo.deepCopy(original, null, null);
        assertNotNull(copy);
        assertEquals(original, copy);
        assertNotSame(original, copy);
        // Mutating original must not affect the copy
        original.setName("Eve");
        assertEquals("Dave", copy.getName());
    }

    /** -----------------------------------------------------------------------
     *  Test deepCopy – null source returns null
     * ----------------------------------------------------------------------- */
    @Test
    public void testDeepCopy_NullSource() {
        assertNull(JsonIo.deepCopy(null, null, null));
    }

    /** -----------------------------------------------------------------------
     *  Test JavaStringBuilder – asClass conversion from JSON string
     * ----------------------------------------------------------------------- */
    @Test
    public void testJavaStringBuilder_AsClass() {
        Person p = new Person("Frank", 40);
        String json = JsonIo.toJson(p, null);
        Person result = JsonIo.toJava(json, null).asClass(Person.class);
        assertEquals(p, result);
    }

    /** -----------------------------------------------------------------------
     *  Test JavaStringBuilder – asType conversion for generic List<Person>
     * ----------------------------------------------------------------------- */
    @Test
    public void testJavaStringBuilder_AsType_List() {
        List<Person> list = Arrays.asList(new Person("Gina", 28), new Person("Hank", 33));
        String json = JsonIo.toJson(list, null);
        @SuppressWarnings("unchecked")
        List<Person> result = JsonIo.toJava(json, null)
                .asType(new TypeHolder<List<Person>>() {});
        assertEquals(list, result);
    }

    /** -----------------------------------------------------------------------
     *  Test JavaStreamBuilder – asClass conversion from InputStream
     * ----------------------------------------------------------------------- */
    @Test
    public void testJavaStreamBuilder_AsClass() {
        Person p = new Person("Ivy", 27);
        String json = JsonIo.toJson(p, null);
        InputStream in = new ByteArrayInputStream(json.getBytes());
        Person result = JsonIo.toJava(in, null).asClass(Person.class);
        assertEquals(p, result);
    }

    /** -----------------------------------------------------------------------
     *  Test JavaStreamBuilder – asType conversion for generic Map<String,Integer>
     * ----------------------------------------------------------------------- */
    @Test
    public void testJavaStreamBuilder_AsType_Map() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        String json = JsonIo.toJson(map, null);
        InputStream in = new ByteArrayInputStream(json.getBytes());
        @SuppressWarnings("unchecked")
        Map<String, Integer> result = JsonIo.toJava(in, null)
                .asType(new TypeHolder<Map<String, Integer>>() {});
        assertEquals(map, result);
    }

    /** -----------------------------------------------------------------------
     *  Test JavaObjectBuilder – conversion from an intermediate JsonObject
     * ----------------------------------------------------------------------- */
    @Test
    public void testJavaObjectBuilder_FromJsonObject() {
        // 1) Parse JSON as a JsonObject (returnAsJsonObjects)
        ReadOptions jsonObjOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();
        String json = "{\"name\":\"Jack\",\"age\":44}";
        JsonObject jsonObject = JsonIo.toJava(json, jsonObjOptions).asClass(JsonObject.class);

        // 2) Convert the JsonObject to a concrete Person instance
        Person result = JsonIo.toJava(jsonObject, null).asClass(Person.class);
        assertEquals("Jack", result.getName());
        assertEquals(44, result.getAge());
    }

    /** -----------------------------------------------------------------------
     *  Test legacy toObjects overloads delegate correctly to the builder API
     * ----------------------------------------------------------------------- */
    @Test
    public void testLegacyToObjects_Delegation() {
        Person p = new Person("Kate", 31);
        String json = JsonIo.toJson(p, null);

        // String based overload
        Person fromString = JsonIo.toObjects(json, null, Person.class);
        assertEquals(p, fromString);

        // InputStream overload
        InputStream in = new ByteArrayInputStream(json.getBytes());
        Person fromStream = JsonIo.toObjects(in, null, Person.class);
        assertEquals(p, fromStream);

        // JsonObject overload
        ReadOptions mapOpts = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();
        JsonObject jo = JsonIo.toJava(json, mapOpts).asClass(JsonObject.class);
        Person fromObject = JsonIo.toObjects(jo, null, Person.class);
        assertEquals(p, fromObject);
    }

    /** -----------------------------------------------------------------------
     *  Test that main() prints supported conversions – we verify it does not throw
     * ----------------------------------------------------------------------- */
    @Test
    public void testMainDoesNotThrow() {
        // Just invoke main; we are not interested in the actual output in unit tests.
        JsonIo.main(new String[0]);
    }
}
