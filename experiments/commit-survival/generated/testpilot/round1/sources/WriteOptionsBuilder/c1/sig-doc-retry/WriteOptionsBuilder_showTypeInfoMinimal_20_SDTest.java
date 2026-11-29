package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_20_SDTest {

    @Test
    public void testShowTypeInfoMinimal() throws Exception {
        // Obtain a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Call the method under test and verify fluent return
        WriteOptionsBuilder returned = builder.showTypeInfoMinimal();
        assertSame("showTypeInfoMinimal() should return the same builder instance for chaining",
                builder, returned);

        // Build the WriteOptions instance
        Object writeOptions = builder.build();   // concrete type is WriteOptions, but we keep it generic

        // The WriteOptions class stores the chosen type‑info strategy in a field named "typeInfo".
        // Use reflection to read that field and verify it is set to the minimal strategy.
        Field typeInfoField = writeOptions.getClass().getDeclaredField("typeInfo");
        typeInfoField.setAccessible(true);
        Object typeInfoValue = typeInfoField.get(writeOptions);

        // The library defines an inner enum WriteOptions.TypeInfo with a constant MINIMAL.
        // If that enum is present we compare directly; otherwise we fall back to a string check.
        try {
            Class<?> typeInfoEnum = Class.forName("com.cedarsoftware.io.WriteOptions$TypeInfo");
            @SuppressWarnings("unchecked")
            Enum<?> minimal = Enum.valueOf((Class<Enum>) typeInfoEnum, "MINIMAL");
            assertEquals("The typeInfo field should be set to MINIMAL", minimal, typeInfoValue);
        } catch (ClassNotFoundException e) {
            // Defensive fallback – compare the string representation.
            assertTrue("typeInfo should contain the word MINIMAL",
                    String.valueOf(typeInfoValue).toUpperCase().contains("MINIMAL"));
        }
    }
}
