package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link RecordFactory} and its inner {@link RecordFactory.RecordReader}.
 *
 * The suite covers:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic functional tests</li>
 *   <li>Edge‑case handling (missing fields, extra fields, null values)</li>
 *   <li>Exception scenarios (non‑record class, reflection failures)</li>
 * </ul>
 */
public class RecordFactoryTest {

    /** --------------------------------------------------------------------- *
     *  Helper classes used only by the tests
     *  --------------------------------------------------------------------- */

    /** Simple Java record (requires Java 16+). */
    public record Person(String name, int age) {}

    /** A regular class – not a record. Used to provoke the “record only” error. */
    public static class NotARecord {
        public final String foo;
        public NotARecord(String foo) { this.foo = foo; }
    }

    /**
     * Minimal concrete {@link Resolver}. All abstract methods are implemented
     * as no‑ops because {@link RecordFactory.RecordReader} never invokes them
     * during the tests – only {@link #valueToTarget(JsonObject)} is used.
     */
    public static class SimpleResolver extends Resolver {
        public SimpleResolver() {
            super(new ReadOptions(), new ReferenceTracker(), null);
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return o; // return the raw object – we never hit this path in our tests
        }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object resolveArray(java.lang.reflect.Type suggestedType,
                                                java.util.List<Object> list) {
            return null; // not needed for these tests
        }

        /**
         * By default we do **not** convert the JsonObject to a target instance.
         * Individual tests can override this behaviour by subclassing SimpleResolver.
         */
        @Override public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
    }

    /** --------------------------------------------------------------------- *
     *  1. Public method extraction verification (informal – just compile‑time)
     *  --------------------------------------------------------------------- */

    @Test
    public void testIsObjectFinalReturnsTrue() {
        RecordFactory factory = new RecordFactory(); // private ctor – use reflection
        // The constructor is private; obtain an instance via reflection.
        try {
            java.lang.reflect.Constructor<RecordFactory> ctor =
                    RecordFactory.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            RecordFactory instance = ctor.newInstance();
            assertTrue("RecordFactory.isObjectFinal() must return true", instance.isObjectFinal());
        } catch (Exception e) {
            fail("Failed to instantiate RecordFactory via reflection: " + e);
        }
    }

    /** --------------------------------------------------------------------- *
     *  2. Basic happy‑path test for RecordReader.read(...)
     *  --------------------------------------------------------------------- */

    @Test
    public void testRecordReaderCreatesRecordSuccessfully() throws Exception {
        // Build a JsonObject that mimics the JSON representation of a Person record.
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put("age", 30);

        // Set the raw type (the class to be instantiated) via reflection.
        // JsonObject inherits a hidden field called "type" (used by JsonReader internals).
        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(json, Person.class);

        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        SimpleResolver resolver = new SimpleResolver();

        Object result = reader.read(json, resolver);
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of Person", result instanceof Person);

        Person person = (Person) result;
        assertEquals("Alice", person.name());
        assertEquals(30, person.age());
    }

    /** --------------------------------------------------------------------- *
     *  3. Edge case – missing field (null value handling)
     *  --------------------------------------------------------------------- */

    @Test
    public void testRecordReaderHandlesMissingFieldAsNull() throws Exception {
        JsonObject json = new JsonObject();
        json.put("name", "Bob");          // age is missing → should become null / default
        // Set raw type to Person
        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(json, Person.class);

        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        SimpleResolver resolver = new SimpleResolver();

        Object result = reader.read(json, resolver);
        assertNotNull(result);
        Person person = (Person) result;
        assertEquals("Bob", person.name());
        // Primitive int cannot be null; Java records will use 0 as the default when the
        // constructor receives a null for an int (auto‑unboxing). Hence we expect 0.
        assertEquals(0, person.age());
    }

    /** --------------------------------------------------------------------- *
     *  4. Edge case – extra field (should be ignored)
     *  --------------------------------------------------------------------- */

    @Test
    public void testRecordReaderIgnoresExtraJsonFields() throws Exception {
        JsonObject json = new JsonObject();
        json.put("name", "Carol");
        json.put("age", 25);
        json.put("extra", "ignored"); // not a component of Person

        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(json, Person.class);

        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        SimpleResolver resolver = new SimpleResolver();

        Object result = reader.read(json, resolver);
        assertNotNull(result);
        Person person = (Person) result;
        assertEquals("Carol", person.name());
        assertEquals(25, person.age());
    }

    /** --------------------------------------------------------------------- *
     *  5. Edge case – resolver converts a JsonObject to a target (valueToTarget = true)
     *  --------------------------------------------------------------------- */

    @Test
    public void testRecordReaderUsesResolverValueToTarget() throws Exception {
        JsonObject json = new JsonObject();
        json.put("name", "Dave");
        json.put("age", 40);

        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(json, Person.class);

        // Resolver that pretends to have already resolved the value for the "age" component.
        SimpleResolver resolver = new SimpleResolver() {
            @Override public boolean valueToTarget(JsonObject jsonObject) {
                // Simulate that the resolver has produced a target instance for the age component.
                // We set the target to the integer value + 1 to prove the conversion took place.
                if (jsonObject.getValue() instanceof Integer) {
                    jsonObject.setTarget(((Integer) jsonObject.getValue()) + 1);
                    return true;
                }
                return false;
            }
        };

        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        Person person = (Person) reader.read(json, resolver);
        assertEquals("Dave", person.name());
        // Because the resolver added +1, we expect 41 instead of the original 40.
        assertEquals(41, person.age());
    }

    /** --------------------------------------------------------------------- *
     *  6. Exception scenario – non‑record class should raise RuntimeException
     *  --------------------------------------------------------------------- */

    @Test
    public void testRecordReaderThrowsWhenClassIsNotARecord() throws Exception {
        JsonObject json = new JsonObject();
        json.put("foo", "bar");

        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(json, NotARecord.class); // Not a record

        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        SimpleResolver resolver = new SimpleResolver();

        try {
            reader.read(json, resolver);
            fail("Expected RuntimeException because NotARecord is not a Java record");
        } catch (RuntimeException e) {
            // The message from the catch‑all block is generic – we only verify the cause type.
            assertTrue(e.getCause() instanceof Exception ||
                       e.getCause() instanceof NoSuchMethodException ||
                       e.getMessage().contains("Record de-serialization"));
        }
    }

    /** --------------------------------------------------------------------- *
     *  7. Exception scenario – constructor not accessible (simulated via reflection)
     *  --------------------------------------------------------------------- *
     *
     *  Java records always have a canonical constructor, so this situation cannot
     *  naturally occur.  We instead provoke a generic Exception by passing a malformed
     *  JsonObject that causes the reflective call to `newInstance` to fail (e.g., wrong
     *  parameter type).  The test confirms that the outer RuntimeException is thrown.
     */

    @Test
    public void testRecordReaderWrapsReflectionExceptions() throws Exception {
        JsonObject json = new JsonObject();
        json.put("name", 12345); // wrong type: int instead of String
        json.put("age", "notAnInt"); // wrong type: String instead of int

        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(json, Person.class);

        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        SimpleResolver resolver = new SimpleResolver();

        try {
            reader.read(json, resolver);
            fail("Expected RuntimeException due to mismatched constructor argument types");
        } catch (RuntimeException e) {
            // The root cause should be an InvocationTargetException or IllegalArgumentException.
            assertNotNull(e.getCause());
        }
    }
}
