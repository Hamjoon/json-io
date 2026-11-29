package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code handleMissingField} method of {@link ObjectResolver}.
 * The test creates a concrete subclass that exposes the method, supplies a
 * {@link JsonObject} that contains a {@code @type} attribute (a typical candidate
 * for the missing‑field callback) and then verifies that the resolver records
 * the missing field information internally.
 */
public class ObjectResolver_handleMissingField_3_SDTest {

    @Test
    public void testHandleMissingField() throws Exception {
        /* -------------------------------------------------------------
         * 1. Create a concrete subclass that makes the protected method
         *    public for the purpose of the test.
         * ------------------------------------------------------------- */
        class TestableResolver extends ObjectResolver {
            // ObjectResolver requires three constructor arguments.
            // For the purpose of this unit test we can safely pass default
            // instances (or nulls if the implementation tolerates them).
            public TestableResolver() {
                super(new ReadOptions(), new ReferenceTracker(), new Converter());
            }

            public void invokeHandleMissingField(JsonObject jsonObj,
                                                 Object rhs,
                                                 String missingField) {
                // call the original protected implementation
                super.handleMissingField(jsonObj, rhs, missingField);
            }
        }

        TestableResolver resolver = new TestableResolver();

        /* -------------------------------------------------------------
         * 2. Build a JsonObject that mimics the structure the resolver
         *    expects when a missing field is encountered.  The presence of
         *    the "@type" entry makes the resolver treat the value as a
         *    candidate for reconstruction.
         * ------------------------------------------------------------- */
        JsonObject json = new JsonObject();
        json.put("@type", "java.lang.Integer");   // type hint
        json.put("value", 42);                    // the actual JSON value

        // The RHS is the already‑converted Java value that would be stored.
        Integer rhs = 42;
        String missingFieldName = "missingInt";

        /* -------------------------------------------------------------
         * 3. Invoke the method under test.
         * ------------------------------------------------------------- */
        resolver.invokeHandleMissingField(json, rhs, missingFieldName);

        /* -------------------------------------------------------------
         * 4. Verify that the resolver recorded the missing field.
         *    ObjectResolver keeps a List<MissingField> called
         *    "missingFields".  The list is package‑private/protected, so we
         *    reach in via reflection.
         * ------------------------------------------------------------- */
        Field missingFieldListFld = ObjectResolver.class.getDeclaredField("missingFields");
        missingFieldListFld.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> missingFields = (List<Object>) missingFieldListFld.get(resolver);

        assertNotNull("The internal missing‑fields list should have been created", missingFields);
        assertEquals("Exactly one missing field should have been recorded", 1, missingFields.size());

        // Each entry is an instance of com.cedarsoftware.io.MissingField.
        Object missingFieldEntry = missingFields.get(0);
        // The MissingField class provides a getFieldName() accessor.
        Method getFieldName = missingFieldEntry.getClass().getMethod("getFieldName");
        String recordedName = (String) getFieldName.invoke(missingFieldEntry);

        assertEquals("The recorded missing‑field name must match the supplied name",
                     missingFieldName, recordedName);
    }
}
