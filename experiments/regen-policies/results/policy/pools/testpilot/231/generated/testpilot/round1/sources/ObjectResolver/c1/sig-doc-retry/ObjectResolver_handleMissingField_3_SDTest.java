package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link ObjectResolver#handleMissingField(JsonObject, Object, String)}.
 */
public class ObjectResolver_handleMissingField_3_SDTest {

    /** Simple POJO with no fields – any JSON field will be “missing”. */
    public static class EmptyBean { }

    /** Sub‑class that makes the protected method publicly accessible for testing. */
    private static class TestableObjectResolver extends ObjectResolver {
        /** Construct the resolver with the required dependencies. */
        TestableObjectResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        /** Expose the protected {@code handleMissingField} method for the test. */
        public void invokeHandleMissingField(JsonObject jsonObj, Object target, String missingField) {
            // Call the protected method in the superclass.
            super.handleMissingField(jsonObj, target, missingField);
        }
    }

    @Test
    public void testHandleMissingField() throws Exception {
        // Arrange ------------------------------------------------------------
        TestableObjectResolver resolver = new TestableObjectResolver();

        // JsonObject that contains a field not present in EmptyBean.
        JsonObject json = new JsonObject();
        json.put("missingInt", 123);               // primitive‑like value
        json.put("@type", "java.lang.Integer");    // optional – should be ignored for missing‑field handling

        EmptyBean bean = new EmptyBean();

        // Act ----------------------------------------------------------------
        resolver.invokeHandleMissingField(json, bean, "missingInt");

        // Assert -------------------------------------------------------------
        // The ObjectResolver keeps a private map called “missingFields”.
        Field missingMapField = ObjectResolver.class.getDeclaredField("missingFields");
        missingMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, List<String>> missingMap = (Map<Object, List<String>>) missingMapField.get(resolver);

        assertNotNull("missingFields map should have been created", missingMap);
        assertTrue("missingFields should contain the target bean", missingMap.containsKey(bean));

        List<String> fields = missingMap.get(bean);
        assertNotNull("Field list for the bean should not be null", fields);
        assertEquals("Exactly one missing field should be recorded", 1, fields.size());
        assertEquals("The recorded missing field name is incorrect", "missingInt", fields.get(0));
    }
}
