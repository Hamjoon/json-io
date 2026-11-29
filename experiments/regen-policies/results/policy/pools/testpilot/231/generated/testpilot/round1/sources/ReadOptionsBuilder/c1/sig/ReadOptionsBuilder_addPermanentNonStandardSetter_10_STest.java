package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_STest {

    // Simple class used for testing the non‑standard setter registration
    public static class Sample {
        private String myField;
        public void setMyField(String value) { this.myField = value; }
    }

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // Arrange – clear any previous registration for a clean test
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("permanentNonStandardSetters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> permanentMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);
        permanentMap.remove(Sample.class);

        // Act – register a non‑standard setter alias
        String fieldName = "myField";
        String alias = "myAlias";
        ReadOptionsBuilder.addPermanentNonStandardSetter(Sample.class, fieldName, alias);

        // Assert – the internal map now contains the expected entry
        assertTrue("The permanent map should contain the Sample class", permanentMap.containsKey(Sample.class));
        Map<String, String> inner = permanentMap.get(Sample.class);
        assertNotNull("Inner map for Sample should not be null", inner);
        assertEquals("Alias should be stored for the field", alias, inner.get(fieldName));
    }
}
