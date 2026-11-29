package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_42_SBDTest {

    // simple POJO used for the test
    static class Sample {
        public String secret;
        public String visible;
    }

    @Test
    public void testAddExcludedField() throws Exception {
        // arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // act
        builder.addExcludedField(Sample.class, "secret")
               .addExcludedField(Sample.class, "visible");

        // use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // the 'options' object holds a private map named 'excludedFieldNames'
        Field mapField = options.getClass().getDeclaredField("excludedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // assert that the map contains the Sample class key
        assertTrue("Map should contain Sample.class as a key", excludedMap.containsKey(Sample.class));

        // assert that both field names were recorded
        Set<String> fields = excludedMap.get(Sample.class);
        assertNotNull("Field set for Sample.class should not be null", fields);
        assertTrue("Field set should contain 'secret'", fields.contains("secret"));
        assertTrue("Field set should contain 'visible'", fields.contains("visible"));
        assertEquals("Exactly two fields should be excluded for Sample", 2, fields.size());
    }
}
