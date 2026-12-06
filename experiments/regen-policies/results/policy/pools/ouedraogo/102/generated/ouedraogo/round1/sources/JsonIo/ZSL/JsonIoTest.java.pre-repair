package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo.JavaObjectBuilder;
import com.cedarsoftware.io.JsonIo.JavaStringBuilder;
import com.cedarsoftware.io.JsonIo.JavaStreamBuilder;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIoTest {

    /** Simple POJO used throughout the tests. */
    public static class Person {
        private String name;
        private int age;

        // Default constructor required for deserialization
        public Person() { }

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
            return age == p.age && (name == null ? p.name == null : name.equals(p.name));
        }

        @Override
        public int hashCode() {
            int result = (name != null ? name.hashCode() : 0);
            result = 31 * result + age;
            return result;
        }

        @Override
        public String toString() {
            return "Person{name='" + name + "', age=" + age + '}';
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Basic serialization / deserialization tests */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToJsonStringAndBack_DefaultOptions() {
        Person original = new Person("Alice", 28);
        // Serialize with default (null) write options
        String json = JsonIo.toJson(original, null);
        assertNotNull("JSON string should not be null", json);
        assertTrue("JSON should contain the name field", json.contains("Alice"));
        assertTrue("JSON should contain the age field", json.contains("28"));

        // Deserialize using default (null) read options
        Person recovered = JsonIo.toJava(json, null).asClass(Person.class);
        assertEquals("Deserialized object should equal original", original, recovered);
    }

    @Test
    public void testToJsonOutputStream_ClosesWhenOptionSaysSo() throws Exception {
        Person p = new Person("Bob", 35);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // Pass null options – library defaults to close the stream after write
        JsonIo.toJson(baos, p, null);
        String json = baos.toString("UTF-8");
        assertNotNull(json);
        assertTrue(json.contains("Bob"));
        assertTrue(json.contains("35"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToJsonOutputStream_NullStreamThrows() {
        JsonIo.toJson((OutputStream) null, new Person(), null);
    }

    @Test
    public void testJavaStringBuilder_AsClass() {
        Person p = new Person("Carol", 42);
        String json = JsonIo.toJson(p, null);
        JavaStringBuilder builder = JsonIo.toJava(json, null);
        Person result = builder.asClass(Person.class);
        assertEquals(p, result);
    }

    @Test
    public void testJavaStringBuilder_AsType_ListOfPersons() {
        List<Person> list = new ArrayList<>();
        list.add(new Person("Dave", 21));
        list.add(new Person("Eve", 30));

        String json = JsonIo.toJson(list, null);
        JavaStringBuilder builder = JsonIo.toJava(json, null);
        List<Person> recovered = builder.asType(new TypeHolder<List<Person>>() {});
        assertEquals(list, recovered);
    }

    @Test
    public void testJavaStreamBuilder_AsClass() throws Exception {
        Person p = new Person("Frank", 55);
        String json = JsonIo.toJson(p, null);
        ByteArrayInputStream bais = new ByteArrayInputStream(json.getBytes("UTF-8"));
        JavaStreamBuilder builder = JsonIo.toJava(bais, null);
        Person result = builder.asClass(Person.class);
        assertEquals(p, result);
    }

    @Test
    public void testJavaStreamBuilder_AsType_List() throws Exception {
        List<Person> people = new ArrayList<>();
        people.add(new Person("Grace", 19));
        people.add(new Person("Heidi", 27));

        String json = JsonIo.toJson(people, null);
        ByteArrayInputStream bais = new ByteArrayInputStream(json.getBytes("UTF-8"));
        JavaStreamBuilder builder = JsonIo.toJava(bais, null);
        List<Person> recovered = builder.asType(new TypeHolder<List<Person>>() {});
        assertEquals(people, recovered);
    }

    @Test
    public void testJavaObjectBuilder_AsClass() {
        // Build a JsonObject manually (it implements Map)
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "Ivan");
        jsonObj.put("age", 44);

        JavaObjectBuilder builder = JsonIo.toJava(jsonObj, null);
        Person p = builder.asClass(Person.class);
        assertEquals(new Person("Ivan", 44), p);
    }

    @Test
    public void testJavaObjectBuilder_AsType_List() {
        // Create a JsonObject that represents a list of persons
        JsonObject jsonArray = new JsonObject();
        jsonArray.setItems(new Object[]{
                new JsonObject() {{ put("name", "Judy"); put("age", 31); }},
                new JsonObject() {{ put("name", "Karl"); put("age", 40); }}
        });

        JavaObjectBuilder builder = JsonIo.toJava(jsonArray, null);
        List<Person> list = builder.asType(new TypeHolder<List<Person>>() {});
        List<Person> expected = new ArrayList<>();
        expected.add(new Person("Judy", 31));
        expected.add(new Person("Karl", 40));
        assertEquals(expected, list);
    }

    /* ---------------------------------------------------------------------- */
    /* formatJson tests */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFormatJsonProducesPrettyOutput() {
        String minified = "{\"name\":\"Laura\",\"age\":33,\"address\":{\"city\":\"Paris\",\"zip\":\"75001\"}}";
        String pretty = JsonIo.formatJson(minified);
        assertNotNull(pretty);
        // The pretty printer inserts line breaks and indentation
        assertTrue("Pretty JSON should contain line breaks", pretty.contains("\n"));
        // Ensure the content is still the same (order may differ but keys should be present)
        assertTrue(pretty.contains("\"name\""));
        assertTrue(pretty.contains("\"Laura\""));
        assertTrue(pretty.contains("\"city\""));
        assertTrue(pretty.contains("\"Paris\""));
    }

    /* ---------------------------------------------------------------------- */
    /* deepCopy tests */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDeepCopyNullReturnsNull() {
        Person copy = JsonIo.deepCopy(null, null, null);
        assertNull(copy);
    }

    @Test
    public void testDeepCopyCreatesIndependentClone() {
        Person original = new Person("Mike", 60);
        Person copy = JsonIo.deepCopy(original, null, null);
        assertNotNull(copy);
        assertEquals(original, copy);

        // Modify original and ensure copy does not change
        original.setName("Michael");
        original.setAge(61);
        assertNotEquals(original, copy);
        assertEquals("Mike", copy.getName());
        assertEquals(60, copy.getAge());
    }

    /* ---------------------------------------------------------------------- */
    /* Legacy toObjects overloads */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToObjectsStringOverload() {
        Person p = new Person("Nina", 22);
        String json = JsonIo.toJson(p, null);
        Person result = JsonIo.toObjects(json, null, Person.class);
        assertEquals(p, result);
    }

    @Test
    public void testToObjectsInputStreamOverload() throws Exception {
        Person p = new Person("Oscar", 45);
        String json = JsonIo.toJson(p, null);
        ByteArrayInputStream bais = new ByteArrayInputStream(json.getBytes("UTF-8"));
        Person result = JsonIo.toObjects(bais, null, Person.class);
        assertEquals(p, result);
    }

    @Test
    public void testToObjectsJsonObjectOverload() {
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "Pam");
        jsonObj.put("age", 38);
        Person result = JsonIo.toObjects(jsonObj, null, Person.class);
        assertEquals(new Person("Pam", 38), result);
    }

    /* ---------------------------------------------------------------------- */
    /* Defensive argument checks */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testToJavaInputStream_NullThrows() {
        JsonIo.toJava((java.io.InputStream) null, null);
    }

    @Test
    public void testToJavaString_NullJsonHandledGracefully() {
        // Passing null JSON should be treated as empty string – parsing empty JSON yields null
        Person result = JsonIo.toJava(null, null).asClass(Person.class);
        assertNull("Result should be null for empty JSON", result);
    }
}
