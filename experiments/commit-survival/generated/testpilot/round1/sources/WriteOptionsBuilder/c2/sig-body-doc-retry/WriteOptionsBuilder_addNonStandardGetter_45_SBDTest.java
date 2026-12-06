package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_45_SBDTest {

    @Test
    public void testAddNonStandardGetter() {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> targetClass = Instant.class;
        String fieldName = "epochSecond";
        String methodName = "getEpochSecond";

        // Act
        builder.addNonStandardGetter(targetClass, fieldName, methodName);
        WriteOptions options = builder.build();

        // Retrieve the internal map via the public accessor (available in json‑io 4.11+)
        Map<Class<?>, Map<String, String>> nonStandardGetters = options.getNonStandardGetters();

        // Assert
        assertNotNull("nonStandardGetters map should not be null", nonStandardGetters);
        assertTrue("Map should contain the target class as a key", nonStandardGetters.containsKey(targetClass));

        Map<String, String> innerMap = nonStandardGetters.get(targetClass);
        assertNotNull("Inner map for the class should not be null", innerMap);
        assertEquals("Method name should be stored correctly for the field",
                methodName, innerMap.get(fieldName));
    }
}
