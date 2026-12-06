package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

/**
 * Test for {@link WriteOptionsBuilder#addIncludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addIncludedField_39_SDTest {

    // simple POJO used for the test
    public static class TestClass {
        public int myField;
        public int otherField;
    }

    @Test
    public void testAddIncludedField() throws Exception {
        // create a builder (the library provides a static builder() method)
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // add a single field to be included for TestClass
        builder.addIncludedField(TestClass.class, "myField");

        // build the WriteOptions instance
        Object writeOptions = builder.build();   // the concrete type is WriteOptions, but we keep it generic

        // use reflection to obtain the internal map that stores the included fields
        Field incFieldMap = writeOptions.getClass().getDeclaredField("includedFields");
        incFieldMap.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) incFieldMap.get(writeOptions);

        // the map must contain an entry for TestClass
        assertTrue("includedFields should contain TestClass entry", includedMap.containsKey(TestClass.class));

        // the set for TestClass must contain exactly the field we added
        Set<String> fields = includedMap.get(TestClass.class);
        assertEquals("Only one field should be recorded for TestClass", 1, fields.size());
        assertTrue("myField should be recorded as an included field", fields.contains("myField"));
        assertFalse("otherField must not be recorded as an included field", fields.contains("otherField"));
    }
}
