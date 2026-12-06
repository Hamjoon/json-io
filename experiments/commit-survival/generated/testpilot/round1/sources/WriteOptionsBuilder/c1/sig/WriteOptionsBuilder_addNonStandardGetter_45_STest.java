package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_45_STest {

    // Simple POJO used for the test
    public static class TestClass {
        private final String myField;

        public TestClass(String myField) {
            this.myField = myField;
        }

        // Non‑standard getter (different name than the field)
        public String getMyField() {
            return myField;
        }
    }

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange – create a builder and register a non‑standard getter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addNonStandardGetter(TestClass.class, "myField", "getMyField");

        // Act – build the WriteOptions and retrieve the internal map
        WriteOptions options = builder.build();
        Map<Class<?>, Map<String, Accessor>> nonStandardGetters = options.getNonStandardGetters();

        // Assert – the map contains the expected entry
        assertNotNull("nonStandardGetters map should not be null", nonStandardGetters);
        assertTrue("Map should contain TestClass entry", nonStandardGetters.containsKey(TestClass.class));

        Map<String, Accessor> fieldMap = nonStandardGetters.get(TestClass.class);
        assertNotNull("Field map for TestClass should not be null", fieldMap);
        assertEquals("Exactly one non‑standard getter should be registered", 1, fieldMap.size());
        assertTrue("Field map should contain key 'myField'", fieldMap.containsKey("myField"));

        Accessor accessor = fieldMap.get("myField");
        assertNotNull("Accessor for 'myField' should not be null", accessor);

        // Verify that the accessor actually invokes the specified method
        TestClass instance = new TestClass("expectedValue");
        Object value = accessor.get(instance);
        assertEquals("Accessor should return the value from getMyField()", "expectedValue", value);
    }
}
