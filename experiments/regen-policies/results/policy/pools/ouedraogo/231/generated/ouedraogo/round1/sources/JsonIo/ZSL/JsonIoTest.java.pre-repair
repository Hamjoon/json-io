package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.util.*;

public class JsonIoTest {

    /** Simple POJO used for serialization / deserialization tests */
    public static class Person {
        private String name;
        private int age;

        // Default constructor needed for deserialization
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters / setters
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

        @Override
        public String toString() {
            return "Person{name='" + name + "', age=" + age + '}';
        }
    }

    /** Verify that toJson returns a non‑null JSON string for a simple object */
    @Test
    public void testToJsonStringDefaultOptions() {
        Person p = new Person("John", 30);
        String json = JsonIo.toJson(p, null);
        assertNotNull(json);
        assertTrue(json.contains("\"name\":\"John\""));
        assertTrue(json.contains("\"age\":30"));
    }

    /** Verify that toJson(OutputStream, …) writes JSON and closes the stream by default */
    @Test(expected = IOException.class)
    public void testToJsonOutputStreamClosesByDefault() throws IOException {
        Person p = new Person("Jane", 25);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonIo.toJson(baos, p, null); // default options – stream should be closed
        // Attempt to write after the call should throw IOException because the stream is closed
        baos.write('x');
    }

    /** Verify that passing a null OutputStream throws IllegalArgumentException */
    @Test(expected = IllegalArgumentException.class)
    public void testToJsonOutputStreamNull() {
        JsonIo.toJson(null, new Person("Bob", 40), null);
    }

    /** Verify formatJson pretty‑prints a minified JSON string */
    @Test
    public void testFormatJson() {
        String minified = "{\"name\":\"Alice\",\"age\":22,\"address\":{\"city\":\"NY\",\"zip\":\"10001\"}}";
        String pretty = JsonIo.formatJson(minified);
        // The pretty version must contain line breaks and indentation
        assertThat(pretty, containsString("\n"));
        assertThat(pretty, containsString("  \"name\""));
        // Ensure the content is still present
        assertThat(pretty, containsString("\"city\""));
        assertThat(pretty, containsString("\"zip\""));
    }

    /** Verify deepCopy creates an equal but distinct object */
    @Test
    public void testDeepCopyCreatesIndependentCopy() {
        Person original = new Person("Sam", 45);
        Person copy = JsonIo.deepCopy(original, null, null);
        assertEquals(original, copy);
        assertNotSame(original, copy);

        // Mutate original – copy must stay unchanged
        original.setName("Changed");
        assertEquals("Sam", copy.getName());
    }

    /** Verify the JavaStringBuilder asClass() path works */
    @Test
    public void testJavaStringBuilderAsClass() {
        Person p = new Person("Mia", 33);
        String json = JsonIo.toJson(p, null);
        Person result = JsonIo.toJava(json, null).asClass(Person.class);
        assertEquals(p, result);
    }

    /** Verify the JavaStringBuilder asType() path works for a generic List */
    @Test
    public void testJavaStringBuilderAsTypeGenericList() {
        List<Person> list = Arrays.asList(new Person("A", 1), new Person("B", 2));
        String json = JsonIo.toJson(list, null);
        // Use a TypeHolder to preserve generic information
        TypeHolder<List<Person>> holder = new TypeHolder<List<Person>>() {};
        List<Person> result = JsonIo.toJava(json, null).asType(holder);
        assertEquals(list, result);
    }

    /** Verify the JavaStreamBuilder asClass() reads from an InputStream */
    @Test
    public void testJavaStreamBuilderAsClass() throws IOException {
        Person p = new Person("Eve", 28);
        String json = JsonIo.toJson(p, null);
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        Person result = JsonIo.toJava(in, null).asClass(Person.class);
        assertEquals(p, result);
    }

    /** Verify the JavaStreamBuilder asType() works for a generic Map */
    @Test
    public void testJavaStreamBuilderAsTypeGenericMap() throws IOException {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        String json = JsonIo.toJson(map, null);
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        TypeHolder<Map<String, Integer>> holder = new TypeHolder<Map<String, Integer>>() {};
        Map<String, Integer> result = JsonIo.toJava(in, null).asType(holder);
        assertEquals(map, result);
    }

    /** Verify the JavaObjectBuilder path: map → object */
    @Test
    public void testJavaObjectBuilderFromJsonObject() {
        // First, obtain a JsonObject by parsing a JSON string with the option to return JsonObjects
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();
        JsonObject jsonObj = JsonIo.toJava("{\"name\":\"Lara\",\"age\":29}", mapOptions)
                .asClass(JsonObject.class);

        // Now convert that JsonObject back to a Person instance
        Person result = JsonIo.toJava(jsonObj, null).asClass(Person.class);
        assertEquals(new Person("Lara", 29), result);
    }

    /** Verify the deprecated toObjects(String,…) delegates correctly */
    @Test
    public void testToObjectsStringDelegate() {
        Person p = new Person("Zoe", 31);
        String json = JsonIo.toJson(p, null);
        Person result = JsonIo.toObjects(json, null, Person.class);
        assertEquals(p, result);
    }

    /** Verify the deprecated toObjects(InputStream,…) delegates correctly */
    @Test
    public void testToObjectsInputStreamDelegate() throws IOException {
        Person p = new Person("Ned", 50);
        String json = JsonIo.toJson(p, null);
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        Person result = JsonIo.toObjects(in, null, Person.class);
        assertEquals(p, result);
    }

    /** Verify the deprecated toObjects(JsonObject,…) delegates correctly */
    @Test
    public void testToObjectsJsonObjectDelegate() {
        // Build a JsonObject manually (it implements Map)
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "Olga");
        jsonObj.put("age", 38);

        Person result = JsonIo.toObjects(jsonObj, null, Person.class);
        assertEquals(new Person("Olga", 38), result);
    }

    /** Verify main() runs without throwing (it only logs) */
    @Test
    public void testMainRuns() {
        // The main method only logs; we just ensure it does not throw
        JsonIo.main(new String[0]);
    }
}
