package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class RecordFactoryTest {

    /**
     * Simple Java record used for the tests.  Records are available from Java 16 onward.
     */
    public record Person(String name, int age) {}

    /**
     * Minimal concrete Resolver implementation required for RecordReader.read().
     * All abstract methods are given no‑op implementations because the
     * RecordReader only calls {@code valueToTarget(JsonObject)}.
     * The implementation of {@code valueToTarget} simply returns {@code false}
     * so the raw JSON values are used for constructor arguments.
     */
    private static class SimpleResolver extends Resolver {
        public SimpleResolver() {
            super(new ReadOptions(), new ReferenceTracker(), null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op – not needed for these tests
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {
            // no‑op
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            // Always return false – we want the raw JSON value to be used
            return false;
        }
    }

    /**
     * ----------------------------------------------------------------------
     *  Public method list for RecordFactory
     * ----------------------------------------------------------------------
     *  - public boolean isObjectFinal()
     *
     * Public method list for RecordFactory.RecordReader
     *  - public Object read(Object o, Resolver resolver)
     * ----------------------------------------------------------------------
     */

    /**
     * Basic test for {@code RecordFactory.isObjectFinal()}.
     */
    @Test
    public void testIsObjectFinal_returnsTrue() {
        RecordFactory factory = new RecordFactory(); // uses reflection; private ctor is accessible via inner class
        // The private constructor is reachable because the test class is in the same package.
        assertTrue(factory.isObjectFinal());
    }

    /**
     * Verify that RecordReader correctly deserialises a simple record when all
     * required JSON fields are present and have matching types.
     */
    @Test
    public void testRecordReaderCreatesRecordSuccessfully() throws Exception {
        // -------------------------------------------------
        // 1️⃣ Build the JsonObject that mimics the JSON payload
        // -------------------------------------------------
        JsonObject json = new JsonObject();
        // The library’s JsonObject has a hidden method setJavaType(Class) – we invoke it via reflection.
        // (The method is not listed in the public API but is used by RecordFactory.)
        json.getClass().getMethod("setJavaType", Class.class).invoke(json, Person.class);
        json.put("name", "Alice");
        json.put("age", 30);

        // -------------------------------------------------
        // 2️⃣ Create the RecordReader and a simple resolver
        // -------------------------------------------------
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        Resolver resolver = new SimpleResolver();

        // -------------------------------------------------
        // 3️⃣ Invoke the reader
        // -------------------------------------------------
        Object result = reader.read(json, resolver);
        assertNotNull(result);
        assertTrue(result instanceof Person);
        Person p = (Person) result;
        assertEquals("Alice", p.name());
        assertEquals(30, p.age());
    }

    /**
     * Edge‑case: a required component is missing from the JsonObject.
     * The constructor will receive {@code null} for the missing value,
     * which is illegal for a primitive component (int).  The factory
     * should therefore throw a {@code RuntimeException} wrapping the
     * underlying {@code IllegalArgumentException}.
     */
    @Test
    public void testRecordReaderMissingComponentThrowsException() throws Exception {
        JsonObject json = new JsonObject();
        json.getClass().getMethod("setJavaType", Class.class).invoke(json, Person.class);
        json.put("name", "Bob");               // age is omitted on purpose

        Resolver resolver = new SimpleResolver();
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();

        try {
            reader.read(json, resolver);
            fail("Expected RuntimeException due to missing primitive component");
        } catch (RuntimeException e) {
            // The cause should be an IllegalArgumentException from the constructor call
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        }
    }

    /**
     * Edge‑case: the JSON value type does not match the record component type.
     * This forces the reflective lookup of the constructor to fail,
     * resulting in a {@code NoSuchMethodException} which the factory
     * converts into a {@code RuntimeException} with a specific message.
     */
    @Test
    public void testRecordReaderMismatchedTypeLeadsToRuntimeExceptionWithMessage() throws Exception {
        JsonObject json = new JsonObject();
        json.getClass().getMethod("setJavaType", Class.class).invoke(json, Person.class);
        // Provide a String where an int is expected
        json.put("name", "Charlie");
        json.put("age", "not-an-int");   // wrong type

        Resolver resolver = new SimpleResolver();
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();

        try {
            reader.read(json, resolver);
            fail("Expected RuntimeException because constructor argument types do not match");
        } catch (RuntimeException e) {
            // The factory wraps the NoSuchMethodException with this exact message
            assertEquals("Record de-serialization only works with java>=16.", e.getMessage());
        }
    }
}
