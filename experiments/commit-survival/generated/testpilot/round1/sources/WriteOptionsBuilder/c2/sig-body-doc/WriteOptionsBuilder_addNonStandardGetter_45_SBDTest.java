package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_45_SBDTest {

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange: create a builder and define test data
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> targetClass = Instant.class;
        String fieldName = "epochSecond";
        String methodName = "getEpochSecond";

        // Act: add a non‑standard getter and build the options object
        builder.addNonStandardGetter(targetClass, fieldName, methodName);
        WriteOptions options = builder.build();

        // Assert: the internal nonStandardGetters map contains the expected entry
        // The field is private, so we reach in via reflection.
        Field nsField = WriteOptions.class.getDeclaredField("nonStandardGetters");
        nsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) nsField.get(options);

        assertNotNull("nonStandardGetters map should not be null", nonStandardGetters);
        assertTrue("Map should contain the target class as a key", nonStandardGetters.containsKey(targetClass));

        Map<String, String> innerMap = nonStandardGetters.get(targetClass);
        assertNotNull("Inner map for the class should not be null", innerMap);
        assertEquals("Method name should be stored correctly for the field",
                methodName, innerMap.get(fieldName));
    }
}
