package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_handleMissingField_3_SBDTest {

    /**
     * Test the branch where the rhs is a JsonObject that has a @type attribute.
     * The resolver should create a new Java instance via {@code createInstance},
     * push the object onto the stack (if needed), and store the missing field
     * with the newly created instance.
     */
    @Test
    public void testHandleMissingField() {
        // ----- Arrange -------------------------------------------------------
        // Target object that will receive the missing field.
        Object target = new Object();

        // Mock the JsonObject that represents the container (the object being read).
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);

        // Mock the JsonObject that is the rhs (the value for the missing field).
        JsonObject rhs = mock(JsonObject.class);
        // No reference id – we are testing the @type path.
        when(rhs.getReferenceId()).thenReturn(null);
        // Simulate a @type attribute – JsonObject#getType returns a java.lang.reflect.Type.
        when(rhs.getType()).thenReturn(String.class);
        // Raw type used by the resolver to decide non‑referenceable classes.
        when(rhs.getRawType()).thenReturn(String.class);
        // The object is not yet finished, forcing a push().
        when(rhs.isFinished()).thenReturn(false);

        // Mock collaborators required by ObjectResolver's constructor.
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.isNonReferenceableClass(any())).thenReturn(false);
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // Create a resolver that records calls to the side‑effect methods.
        TestResolver resolver = new TestResolver(readOptions, referenceTracker, converter);

        // ----- Act -----------------------------------------------------------
        resolver.handleMissingField(container, rhs, "missingField");

        // ----- Assert --------------------------------------------------------
        // Verify that createInstance was called with the rhs JsonObject.
        assertSame("createInstance should receive the rhs JsonObject",
                rhs, resolver.createdInstanceFrom);

        // Verify that storeMissingField captured the correct arguments.
        assertSame("Target object should be stored", target, resolver.storedTarget);
        assertEquals("Field name should be stored", "missingField", resolver.storedField);
        assertEquals("Stored value should be the instance returned by createInstance",
                "created-instance", resolver.storedValue);

        // Verify that push was called because the object is not finished and
        // is not a non‑referenceable class.
        assertTrue("push should have been called for the rhs JsonObject", resolver.pushed);
    }

    /**
     * Subclass of ObjectResolver that overrides the side‑effect methods so we can
     * observe their interactions without invoking the full Json‑IO machinery.
     */
    private static class TestResolver extends ObjectResolver {
        // Captured arguments for verification.
        JsonObject createdInstanceFrom = null;
        Object storedTarget = null;
        String storedField = null;
        Object storedValue = null;
        boolean pushed = false;

        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter conv) {
            super(ro, rt, conv);
        }

        @Override
        protected Object readWithFactoryIfExists(Object rhs, Injector injector) {
            // No factory handling for this test.
            return null;
        }

        @Override
        public Object createInstance(JsonObject jsonObj) {
            // Record the JsonObject we were asked to instantiate.
            createdInstanceFrom = jsonObj;
            // Return a dummy instance that we can later assert on.
            return "created-instance";
        }

        @Override
        public void storeMissingField(Object target, String missingField, Object value) {
            storedTarget = target;
            storedField = missingField;
            storedValue = value;
        }

        @Override
        public void push(JsonObject jsonObj) {
            // Record that push was invoked.
            pushed = true;
        }
    }
}
