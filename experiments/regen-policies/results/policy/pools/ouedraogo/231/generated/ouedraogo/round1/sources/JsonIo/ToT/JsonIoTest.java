package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo.JavaObjectBuilder;
import com.cedarsoftware.io.JsonIo.JavaStringBuilder;
import com.cedarsoftware.io.JsonIo.JavaStreamBuilder;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.util.FastByteArrayInputStream;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonIo}.
 *
 * <p>Each public method of {@code JsonIo} is exercised at least once.
 * The tests cover typical usage, edge cases and expected error handling.
 *
 * <p>Only APIs that appear in the supplied source or in the listed
 * dependency signatures are used – no external mocking frameworks other
 * than the allowed {@code org.mockito.Mockito} (which is not needed here).
 */
public class JsonIoTest {

    /** Simple POJO used throughout the tests. */
    public static class Person {
        private String name;
        private int age;

        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // getters / setters required for JsonIo reflection
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age && ((name == null && p.name == null) || (name != null && name.equals(p.name)));
        }

        @Override
        public int hashCode() {
            int result = (name == null) ? 0 : name.hashCode();
            result = 31 * result + age;
            return result;
        }
    }

    /* --------------------------------------------------------------
     *  toJson(String) tests
     * -------------------------------------------------------------- */

    @Test
    public void testToJsonSimpleObject() {
        Person p = new Person("John", 30);
        String json = JsonIo.toJson(p, null);
        assertNotNull(json);
        // JsonIo always includes the @type when using default options
        assertThat(json, containsString("@type"));
        assertThat(json, containsString("\"John\""));
        assertThat(json, containsString("30"));
    }

    @Test
    public void testToJsonNullObject() {
        String json = JsonIo.toJson(null, null);
        assertEquals("null", json);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToJsonOutputStream_NullStreamThrows() {
        JsonIo.toJson((OutputStream) null, new Person("X", 1), null);
    }

    @Test
    public void testToJsonOutputStream_WithCloseOptionFalse() {
        // Build a WriteOptions that does NOT close the stream after each write
        WriteOptions opts = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Person p1 = new Person("Alice", 25);
        Person p2 = new Person("Bob", 40);

        // first write
        JsonIo.toJson(baos, p1, opts);
        // second write – same stream must stay open
        JsonIo.toJson(baos, p2, opts);

        String combined = baos.toString();
        // Both JSON fragments should be present (they are concatenated)
        assertThat(combined, both(containsString("\"Alice\"")).and(containsString("\"Bob\"")));
    }

    @Test
    public void testToJsonOutputStream_WithCloseOptionTrue() {
        // Default behaviour – stream is closed after write
        WriteOptions opts = new WriteOptionsBuilder()
                .closeStream(true)
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Person p = new Person("Charlie", 55);
        JsonIo.toJson(baos, p, opts);
        // stream is closed but we can still read the bytes
        String json = baos.toString();
        assertThat(json, containsString("\"Charlie\""));
    }

    /* --------------------------------------------------------------
     *  formatJson tests
     * -------------------------------------------------------------- */

    @Test
    public void testFormatJsonPrettyPrints() {
        String minified = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"NY\",\"zip\":\"10001\"}}";
        String pretty = JsonIo.formatJson(minified);
        // pretty printed JSON must contain line breaks and indentation
        assertThat(pretty, containsString("\n"));
        assertThat(pretty, containsString("  \"name\""));
        assertThat(pretty, containsString("\"address\""));
        // Verify that pretty printing is delegated to JsonPrettyPrinter
        String expected = JsonPrettyPrinter.prettyPrint(minified);
        assertEquals(expected, pretty);
    }

    /* --------------------------------------------------------------
     *  deepCopy tests
     * -------------------------------------------------------------- */

    @Test
    public void testDeepCopyCreatesIndependentClone() {
        Person original = new Person("Diana", 28);
        Person copy = JsonIo.deepCopy(original, null, null);
        assertNotSame(original, copy);
        assertEquals(original, copy);

        // modify original – copy must stay unchanged
        original.setName("Eve");
        original.setAge(99);
        assertEquals("Diana", copy.getName());
        assertEquals(28, copy.getAge());
    }

    @Test
    public void testDeepCopyNullSourceReturnsNull() {
        assertNull(JsonIo.deepCopy(null, null, null));
    }

    /* --------------------------------------------------------------
     *  JavaStringBuilder (toJava(String)) tests
     * -------------------------------------------------------------- */

    @Test
    public void testJavaStringBuilder_asClass() {
        Person p = new Person("Frank", 33);
        String json = JsonIo.toJson(p, null);
        Person result = JsonIo.toJava(json, null).asClass(Person.class);
        assertEquals(p, result);
    }

    @Test
    public void testJavaStringBuilder_asType_ListOfPersons() {
        List<Person> list = new ArrayList<>();
        list.add(new Person("Gina", 21));
        list.add(new Person("Hank", 44));

        String json = JsonIo.toJson(list, null);
        // Use a TypeHolder for List<Person>
        TypeHolder<List<Person>> holder = new TypeHolder<List<Person>>() {};
        List<Person> result = JsonIo.toJava(json, null).asType(holder);
        assertEquals(list, result);
    }

    /* --------------------------------------------------------------
     *  JavaStreamBuilder (toJava(InputStream)) tests
     * -------------------------------------------------------------- */

    @Test
    public void testJavaStreamBuilder_asClass() {
        Person p = new Person("Ivy", 19);
        String json = JsonIo.toJson(p, null);
        ByteArrayInputStream bais = new ByteArrayInputStream(json.getBytes());

        Person result = JsonIo.toJava(bais, null).asClass(Person.class);
        assertEquals(p, result);
    }

    @Test
    public void testJavaStreamBuilder_asType_ArrayListOfPersons() {
        List<Person> list = new ArrayList<>();
        list.add(new Person("Jack", 50));
        list.add(new Person("Karen", 27));

        String json = JsonIo.toJson(list, null);
        ByteArrayInputStream bais = new ByteArrayInputStream(json.getBytes());

        TypeHolder<List<Person>> holder = new TypeHolder<List<Person>>() {};
        List<Person> result = JsonIo.toJava(bais, null).asType(holder);
        assertEquals(list, result);
    }

    /* --------------------------------------------------------------
     *  JavaObjectBuilder tests (intermediate JsonObject)
     * -------------------------------------------------------------- */

    @Test
    public void testJavaObjectBuilder_asClass() {
        // 1️⃣ Parse JSON as a JsonObject (returnAsJsonObjects)
        ReadOptions mapOpts = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        String json = JsonIo.toJson(new Person("Liam", 35), null);
        JsonObject jObj = JsonIo.toJava(json, mapOpts).asClass(JsonObject.class);
        assertNotNull(jObj);
        assertTrue(jObj.isMap());

        // 2️⃣ Convert the JsonObject back to a Person
        Person result = JsonIo.toJava(jObj, null).asClass(Person.class);
        assertEquals(new Person("Liam", 35), result);
    }

    @Test
    public void testJavaObjectBuilder_asType_ListOfPersons() {
        List<Person> original = new ArrayList<>();
        original.add(new Person("Mia", 22));
        original.add(new Person("Nate", 31));

        String json = JsonIo.toJson(original, null);
        ReadOptions mapOpts = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        JsonObject jObj = JsonIo.toJava(json, mapOpts).asClass(JsonObject.class);
        assertNotNull(jObj);

        TypeHolder<List<Person>> holder = new TypeHolder<List<Person>>() {};
        List<Person> result = JsonIo.toJava(jObj, null).asType(holder);
        assertEquals(original, result);
    }

    /* --------------------------------------------------------------
     *  Deprecated toObjects convenience methods
     * -------------------------------------------------------------- */

    @Test
    public void testToObjectsStringDeprecated() {
        Person p = new Person("Olivia", 45);
        String json = JsonIo.toJson(p, null);
        Person result = JsonIo.toObjects(json, null, Person.class);
        assertEquals(p, result);
    }

    @Test
    public void testToObjectsInputStreamDeprecated() {
        Person p = new Person("Paul", 58);
        String json = JsonIo.toJson(p, null);
        ByteArrayInputStream in = new ByteArrayInputStream(json.getBytes());

        Person result = JsonIo.toObjects(in, null, Person.class);
        assertEquals(p, result);
    }

    @Test
    public void testToObjectsJsonObjectDeprecated() {
        Person p = new Person("Quinn", 27);
        String json = JsonIo.toJson(p, null);
        // Parse as JsonObject first
        ReadOptions mapOpts = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        JsonObject jObj = JsonIo.toJava(json, mapOpts).asClass(JsonObject.class);
        Person result = JsonIo.toObjects(jObj, null, Person.class);
        assertEquals(p, result);
    }

    /* --------------------------------------------------------------
     *  Miscellaneous edge cases
     * -------------------------------------------------------------- */

    @Test
    public void testToJsonWithCustomWriteOptionsPrettyPrint() {
        Person p = new Person("Ruth", 39);
        WriteOptions opts = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();

        String json = JsonIo.toJson(p, opts);
        // pretty printed JSON must contain newlines
        assertThat(json, containsString("\n"));
    }

    @Test
    public void testFormatJsonWithInvalidJsonThrows() {
        // JsonPrettyPrinter.prettyPrint throws a RuntimeException for malformed JSON.
        String badJson = "{unquotedKey:123}";
        try {
            JsonIo.formatJson(badJson);
            fail("Expected RuntimeException due to invalid JSON");
        } catch (RuntimeException e) {
            // Expected – just verify we got an exception
        }
    }
}
