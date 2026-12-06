package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_47_STest {

    // Simple class used for the test
    public static class TestClass {
        private String value;

        public String getValueCustom() {
            return value;
        }
    }

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        WriteOptionsBuilder returned = builder.addNonStandardGetter(TestClass.class, "value", "getValueCustom");

        // Assert that the builder returns itself (fluent API)
        assertSame("addNonStandardGetter should return the same builder instance", builder, returned);

        // Build the WriteOptions instance – the non‑standard getters are stored there
        WriteOptions options = builder.build();

        // Use reflection to inspect the private nonStandardGetters field inside WriteOptions
        Field nsGetterField = WriteOptions.class.getDeclaredField("nonStandardGetters");
        nsGetterField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) nsGetterField.get(options);

        // Verify the map is not null and contains the expected entry
        assertNotNull("nonStandardGetters map should have been created", nonStandardGetters);
        Map<String, String> classMap = nonStandardGetters.get(TestClass.class);
        assertNotNull("There should be a map entry for TestClass", classMap);
        assertEquals("The method name should be stored correctly for the field",
                "getValueCustom", classMap.get("value"));
    }
}
