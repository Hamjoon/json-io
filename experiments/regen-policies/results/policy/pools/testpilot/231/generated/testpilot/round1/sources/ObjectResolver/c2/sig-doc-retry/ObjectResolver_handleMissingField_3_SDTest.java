package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.lang.reflect.Field;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code ObjectResolver#handleMissingField(JsonObject, Object, String)} method.
 * The test creates a {@code JsonObject} that contains a {@code @type} entry and a field that does
 * not exist on the target Java class. After invoking the method via a public wrapper, the test
 * verifies that the resolver recorded the missing field in its internal {@code missingFields}
 * collection.
 */
public class ObjectResolver_handleMissingField_3_SDTest {

    @Test
    public void testHandleMissingField() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – build a JsonObject that mimics the JSON representation
        // --------------------------------------------------------------------
        JsonObject json = new JsonObject();
        // The @type attribute tells ObjectResolver what Java class the JSON maps to.
        json.put("@type", Dummy.class.getName());
        // A field that *does* exist on Dummy – this should be ignored by the missing‑field logic.
        json.put("existing", 42);
        // The field that is missing on Dummy – this is what we want to capture.
        json.put("missingField", "someValue");

        // The RHS value that would be assigned to the missing field.
        Object rhs = "someValue";

        // --------------------------------------------------------------------
        // Act – create a resolver and invoke the protected method via a public wrapper
        // --------------------------------------------------------------------
        ObjectResolver resolver = new ObjectResolver(new ReadOptions(),
                                                     new ReferenceTracker(),
                                                     new Converter()) {
            // Expose the protected method for testing.
            public void invokeHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
                handleMissingField(jsonObj, rhs, missingField);
            }
        };

        // Call the wrapper method.
        resolver.getClass()
                .getMethod("invokeHandleMissingField", JsonObject.class, Object.class, String.class)
                .invoke(resolver, json, rhs, "missingField");

        // --------------------------------------------------------------------
        // Assert – the resolver should have recorded exactly one missing field
        // --------------------------------------------------------------------
        // The resolver keeps a private List called 'missingFields'.
        Field missingFieldList = ObjectResolver.class.getDeclaredField("missingFields");
        missingFieldList.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> missing = (List<Object>) missingFieldList.get(resolver);

        assertEquals("Exactly one missing field should be recorded", 1, missing.size());

        // The stored entry should contain the name of the missing field.
        Object entry = missing.get(0);
        assertNotNull("Missing field entry must not be null", entry);
        assertThat("Entry should reference the missing field name",
                entry.toString(), Matchers.containsString("missingField"));
    }

    /** Simple POJO used for the @type metadata in the test JSON. */
    public static class Dummy {
        public int existing;
    }
}
