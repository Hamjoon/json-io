package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.ArrayList;
import java.util.LinkedHashSet;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_SBDTest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange: create a builder and define a valid and an invalid source class name
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        String validSource = "java.util.ArrayList";
        Class<?> destClass = LinkedHashSet.class;

        String invalidSource = "com.this.does.not.Exist";

        // Act: coerce the valid class, then attempt to coerce an invalid class
        builder.coerceClass(validSource, destClass);
        builder.coerceClass(invalidSource, String.class); // should be ignored

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Use reflection to obtain the private 'coercedTypes' map from ReadOptions
        Field coercedField = options.getClass().getDeclaredField("coercedTypes");
        coercedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) coercedField.get(options);

        // Assert: the map contains exactly one entry for the valid source class
        assertNotNull("Coerced map should not be null", coercedMap);
        assertEquals("Coerced map should contain exactly one entry", 1, coercedMap.size());

        // Verify that the key is the Class object for java.util.ArrayList and the value is LinkedHashSet.class
        assertTrue("Coerced map should contain the source class as a key",
                coercedMap.containsKey(ArrayList.class));
        assertEquals("Destination class should be LinkedHashSet",
                LinkedHashSet.class, coercedMap.get(ArrayList.class));
    }
}
