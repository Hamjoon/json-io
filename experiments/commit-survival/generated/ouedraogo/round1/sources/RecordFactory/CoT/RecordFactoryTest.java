package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RecordFactoryTest {

    /* -------------------------------------------------
     *  1.  List of public methods (signature)
     * ------------------------------------------------- */
    // RecordFactory
    //   public boolean isObjectFinal()
    //
    // RecordFactory.RecordReader
    //   public Object read(Object o, Resolver resolver)

    /* -------------------------------------------------
     *  2.  Basic test for isObjectFinal()
     * ------------------------------------------------- */
    @Test
    public void testIsObjectFinal_returnsTrue() {
        RecordFactory factory = new RecordFactory(); // private ctor, but we can use reflection
        // Use reflection to instantiate because the constructor is private
        try {
            java.lang.reflect.Constructor<RecordFactory> c =
                    RecordFactory.class.getDeclaredConstructor();
            c.setAccessible(true);
            factory = c.newInstance();
        } catch (Exception e) {
            fail("Unable to instantiate RecordFactory: " + e);
        }

        assertTrue("RecordFactory.isObjectFinal() must return true", factory.isObjectFinal());
    }

    /* -------------------------------------------------
     *  3.  Helper: simple record used in the tests
     * ------------------------------------------------- */
    public record Person(String name, int age) { }

    /* -------------------------------------------------
     *  4.  Helper: minimal Resolver implementation
     * ------------------------------------------------- */
    private static class SimpleResolver extends Resolver {
        SimpleResolver() {
            super(null, null, null);
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) { /* no‑op */ }

        /** By default we do **not** resolve to a target, we just return the raw value. */
        @Override public boolean valueToTarget(JsonObject jsonObject) { return false; }
    }

    /* -------------------------------------------------
     *  5.  Basic happy‑path test for RecordReader.read()
     * ------------------------------------------------- */
    @Test
    public void testRecordReader_happyPath() throws Exception {
        // Build the JsonObject that mimics the JSON for a Person record
        JsonObject json = new JsonObject();
        json.put("name", "John Doe");
        json.put("age", 30);

        // Set the internal java type field via reflection (the API does not expose a setter)
        Field javaTypeField = JsonObject.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);
        javaTypeField.set(json, Person.class);

        // Resolve and read
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        Resolver resolver = new SimpleResolver();

        Object result = reader.read(json, resolver);
        assertNotNull("Result must not be null", result);
        assertTrue("Result must be an instance of Person", result instanceof Person);

        Person p = (Person) result;
        assertEquals("John Doe", p.name());
        assertEquals(30, p.age());
    }

    /* -------------------------------------------------
     *  6.  Edge case – missing field (value becomes null)
     * ------------------------------------------------- */
    @Test
    public void testRecordReader_missingFieldUsesNull() throws Exception {
        JsonObject json = new JsonObject();
        json.put("name", "Alice");          // 'age' field is omitted on purpose

        Field javaTypeField = JsonObject.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);
        javaTypeField.set(json, Person.class);

        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        Resolver resolver = new SimpleResolver();

        // The constructor for Person expects (String, int).  Because the missing
        // field resolves to null, the reflection call will attempt to pass null for
        // the primitive int which results in an IllegalArgumentException wrapped in
        // RuntimeException.  We verify that the exception is correctly wrapped.
        try {
            reader.read(json, resolver);
            fail("Expected RuntimeException because a primitive int cannot be null");
        } catch (RuntimeException e) {
            assertThat(e.getCause(), instanceOf(IllegalArgumentException.class));
        }
    }

    /* -------------------------------------------------
     *  7.  Edge case – non‑record class should fail
     * ------------------------------------------------- */
    private static class NotARecord { }

    @Test
    public void testRecordReader_nonRecordClass_throwsRuntimeException() throws Exception {
        JsonObject json = new JsonObject();
        json.put("dummy", "value");

        Field javaTypeField = JsonObject.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);
        javaTypeField.set(json, NotARecord.class);

        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        Resolver resolver = new SimpleResolver();

        try {
            reader.read(json, resolver);
            fail("Expected RuntimeException because the class is not a record");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), containsString("Record de-serialization"));
            // The underlying cause is likely a NullPointerException when iterating over recordComponents
            assertNotNull(e.getCause());
        }
    }

    /* -------------------------------------------------
     *  8.  Edge case – Resolver throws an exception
     * ------------------------------------------------- */
    private static class ExplodingResolver extends SimpleResolver {
        @Override public boolean valueToTarget(JsonObject jsonObject) {
            throw new RuntimeException("Resolver exploded");
        }
    }

    @Test
    public void testRecordReader_resolverExceptionWrapped() throws Exception {
        JsonObject json = new JsonObject();
        json.put("name", "Bob");
        json.put("age", 45);

        Field javaTypeField = JsonObject.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);
        javaTypeField.set(json, Person.class);

        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        Resolver resolver = new ExplodingResolver();

        try {
            reader.read(json, resolver);
            fail("Expected RuntimeException because resolver threw an exception");
        } catch (RuntimeException e) {
            // The original RuntimeException from the resolver should be the cause
            assertThat(e.getCause(), instanceOf(RuntimeException.class));
            assertEquals("Resolver exploded", e.getCause().getMessage());
        }
    }

    /* -------------------------------------------------
     *  9.  Edge case – jsonObj.getJavaType() is null
     * ------------------------------------------------- */
    @Test
    public void testRecordReader_nullJavaType_throwsRuntimeException() throws Exception {
        JsonObject json = new JsonObject();
        json.put("name", "Charlie");
        json.put("age", 22);
        // do NOT set javaType; it stays null

        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        Resolver resolver = new SimpleResolver();

        try {
            reader.read(json, resolver);
            fail("Expected RuntimeException because java type is null");
        } catch (RuntimeException e) {
            // The NullPointerException (or similar) should be wrapped
            assertNotNull(e.getCause());
        }
    }
}
