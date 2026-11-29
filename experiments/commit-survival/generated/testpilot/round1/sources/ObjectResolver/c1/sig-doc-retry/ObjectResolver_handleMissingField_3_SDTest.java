package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ObjectResolver#handleMissingField(JsonObject, Object, String)}.
 */
public class ObjectResolver_handleMissingField_3_SDTest {

    /**
     * Verifies that a call to {@code handleMissingField} records the missing field
     * in the resolver's internal {@code missingFields} collection.
     */
    @Test
    public void testHandleMissingField() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a concrete ObjectResolver (it is not abstract) and
        // expose the protected method via an anonymous subclass.
        // --------------------------------------------------------------------
        // The real ObjectResolver constructor requires three arguments:
        //   ReadOptions, ReferenceTracker and Converter.
        // We can safely supply Mockito mocks for these because the test does
        // not depend on any behaviour of those collaborators.
        ReadOptions readOptions      = Mockito.mock(ReadOptions.class);
        ReferenceTracker refTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter          = Mockito.mock(Converter.class);

        ObjectResolver resolver = new ObjectResolver(readOptions, refTracker, converter) {
            // expose the protected method for the test
            @Override
            public void handleMissingField(final JsonObject jsonObj,
                                           final Object rhs,
                                           final String missingField) {
                super.handleMissingField(jsonObj, rhs, missingField);
            }
        };

        // Create a simple JsonObject that mimics the structure passed by the
        // deserializer. The actual contents are irrelevant for the missing‑field
        // bookkeeping logic – we only need a non‑null instance.
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("someKey", "someValue");

        // The target Java object that is being populated.
        Object target = new Object();

        // The name of the field that does not exist on the target class.
        String missingFieldName = "nonExistentField";

        // --------------------------------------------------------------------
        // Act – invoke the protected method.
        // --------------------------------------------------------------------
        resolver.handleMissingField(jsonObj, target, missingFieldName);

        // --------------------------------------------------------------------
        // Assert – the resolver must have stored a MissingField entry.
        // --------------------------------------------------------------------
        // The ObjectResolver keeps a private List<MissingField> called
        // "missingFields". We reach into it via reflection.
        Field missingFieldsField = ObjectResolver.class.getDeclaredField("missingFields");
        missingFieldsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> missingFields = (List<Object>) missingFieldsField.get(resolver);

        // There should be exactly one entry.
        assertThat("missingFields list should contain one entry", missingFields, Matchers.hasSize(1));

        // The entry is an instance of the private inner class MissingField.
        Object missingFieldEntry = missingFields.get(0);
        Class<?> missingFieldClass = missingFieldEntry.getClass();

        // Verify the three fields of MissingField: target, fieldName, jsonObject.
        Field targetField = missingFieldClass.getDeclaredField("target");
        targetField.setAccessible(true);
        Field fieldNameField = missingFieldClass.getDeclaredField("fieldName");
        fieldNameField.setAccessible(true);
        Field jsonObjectField = missingFieldClass.getDeclaredField("jsonObject");
        jsonObjectField.setAccessible(true);

        Object storedTarget = targetField.get(missingFieldEntry);
        String storedFieldName = (String) fieldNameField.get(missingFieldEntry);
        JsonObject storedJsonObject = (JsonObject) jsonObjectField.get(missingFieldEntry);

        assertSame("Stored target should be the same object passed to handleMissingField",
                   target, storedTarget);
        assertEquals("Stored field name should match the missing field name",
                     missingFieldName, storedFieldName);
        assertSame("Stored JsonObject should be the same instance passed to handleMissingField",
                   jsonObj, storedJsonObject);
    }
}
