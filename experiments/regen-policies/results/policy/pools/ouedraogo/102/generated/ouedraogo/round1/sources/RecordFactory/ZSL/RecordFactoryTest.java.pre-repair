package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class RecordFactoryTest {

    /**
     * Simple Java record used for testing the {@link RecordFactory.RecordReader}.
     * Records are available since Java 16. The test suite assumes the runtime JDK
     * is 16 or newer.
     */
    public record Person(String name, int age) {
    }

    /**
     * Minimal concrete {@link Resolver} implementation that does **not**
     * resolve any JsonObject to a target value. All abstract methods are
     * implemented as no‑ops or simple stubs because the {@link RecordReader}
     * only calls {@code valueToTarget()}.
     */
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(new ReadOptions(), new ReferenceTracker(), null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op for testing
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op for testing
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op for testing
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
            return null;
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            // Always return false – we want the RecordReader to use the raw value.
            return false;
        }
    }

    /**
     * Verify that the {@code isObjectFinal()} method reports {@code true}
     * as required by the contract of {@link com.cedarsoftware.io.JsonReader.ClassFactory}.
     */
    @Test
    public void testIsObjectFinalReturnsTrue() throws Exception {
        // RecordFactory has a private constructor – use reflection to instantiate it.
        Constructor<RecordFactory> ctor = RecordFactory.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        RecordFactory factory = ctor.newInstance();

        assertTrue("RecordFactory.isObjectFinal() must return true", factory.isObjectFinal());
    }

    /**
     * Test that {@link RecordFactory.RecordReader#read(Object, Resolver)} correctly
     * reconstructs a Java record from a {@link JsonObject}. The test builds a JsonObject
     * that mimics the structure produced by the JSON‑IO library and then validates that
     * the returned instance is a {@code Person} record with the expected component values.
     */
    @Test
    public void testRecordReaderCreatesRecordSuccessfully() {
        // -------------------------------------------------
        // 1️⃣ Build the JsonObject that represents the record.
        // -------------------------------------------------
        JsonObject json = new JsonObject();

        // Populate the map with the record component names and their JSON values.
        json.put("name", "Alice");
        json.put("age", 30);

        // Tell the JsonObject which Java type it represents.
        // The JsonObject API (not shown in the excerpt) provides a `setType` method.
        json.setType(Person.class);        // raw type used by RecordFactory
        // The same method is also used by the library to retrieve the class via `getRawType()`.
        // (If the method were named differently the test would need to use reflection,
        // but the library expects `setType`/`getRawType` pair.)

        // -------------------------------------------------
        // 2️⃣ Create a dummy resolver (no custom value handling).
        // -------------------------------------------------
        Resolver resolver = new DummyResolver();

        // -------------------------------------------------
        // 3️⃣ Invoke the RecordReader.
        // -------------------------------------------------
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        Object result = reader.read(json, resolver);

        // -------------------------------------------------
        // 4️⃣ Verify the result.
        // -------------------------------------------------
        assertNotNull("Result of RecordReader.read must not be null", result);
        assertTrue("Result must be an instance of Person", result instanceof Person);

        Person person = (Person) result;
        assertEquals("Person.name must match the JSON value", "Alice", person.name());
        assertEquals("Person.age must match the JSON value", 30, person.age());
    }

    /**
     * Ensure that the {@link RecordFactory.RecordReader} throws a
     * {@link RuntimeException} with a clear message when the underlying
     * class is **not** a record (i.e., {@code Class#getRecordComponents()}
     * returns {@code null}). This mimics the situation where the factory is
     * used with a non‑record type.
     */
    @Test
    public void testRecordReaderThrowsWhenNotARecord() {
        // A regular (non‑record) class.
        class NotARecord {
            private final String foo;

            NotARecord(String foo) {
                this.foo = foo;
            }
        }

        JsonObject json = new JsonObject();
        json.put("foo", "bar");
        json.setType(NotARecord.class); // raw type is NOT a record

        Resolver resolver = new DummyResolver();
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();

        try {
            reader.read(json, resolver);
            fail("Expected RuntimeException because the class is not a record");
        } catch (RuntimeException ex) {
            // The factory wraps any reflection problem in a RuntimeException.
            // The exact message is not part of the public contract,
            // but we can assert that it mentions "record" to ensure the
            // correct failure path was taken.
            assertTrue("Exception message should mention 'record'",
                    ex.getMessage().toLowerCase().contains("record"));
        }
    }

    /**
     * Verify that the private constructor of {@link RecordFactory} cannot be
     * invoked without setting accessibility. This test is defensive – it
     * confirms the class truly hides its default constructor.
     */
    @Test
    public void testPrivateConstructorIsInaccessibleWithoutReflection() {
        try {
            Constructor<RecordFactory> ctor = RecordFactory.class.getDeclaredConstructor();
            // Do NOT set accessible – the call should fail.
            ctor.newInstance();
            fail("Expected IllegalAccessException when invoking private constructor without setAccessible(true)");
        } catch (IllegalAccessException e) {
            // Expected path – the constructor is private.
        } catch (Exception e) {
            // Any other exception means the test setup is wrong.
            fail("Unexpected exception: " + e);
        }
    }
}
