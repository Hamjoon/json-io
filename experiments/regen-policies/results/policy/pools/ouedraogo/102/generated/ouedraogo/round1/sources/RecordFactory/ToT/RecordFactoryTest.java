package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class RecordFactoryTest {

    /* ------------------------------------------------------------
     * Minimal concrete Resolver needed for the happy‑path tests.
     * All abstract methods are implemented with no‑op behaviour.
     * ------------------------------------------------------------ */
    private static class MinimalResolver extends Resolver {
        public MinimalResolver() {
            super(null, null, null); // all dependencies are optional for our tests
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op – we never traverse nested objects in these tests
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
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
        protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
            return null;
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            // For the purpose of these tests we never resolve to a pre‑existing target.
            // Returning false forces the RecordFactory to use the raw value.
            return false;
        }
    }

    /* ------------------------------------------------------------
     * Simple Java record used for the successful deserialization test.
     * ------------------------------------------------------------ */
    public record SimpleRecord(int id, String name) {}

    /* ------------------------------------------------------------
     * Helper that sets the raw type on a JsonObject via reflection.
     * The library's JsonObject class (in the real source) inherits a
     * protected setType(Class<?>) method from JsonValue – it is not
     * part of the public API listed, therefore we reach it reflectively.
     * ------------------------------------------------------------ */
    private static void setRawType(JsonObject json, Class<?> rawType) throws Exception {
        Method setType = json.getClass().getSuperclass().getDeclaredMethod("setType", Class.class);
        setType.setAccessible(true);
        setType.invoke(json, rawType);
    }

    @Test
    public void testIsObjectFinalReturnsTrue() {
        RecordFactory factory = new RecordFactory(); // private ctor, use reflection
        // The constructor is private – obtain an instance via reflection
        try {
            java.lang.reflect.Constructor<RecordFactory> ctor = RecordFactory.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            factory = ctor.newInstance();
        } catch (Exception e) {
            fail("Unable to instantiate RecordFactory via reflection: " + e);
        }

        assertTrue("RecordFactory should report objects as final", factory.isObjectFinal());
    }

    @Test
    public void testRecordReaderDeserializesSimpleRecord() throws Exception {
        // Build a JsonObject that mimics what JsonReader would have produced
        JsonObject json = new JsonObject();
        setRawType(json, SimpleRecord.class);
        json.put("id", 42);
        json.put("name", "Cedar");

        // Use the minimal resolver that never resolves to a pre‑existing target
        Resolver resolver = new MinimalResolver();

        // Invoke the RecordReader
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        Object result = reader.read(json, resolver);

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of SimpleRecord", result instanceof SimpleRecord);
        SimpleRecord record = (SimpleRecord) result;
        assertEquals(42, record.id());
        assertEquals("Cedar", record.name());
    }

    @Test
    public void testRecordReaderHandlesMissingComponent() throws Exception {
        // JsonObject missing the 'name' component
        JsonObject json = new JsonObject();
        setRawType(json, SimpleRecord.class);
        json.put("id", 7);
        // deliberately omit 'name'

        Resolver resolver = new MinimalResolver();
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();

        try {
            reader.read(json, resolver);
            fail("Expected RuntimeException due to missing constructor argument");
        } catch (RuntimeException e) {
            // The underlying cause should be an IllegalArgumentException from reflection
            assertTrue(e.getCause() instanceof IllegalArgumentException ||
                       e.getCause() instanceof java.lang.IllegalArgumentException);
        }
    }

    @Test
    public void testRecordReaderWithNullResolverThrowsRuntimeException() throws Exception {
        JsonObject json = new JsonObject();
        setRawType(json, SimpleRecord.class);
        json.put("id", 1);
        json.put("name", "nullResolver");

        // Pass null resolver – the code will NPE inside the try‑block and be wrapped.
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();

        try {
            reader.read(json, null);
            fail("Expected RuntimeException when resolver is null");
        } catch (RuntimeException e) {
            assertTrue(e.getCause() instanceof NullPointerException);
        }
    }

    @Test
    public void testRecordReaderThrowsWhenClassIsNotARecord() throws Exception {
        // Use a regular (non‑record) class
        class NotARecord {
            private final int x;
            NotARecord(int x) { this.x = x; }
        }

        JsonObject json = new JsonObject();
        setRawType(json, NotARecord.class);
        json.put("x", 10);

        Resolver resolver = new MinimalResolver();
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();

        try {
            reader.read(json, resolver);
            fail("Expected RuntimeException because the target class is not a record");
        } catch (RuntimeException e) {
            // The library will hit a NullPointerException when it tries to iterate over null components.
            assertTrue(e.getCause() instanceof NullPointerException);
        }
    }
}
