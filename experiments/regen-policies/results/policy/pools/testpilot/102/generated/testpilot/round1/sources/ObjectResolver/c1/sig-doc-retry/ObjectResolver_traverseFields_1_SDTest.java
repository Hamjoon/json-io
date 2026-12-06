package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ObjectResolver_traverseFields_1_SDTest {

    /** Simple bean used for the test */
    public static class TestBean {
        public int intValue;
        private String stringValue;
        protected boolean boolValue;

        public String getStringValue() {
            return stringValue;
        }

        public boolean isBoolValue() {
            return boolValue;
        }
    }

    @Test
    public void testTraverseFields() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a bean and a JsonObject that mimics the JSON
        // representation of that bean.
        // ------------------------------------------------------------
        TestBean bean = new TestBean();

        JsonObject json = new JsonObject();
        json.put("intValue", 123);
        json.put("stringValue", "test-string");
        json.put("boolValue", true);

        // ------------------------------------------------------------
        // Arrange – create an ObjectResolver and inject the target bean
        // via reflection (ObjectResolver holds the object being populated
        // in a private field named "target").
        // ------------------------------------------------------------
        ObjectResolver resolver = new ObjectResolver(
                new ReadOptions(),
                new ReferenceTracker(),
                new Converter()
        );

        Field targetField = ObjectResolver.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(resolver, bean);

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        resolver.traverseFields(json);

        // ------------------------------------------------------------
        // Assert – verify that all fields have been populated correctly.
        // ------------------------------------------------------------
        assertEquals("int field should be set from JSON", 123, bean.intValue);
        assertEquals("private String field should be set from JSON",
                "test-string", bean.getStringValue());
        assertTrue("protected boolean field should be set from JSON",
                bean.isBoolValue());
    }
}
