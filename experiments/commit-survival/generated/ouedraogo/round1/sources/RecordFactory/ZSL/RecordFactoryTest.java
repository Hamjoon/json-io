package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Collections;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link RecordFactory} and its inner {@link RecordFactory.RecordReader}.
 * <p>
 * The tests create a simple Java {@code record} (available since Java 16) and
 * verify that {@code RecordReader.read(...)} correctly instantiates the record
 * using reflection.  A minimal concrete {@link Resolver} implementation is
 * provided so that the test does not rely on any external mocking framework.
 * </p>
 */
public class RecordFactoryTest {

    /**
     * Simple record used for the tests.  The component order of a record is the
     * order of the constructor parameters – exactly what {@code RecordFactory}
     * expects.
     */
    public record Person(String name, int age) {}

    /**
     * A {@link JsonObject} subclass that allows us to inject the Java type that
     * the {@code RecordReader} expects.  The library provides {@code getJavaType()}
     * and {@code setJavaType(Class)} methods (they are not listed in the public
     * API snippet but exist in the real library).  Overriding the getter gives us
     * a clean way to create the needed test object without using reflection on
     * private fields.
     */
    private static class TestJsonObject extends JsonObject {
        private final Class<?> javaType;

        TestJsonObject(Class<?> javaType) {
            this.javaType = javaType;
        }

        @Override
        public Class<?> getJavaType() {
            return javaType;
        }
    }

    /**
     * Minimal concrete {@link Resolver}.  Only {@link #valueToTarget(JsonObject)}
     * is required for the {@code RecordReader} logic; all other abstract methods
     * are stubbed because they are never invoked by the code under test.
     */
    private static class SimpleResolver extends Resolver {
        private final java.util.function.BiFunction<JsonObject, Class<?>, Boolean> valueToTargetFn;

        SimpleResolver(java.util.function.BiFunction<JsonObject, Class<?>, Boolean> valueToTargetFn) {
            super(null, null, null);
            this.valueToTargetFn = valueToTargetFn;
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            // The RecordReader creates a fresh JsonObject for each record component,
            // sets its Java type, and then calls this method.
            // The supplied function decides whether to replace the value with a target.
            Class<?> type = jsonObject.getJavaType();
            return valueToTargetFn.apply(jsonObject, type);
        }

        // -----------------------------------------------------------------
        // The remaining abstract methods are not used by RecordFactory and are
        // therefore implemented as no‑ops or with simple defaults.
        // -----------------------------------------------------------------
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {}
        @Override public void traverseSpecificType(JsonObject jsonObj) {}
        @Override public void push(JsonObject jsonObject) {}
        @Override public void traverseMap(JsonObject jsonObj) {}
        @Override public boolean isConvertable(Class<?> type) { return false; }
        @Override public <T> T toJavaObjects(JsonObject rootObj, Class<T> root) { return null; }
        @Override public <T> T traverseJsonObject(JsonObject root) { return null; }
        @Override public ReadOptions getReadOptions() { return null; }
        @Override public ReferenceTracker getReferences() { return null; }
        @Override public Converter getConverter() { return null; }
        @Override public com.cedarsoftware.io.SealedSupplier getSealedSupplier() { return null; }
    }

    /**
     * Helper that creates a {@link TestJsonObject} populated with the fields of the
     * supplied record component values.
     */
    private static TestJsonObject createJsonForPerson(String name, int age) {
        TestJsonObject json = new TestJsonObject(Person.class);
        json.put("name", name);
        json.put("age", age);
        return json;
    }

    @Test
    public void testIsObjectFinalReturnsTrue() throws Exception {
        // RecordFactory has a private no‑arg constructor.
        Constructor<RecordFactory> ctor = RecordFactory.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        RecordFactory factory = ctor.newInstance();

        assertTrue("RecordFactory.isObjectFinal() must return true", factory.isObjectFinal());
    }

    @Test
    public void testRecordReaderCreatesRecordWithPlainValues() {
        // Arrange – JSON representation of a Person record.
        JsonObject json = createJsonForPerson("Alice", 30);

        // Resolver that never substitutes a target (always returns false).
        Resolver resolver = new SimpleResolver((obj, type) -> false);

        // Act
        Object result = new RecordFactory.RecordReader().read(json, resolver);

        // Assert
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Name should be taken from JSON", "Alice", person.name());
        assertEquals("Age should be taken from JSON", 30, person.age());
    }

    @Test
    public void testRecordReaderUsesResolverTargetWhenRequested() {
        // Arrange – JSON with original values that will be overridden by the resolver.
        JsonObject json = createJsonForPerson("Bob", 45);

        // Resolver that replaces the String component with a different value.
        Resolver resolver = new SimpleResolver((obj, type) -> {
            if (type == String.class) {
                // The RecordReader expects the resolver to have placed the target
                // inside the JsonObject.  The library provides setFinishedTarget for that.
                obj.setFinishedTarget("ReplacedName", true);
                return true; // signal that a target is available
            }
            return false; // for all other types use the raw value
        });

        // Act
        Object result = new RecordFactory.RecordReader().read(json, resolver);

        // Assert
        assertTrue(result instanceof Person);
        Person person = (Person) result;
        assertEquals("Resolver should have replaced the name", "ReplacedName", person.name());
        assertEquals("Age should remain unchanged", 45, person.age());
    }

    @Test
    public void testRecordReaderPropagatesResolverExceptionAsRuntimeException() {
        // Arrange – JSON for a record.
        JsonObject json = createJsonForPerson("Charlie", 22);

        // Resolver that throws a checked exception inside valueToTarget.
        Resolver badResolver = new SimpleResolver((obj, type) -> {
            throw new IllegalStateException("resolver failure");
        });

        // Act & Assert – the IllegalStateException is wrapped in RuntimeException.
        try {
            new RecordFactory.RecordReader().read(json, badResolver);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException ex) {
            assertTrue("Cause should be IllegalStateException",
                    ex.getCause() instanceof IllegalStateException);
            assertEquals("resolver failure", ex.getCause().getMessage());
        }
    }
}
