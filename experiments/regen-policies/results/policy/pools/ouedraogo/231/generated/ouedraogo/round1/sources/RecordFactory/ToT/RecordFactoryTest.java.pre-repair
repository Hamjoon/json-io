package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import org.junit.Test;

import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link RecordFactory}.
 *
 * <p>
 * The tests cover:
 * <ul>
 *   <li>{@link RecordFactory#newInstance(Class, JsonObject, Resolver)}</li>
 *   <li>{@link RecordFactory.RecordReader#read(Object, Resolver)}</li>
 *   <li>{@link RecordFactory#isObjectFinal()}</li>
 * </ul>
 * All objects are created using real library classes – no mocking frameworks are used.
 * </p>
 */
public class RecordFactoryTest {

    /** Simple Java record used for the tests (requires Java 16+). */
    public record Person(String name, int age) {}

    /**
     * Minimal concrete {@link Resolver}. The abstract methods are implemented as no‑ops
     * because the {@code RecordFactory} only calls {@link Resolver#valueToTarget(JsonObject)}.
     * The default implementation of {@code valueToTarget} simply returns {@code false},
     * which forces the factory to use the raw JSON value.
     */
    private static class SimpleResolver extends Resolver {
        public SimpleResolver() {
            super(new ReadOptions(), new ReferenceTracker(), null);
        }

        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) { return o; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) { return null; }
    }

    /**
     * {@link JsonObject} subclass that exposes the {@code getRawType()} method required by
     * {@link RecordFactory.RecordReader}. The library’s real {@code JsonObject} implements this
     * method internally; the subclass simply returns the type supplied at construction time.
     */
    private static class TestJsonObject extends JsonObject {
        private final Class<?> rawType;

        public TestJsonObject(Class<?> rawType) {
            this.rawType = rawType;
        }

        public Class<?> getRawType() {
            return rawType;
        }
    }

    /** Helper that builds a {@link JsonObject} containing the given name/value pairs. */
    private static JsonObject jsonForPerson(String name, int age) {
        JsonObject obj = new JsonObject();
        obj.put("name", name);
        obj.put("age", age);
        return obj;
    }

    @Test
    public void testNewInstanceCreatesRecordCorrectly() {
        RecordFactory factory = new RecordFactory();
        JsonObject json = jsonForPerson("Alice", 30);
        Resolver resolver = new SimpleResolver();

        Object result = factory.newInstance(Person.class, json, resolver);
        assertTrue("Result should be a Person record", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Alice", person.name());
        assertEquals(30, person.age());
    }

    @Test
    public void testNewInstanceWithMissingFieldUsesNull() {
        RecordFactory factory = new RecordFactory();
        JsonObject json = new JsonObject();
        json.put("name", "Bob"); // 'age' is omitted => null will be passed to the constructor
        Resolver resolver = new SimpleResolver();

        // The constructor of a record will throw NullPointerException for a primitive
        // when null is supplied, therefore we expect a RuntimeException from the factory.
        try {
            factory.newInstance(Person.class, json, resolver);
            fail("Expected RuntimeException because primitive int field cannot be null");
        } catch (RuntimeException e) {
            // Expected path – the underlying cause should be a NullPointerException or
            // IllegalArgumentException from the reflective constructor invocation.
            assertTrue(e.getCause() instanceof IllegalArgumentException ||
                       e.getCause() instanceof NullPointerException);
        }
    }

    @Test
    public void testNewInstanceWhenClassIsNotARecordThrows() {
        RecordFactory factory = new RecordFactory();
        JsonObject json = new JsonObject();
        json.put("any", "value");
        Resolver resolver = new SimpleResolver();

        try {
            // java.lang.String is not a record; invoking the factory must fail.
            factory.newInstance(String.class, json, resolver);
            fail("Expected RuntimeException because the class is not a record");
        } catch (RuntimeException e) {
            // The factory wraps any reflective exception in a RuntimeException.
            assertTrue(e.getCause() instanceof NoSuchMethodException ||
                       e.getCause() instanceof NullPointerException);
        }
    }

    @Test
    public void testRecordReaderCreatesRecordCorrectly() {
        // Build a JsonObject that also reports the raw type (Person)
        TestJsonObject json = new TestJsonObject(Person.class);
        json.put("name", "Carol");
        json.put("age", 25);

        Resolver resolver = new SimpleResolver();
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();

        Object result = reader.read(json, resolver);
        assertTrue("Result should be a Person record", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Carol", person.name());
        assertEquals(25, person.age());
    }

    @Test
    public void testRecordReaderWhenRawTypeIsNotARecordThrows() {
        TestJsonObject json = new TestJsonObject(String.class);
        json.put("value", "ignored");
        Resolver resolver = new SimpleResolver();
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();

        try {
            reader.read(json, resolver);
            fail("Expected RuntimeException because raw type is not a record");
        } catch (RuntimeException e) {
            assertTrue(e.getCause() instanceof NoSuchMethodException ||
                       e.getCause() instanceof NullPointerException);
        }
    }

    @Test
    public void testIsObjectFinalAlwaysTrue() {
        RecordFactory factory = new RecordFactory();
        assertTrue("RecordFactory should always report objects as final", factory.isObjectFinal());
    }
}
