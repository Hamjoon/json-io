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
     * Subclass of ObjectResolver that records calls to {@code storeMissingField}
     * so that we can assert the correct behaviour of {@code handleMissingField}.
     */
    private static class TestableObjectResolver extends ObjectResolver {
        private final Map<String, Object> stored = new HashMap<>();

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
        protected Map<Long, JsonObject> getReferences() {
            return new HashMap<>(); // Empty map – not needed for the tested scenarios.
        }

        @Override
        protected com.cedarsoftware.io.ReadOptions getReadOptions() {
            return new com.cedarsoftware.io.ReadOptions(); // Default options.
        }
    }

    @Test
    public void testHandleMissingField() throws Exception {
        // Arrange
        TestableObjectResolver resolver = new TestableObjectResolver();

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
        Mockito.when(rhsJson.isFinished).thenReturn(false);
        // Ensure the instanceof check works (rhsJson is a JsonObject).
        handleMissingField.invoke(resolver, jsonObj, rhsJson, "jsonObjectField");
        assertTrue("Missing field map should contain entry for jsonObjectField",
                resolver.getStored().containsKey("jsonObjectField"));
        assertNull("Value for jsonObjectField should be null because no @type is present",
                resolver.getStored().get("jsonObjectField"));
    }
}
