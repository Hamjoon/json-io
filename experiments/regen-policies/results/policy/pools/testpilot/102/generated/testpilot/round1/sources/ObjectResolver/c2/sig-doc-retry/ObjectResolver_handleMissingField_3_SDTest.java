package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for the protected {@code handleMissingField} method of {@link ObjectResolver}.
 */
public class ObjectResolver_handleMissingField_3_SDTest {

    /**
     * Verifies that a missing field is recorded in the resolver's internal
     * {@code missingFields} map when the JSON object contains a primitive value.
     *
     * The test creates a simple {@code JsonObject} with a primitive entry,
     * invokes the protected method via reflection and then inspects the
     * private {@code missingFields} field to ensure the missing field name
     * has been stored for the target object.
     */
    @Test
    public void testHandleMissingField() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // ObjectResolver does not have a no‑arg constructor; we can pass
        // nulls (or default instances) for the required parameters because
        // the method under test does not depend on them.
        ObjectResolver resolver = new ObjectResolver(null, null, null);

        // Build a JsonObject that mimics the JSON representation of the object
        // being deserialized. It contains a primitive value for the missing field.
        JsonObject json = new JsonObject();
        json.put("missingField", 123);   // primitive int value

        // Dummy target object – the object that would receive the deserialized values.
        DummyTarget target = new DummyTarget();

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        // The method we want to test is protected, so we invoke it via reflection.
        java.lang.reflect.Method method = ObjectResolver.class
                .getDeclaredMethod("handleMissingField", JsonObject.class, Object.class, String.class);
        method.setAccessible(true);
        method.invoke(resolver, json, target, "missingField");

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // The resolver keeps a map of objects to a list of missing field names.
        // The field is private; we obtain it via reflection.
        Field missingFieldsField = ObjectResolver.class.getDeclaredField("missingFields");
        missingFieldsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, List<String>> missingFields = (Map<Object, List<String>>) missingFieldsField.get(resolver);

        // The map must contain an entry for our target object.
        assertNotNull("missingFields map should not be null", missingFields);
        assertTrue("missingFields should contain the target object", missingFields.containsKey(target));

        // The list of missing field names for the target must contain exactly our field.
        List<String> fields = missingFields.get(target);
        assertNotNull("Field list for target should not be null", fields);
        assertEquals("There should be exactly one missing field recorded", 1, fields.size());
        assertEquals("The recorded missing field name is incorrect", "missingField", fields.get(0));
    }

    /** Simple POJO used as the deserialization target in the test. */
    private static class DummyTarget {
        // No fields – we are deliberately missing "missingField".
    }
}
