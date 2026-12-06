package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class RecordFactoryTest {

    /**
     * Minimal concrete Resolver implementation that does **not** resolve values.
     * All abstract methods are implemented as no‑ops or simple stubs.
     */
    private static class SimpleResolver extends Resolver {
        public SimpleResolver() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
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
        protected void setArrayElement(Object array, int index, Object element) {
            // no‑op
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
            return null;
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            // always indicate that the value should be taken directly from jsonObject.getValue()
            return false;
        }
    }

    /**
     * Simple record used for the tests.  Records are available from Java 16 onward.
     */
    public record Person(String name, int age) {
    }

    @Test
    public void testNewInstanceCreatesRecordCorrectly() {
        // Build a JsonObject that mimics the JSON representation of a Person record.
        JsonObject json = new JsonObject();
        json.put("name", "John Doe");
        json.put("age", 42);

        RecordFactory factory = new RecordFactory();
        SimpleResolver resolver = new SimpleResolver();

        Object result = factory.newInstance(Person.class, json, resolver);

        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person p = (Person) result;
        assertEquals("John Doe", p.name());
        assertEquals(42, p.age());
    }

    @Test
    public void testIsObjectFinalAndJavaVersionGuard() throws Exception {
        RecordFactory factory = new RecordFactory();

        // ----------------------------------------------------------------------
        // 1. Verify that isObjectFinal() always returns true.
        // ----------------------------------------------------------------------
        assertTrue("RecordFactory.isObjectFinal() must return true", factory.isObjectFinal());

        // ----------------------------------------------------------------------
        // 2. Verify that when the internal JAVA_16_OR_ABOVE flag is forced to false,
        //    newInstance() throws the expected RuntimeException with the correct
        //    message.  The flag is a private static final boolean, so we use
        //    reflection to modify it for the duration of the test.
        // ----------------------------------------------------------------------
        Field flagField = RecordFactory.class.getDeclaredField("JAVA_16_OR_ABOVE");
        flagField.setAccessible(true);

        // Save original value and then set to false.
        boolean original = flagField.getBoolean(null);
        try {
            // Remove the final modifier via reflection (works on most JVMs for test purposes).
            java.lang.reflect.Field modifiersField = java.lang.reflect.Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(flagField, flagField.getModifiers() & ~java.lang.reflect.Modifier.FINAL);

            flagField.setBoolean(null, false);

            SimpleResolver resolver = new SimpleResolver();
            JsonObject dummy = new JsonObject(); // content does not matter – we expect an early failure.

            RuntimeException ex = assertThrows(RuntimeException.class, () ->
                    factory.newInstance(Person.class, dummy, resolver));

            assertEquals("Record de-serialization only works with java>=16.", ex.getMessage());
        } finally {
            // Restore original flag value to avoid side effects for other tests.
            flagField.setBoolean(null, original);
        }
    }
}
