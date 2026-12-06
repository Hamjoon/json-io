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

public class RecordFactoryTest {

    /*** A simple Java 16 record used for the happy‑path test ***/
    public record Person(String name, int age) {}

    /*** A normal (non‑record) class used to provoke a failure ***/
    public static class NotARecord {
        public final String data;
        public NotARecord(String data) { this.data = data; }
    }

    /*** Minimal concrete Resolver – all abstract methods are no‑ops because the
     *   RecordReader only calls {@code valueToTarget}, which works with the
     *   default implementation. ***/
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(null, null, null);
        }
        @Override public void traverseFields(JsonObject jsonObj) { }
        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) { }
        @Override protected void traverseArray(JsonObject jsonObj) { }
        @Override public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) { }
    }

    /*** Helper to inject the target Java type into a JsonObject via reflection.
     *   The library’s public API does not expose a setter for the java type, but
     *   the {@code RecordReader} accesses it through {@code getJavaType()}. ***/
    private static void setJavaType(JsonObject jsonObj, Class<?> javaType) throws Exception {
        Field f = JsonObject.class.getDeclaredField("javaType");
        f.setAccessible(true);
        f.set(jsonObj, javaType);
    }

    @Test
    public void testIsObjectFinal() {
        RecordFactory factory = new RecordFactory();
        assertTrue("RecordFactory should report objects as final", factory.isObjectFinal());
    }

    @Test
    public void testReadValidRecord() throws Exception {
        // Build a JsonObject that mimics the serialized form of Person
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put("age", 30);
        setJavaType(json, Person.class);

        // Resolve values – the dummy resolver will simply return false, causing the
        // RecordReader to use the raw values from the JsonObject.
        Resolver resolver = new DummyResolver();

        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        Object result = reader.read(json, resolver);

        assertNotNull("Result must not be null", result);
        assertTrue("Result must be a Person record", result instanceof Person);
        Person p = (Person) result;
        assertEquals("Alice", p.name());
        assertEquals(30, p.age());
    }

    @Test
    public void testReadMissingPrimitiveFieldThrows() throws Exception {
        // Omit the primitive 'age' field – the constructor will receive null for an int,
        // which should cause an IllegalArgumentException wrapped in RuntimeException.
        JsonObject json = new JsonObject();
        json.put("name", "Bob"); // age missing
        setJavaType(json, Person.class);

        Resolver resolver = new DummyResolver();
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();

        try {
            reader.read(json, resolver);
            fail("Expected RuntimeException due to missing primitive field");
        } catch (RuntimeException e) {
            // The underlying cause is an IllegalArgumentException from Constructor.newInstance
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        }
    }

    @Test
    public void testReadNonRecordThrows() throws Exception {
        // Use a normal class – getRecordComponents will return null, leading to NPE
        JsonObject json = new JsonObject();
        json.put("data", "value");
        setJavaType(json, NotARecord.class);

        Resolver resolver = new DummyResolver();
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();

        try {
            reader.read(json, resolver);
            fail("Expected RuntimeException because target class is not a record");
        } catch (RuntimeException e) {
            // The exact message comes from the catch‑all block in RecordReader
            assertTrue(e.getMessage().contains("Record de-serialization"));
        }
    }

    @Test
    public void testReadWithResolverConvertingValue() throws Exception {
        // Simulate a resolver that converts a JSON string to an Integer.
        JsonObject json = new JsonObject();
        json.put("name", "Charlie");
        json.put("age", "42"); // age as a string, resolver will convert to Integer
        setJavaType(json, Person.class);

        // Custom resolver that pretends to convert the "age" field.
        Resolver resolver = new Resolver(null, null, null) {
            @Override public void traverseFields(JsonObject jsonObj) { }
            @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
            @Override protected void traverseCollection(JsonObject jsonObj) { }
            @Override protected void traverseArray(JsonObject jsonObj) { }
            @Override public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) { }

            @Override
            public boolean valueToTarget(JsonObject jsonObject) {
                // If the target type is Integer, convert the string value.
                if (Integer.class.equals(jsonObject.getJavaType())) {
                    jsonObject.setTarget(Integer.valueOf((String) jsonObject.getValue()));
                    return true;
                }
                return false;
            }
        };

        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        Object result = reader.read(json, resolver);
        assertTrue(result instanceof Person);
        Person p = (Person) result;
        assertEquals("Charlie", p.name());
        assertEquals(42, p.age());
    }
}
