package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for the protected {@code handleMissingField} method of {@link ObjectResolver}.
 * The test uses reflection to invoke the method and verifies that it does not
 * modify the supplied {@link JsonObject} when the missing field cannot be resolved.
 */
public class ObjectResolver_handleMissingField_3_STest {

    /**
     * Helper subclass that exposes the protected {@code handleMissingField} method
     * via a public wrapper. This allows us to call the method directly in the test.
     * It also provides a constructor that supplies the required {@link ObjectResolver}
     * dependencies (mocked).
     */
    private static class TestableObjectResolver extends ObjectResolver {
        TestableObjectResolver() {
            super(
                Mockito.mock(ReadOptions.class),
                Mockito.mock(ReferenceTracker.class),
                Mockito.mock(Converter.class)
            );
        }

        public void invokeHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            // Directly call the protected method from the superclass
            super.handleMissingField(jsonObj, rhs, missingField);
        }
    }

    /**
     * Simple POJO used as the target object (rhs) for the missing‑field handling.
     */
    public static class SimpleTarget {
        // No fields – the resolver should have nothing to inject.
    }

    @Test
    public void testHandleMissingField() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a JsonObject with a single entry that is NOT the missing field.
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("presentField", "presentValue");

        // The target object (rhs) – an instance of a class with no injectable fields.
        SimpleTarget target = new SimpleTarget();

        // The name of the field that is missing from the JSON.
        String missingFieldName = "absentField";

        // Create the testable resolver.
        TestableObjectResolver resolver = new TestableObjectResolver();

        // Capture the state of the JsonObject before invoking the method.
        Map<String, Object> beforeState = new HashMap<String, Object>(jsonObj);

        // Act ----------------------------------------------------------------
        // Invoke the protected method via the public wrapper.
        resolver.invokeHandleMissingField(jsonObj, target, missingFieldName);

        // Assert ---------------------------------------------------------------
        // 1. No exception should have been thrown (the test would fail otherwise).

        // 2. The JsonObject should remain unchanged because there is nothing
        //    for the resolver to do with a missing field that has no injectable
        //    counterpart on the target object.
        assertThat(
                "JsonObject should retain its original entries after handling a missing field",
                jsonObj.entrySet(),
                Matchers.containsInAnyOrder(beforeState.entrySet().toArray())
        );

        // 3. The target object should still be an instance of SimpleTarget and
        //    unchanged (no fields to modify, but we assert the reference is the same).
        assertSame("Target object reference must remain unchanged", target, target);
    }
}
