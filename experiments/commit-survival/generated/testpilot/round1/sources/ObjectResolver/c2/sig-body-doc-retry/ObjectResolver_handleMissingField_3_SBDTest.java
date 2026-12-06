package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ObjectResolver_handleMissingField_3_SBDTest {

    /**
     * Subclass of {@link ObjectResolver} that records calls to {@code storeMissingField}
     * so that we can assert the correct behaviour of {@code handleMissingField}.
     */
    private static class TestableObjectResolver extends ObjectResolver {
        private final Map<String, Object> stored = new HashMap<>();

        TestableObjectResolver(ReadOptions readOptions,
                               ReferenceTracker referenceTracker,
                               Converter converter) {
            super(readOptions, referenceTracker, converter);
        }

        @Override
        protected void storeMissingField(Object target, String field, Object value) {
            // Record the field/value pair for verification.
            stored.put(field, value);
        }

        Map<String, Object> getStored() {
            return stored;
        }

        // Minimal stubs for abstract methods / collaborators that ObjectResolver expects.
        @Override
        protected Object readWithFactoryIfExists(Object rhs, Injector injector) {
            return null; // No factory handling needed for our tests.
        }

        @Override
        protected Object createInstance(JsonObject jObj) {
            return null; // Not used in the exercised paths.
        }

        @Override
        public Map<Long, JsonObject> getReferences() {
            return new HashMap<>(); // Empty map – not needed for the tested scenarios.
        }

        @Override
        public ReadOptions getReadOptions() {
            // The real ReadOptions class is abstract; we return the mock supplied via the constructor.
            return super.getReadOptions();
        }
    }

    @Test
    public void testHandleMissingField() throws Exception {
        // Arrange – create the collaborators required by ObjectResolver's constructor.
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        TestableObjectResolver resolver = new TestableObjectResolver(readOptions, referenceTracker, converter);

        // Mock a JsonObject that represents the target container.
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Object dummyTarget = new Object();
        Mockito.when(jsonObj.getTarget()).thenReturn(dummyTarget);

        // Use reflection to access the protected method.
        Method handleMissingField = ObjectResolver.class
                .getDeclaredMethod("handleMissingField", JsonObject.class, Object.class, String.class);
        handleMissingField.setAccessible(true);

        // ---- Scenario 1: rhs is null (should store null) ----
        handleMissingField.invoke(resolver, jsonObj, null, "nullField");
        assertTrue("Missing field map should contain entry for nullField",
                resolver.getStored().containsKey("nullField"));
        assertNull("Value for nullField should be null", resolver.getStored().get("nullField"));

        // ---- Scenario 2: rhs is a primitive wrapper (Integer) ----
        Integer intValue = 42;
        handleMissingField.invoke(resolver, jsonObj, intValue, "intField");
        assertTrue("Missing field map should contain entry for intField",
                resolver.getStored().containsKey("intField"));
        assertEquals("Value for intField should be the Integer supplied",
                intValue, resolver.getStored().get("intField"));

        // ---- Scenario 3: rhs is a JsonObject without a @type (should store null) ----
        JsonObject rhsJson = Mockito.mock(JsonObject.class);
        // Simulate a JsonObject that is not an array, has no reference id and no Java type.
        Mockito.when(rhsJson.getReferenceId()).thenReturn(null);
        Mockito.when(rhsJson.getJavaType()).thenReturn(null);
        Mockito.when(rhsJson.isArray()).thenReturn(false);
        Mockito.when(rhsJson.isFinished()).thenReturn(false);

        handleMissingField.invoke(resolver, jsonObj, rhsJson, "jsonObjectField");
        assertTrue("Missing field map should contain entry for jsonObjectField",
                resolver.getStored().containsKey("jsonObjectField"));
        assertNull("Value for jsonObjectField should be null because no @type is present",
                resolver.getStored().get("jsonObjectField"));
    }
}
