package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_21_STest {

    @Test
    public void testShowTypeInfoMinimal() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable minimal type‑info and build the options instance
        WriteOptions options = builder.showTypeInfoMinimal()
                                      .build();

        // Assert: the options object is not null
        assertNotNull("WriteOptions instance should not be null", options);

        // Use reflection to verify that the internal type‑info setting is MINIMAL
        Field typeInfoField = findField(options.getClass(), "typeInfo");
        assertNotNull("WriteOptions should contain a 'typeInfo' field", typeInfoField);
        typeInfoField.setAccessible(true);
        Object typeInfoValue = typeInfoField.get(options);
        assertNotNull("typeInfo field value should not be null", typeInfoValue);
        assertEquals("typeInfo should be set to MINIMAL",
                     "MINIMAL", typeInfoValue.toString());
    }

    /**
     * Walks the class hierarchy to locate a declared field.
     */
    private static Field findField(Class<?> clazz, String name) {
        while (clazz != null) {
            try {
                return clazz.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                clazz = clazz.getSuperclass();
            }
        }
        return null;
    }
}
