package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class RecordFactoryTest {

    /**
     * Basic sanity test for the {@code isObjectFinal()} method.
     */
    @Test
    public void testIsObjectFinal() {
        RecordFactory factory = new RecordFactory();
        assertTrue("RecordFactory should report objects are final", factory.isObjectFinal());
    }

    /**
     * The {@code RecordReader.read(Object, Resolver)} method first casts the supplied
     * object to {@code JsonObject}. Supplying an object of a different type should cause a
     * {@code ClassCastException} which is caught and wrapped in a {@code RuntimeException}.
     */
    @Test
    public void testRecordReaderRead_WithInvalidJsonObject_ThrowsRuntimeException() {
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();

        // Pass a plain String instead of a JsonObject – this will force the cast to fail.
        String notAJsonObject = "I am not a JsonObject";

        try {
            reader.read(notAJsonObject, null);
            fail("Expected RuntimeException because the input is not a JsonObject");
        } catch (RuntimeException e) {
            // The cause should be a ClassCastException.
            assertTrue("Root cause should be ClassCastException",
                    e.getCause() instanceof ClassCastException);
        }
    }

    /**
     * When a {@code null} {@code Resolver} is supplied, the code eventually calls
     * {@code resolver.valueToTarget(...)} which results in a {@code NullPointerException}.
     * The NPE is caught and wrapped in a {@code RuntimeException}.
     *
     * This test constructs a minimal {@code JsonObject} that looks like a record
     * (the internal {@code rawType} field is set via reflection). The actual record type
     * is irrelevant because the method fails earlier when it tries to use the null resolver.
     */
    @Test
    public void testRecordReaderRead_WithNullResolver_ThrowsRuntimeException() throws Exception {
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();

        // Create a JsonObject instance and populate it with a dummy field.
        JsonObject json = new JsonObject();
        json.put("dummy", "value");

        // The JsonObject implementation (in the real library) holds the target Java type in a
        // private field – we set that field via reflection so that the code can call
        // jsonObj.getRawType().
        // The field name is not part of the public API; the library stores it in a field
        // called "type" in the superclass JsonValue.  We locate it reflectively.
        Field typeField = null;
        Class<?> cls = json.getClass();
        while (cls != null && typeField == null) {
            try {
                typeField = cls.getDeclaredField("type");
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            }
        }
        assertNotNull("Unable to locate the internal 'type' field in JsonObject hierarchy", typeField);
        typeField.setAccessible(true);
        // Use a simple record class defined locally for the test.
        typeField.set(json, SimpleRecord.class);

        try {
            reader.read(json, null);
            fail("Expected RuntimeException because resolver is null");
        } catch (RuntimeException e) {
            // The root cause should be a NullPointerException from resolver.valueToTarget(...)
            assertTrue("Root cause should be NullPointerException",
                    e.getCause() instanceof NullPointerException);
        }
    }

    /**
     * Verify that the {@code RecordReader.read(...)} method throws a RuntimeException
     * with a clear message when the supplied class is not a record (i.e., it has no
     * record components).  We achieve this by setting the internal type to a regular
     * class (java.lang.String).  The code attempts to invoke {@code Class.getRecordComponents()}
     * which returns {@code null} for non‑record classes, leading to a NullPointerException
     * that is wrapped in a RuntimeException.
     */
    @Test
    public void testRecordReaderRead_WithNonRecordClass_ThrowsRuntimeException() throws Exception {
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();

        JsonObject json = new JsonObject();
        json.put("anyKey", "anyValue");

        // Set the internal type to a non‑record class (String) via reflection.
        Field typeField = null;
        Class<?> cls = json.getClass();
        while (cls != null && typeField == null) {
            try {
                typeField = cls.getDeclaredField("type");
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            }
        }
        assertNotNull("Unable to locate the internal 'type' field in JsonObject hierarchy", typeField);
        typeField.setAccessible(true);
        typeField.set(json, String.class);

        // Use a simple Resolver implementation that does nothing but satisfies the abstract class.
        // The library provides a concrete implementation via JsonReader; we can obtain one by
        // constructing a JsonReader with a dummy resolver (null) and then retrieving its resolver.
        // However, JsonReader's constructor that takes a Resolver expects a concrete subclass.
        // To stay within the rules we create an anonymous subclass of Resolver – this is
        // allowed because Resolver is part of the library and we are providing a concrete
        // implementation for the test only.
        Resolver dummyResolver = new Resolver(null, null, null) {
            @Override
            public void traverseFields(JsonObject jsonObj) { }
            @Override
            protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) { return null; }
            @Override
            protected void traverseCollection(JsonObject jsonObj) { }
            @Override
            protected void traverseArray(JsonObject jsonObj) { }
            @Override
            protected void traverseMap(JsonObject jsonObj) { }
            @Override
            public boolean valueToTarget(JsonObject jsonObject) { return false; }
        };

        try {
            reader.read(json, dummyResolver);
            fail("Expected RuntimeException because the target type is not a record");
        } catch (RuntimeException e) {
            // The cause should be a NullPointerException when the code tries to iterate over
            // a null array of record components.
            assertTrue("Root cause should be NullPointerException",
                    e.getCause() instanceof NullPointerException);
        }
    }

    // ----------------------------------------------------------------------
    // Helper record used in the tests – a simple Java 16+ record.
    // ----------------------------------------------------------------------
    public record SimpleRecord(String name, int id) { }
}
