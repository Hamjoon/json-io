package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_42_SBTest {

    // simple POJO used for the test
    private static class Sample {
        public String myField;
        public int otherField;
    }

    @Test
    public void testAddExcludedField() throws Exception {
        // arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // act – add an excluded field and capture the returned builder
        WriteOptionsBuilder returned = builder.addExcludedField(Sample.class, "myField");

        // assert – the method returns the same builder (fluent API)
        assertSame("addExcludedField should return the same builder instance", builder, returned);

        // use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // the WriteOptions class holds a map called 'excludedFieldNames'
        Field excludedMapField = options.getClass().getDeclaredField("excludedFieldNames");
        excludedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) excludedMapField.get(options);

        // the map must contain an entry for Sample.class
        assertTrue("excludedFieldNames should contain the Sample class as a key",
                excludedMap.containsKey(Sample.class));

        // the associated set must contain the field name we added
        Set<String> fields = excludedMap.get(Sample.class);
        assertNotNull("The set of excluded fields for Sample must not be null", fields);
        assertTrue("The set of excluded fields must contain 'myField'",
                fields.contains("myField"));
    }
}
