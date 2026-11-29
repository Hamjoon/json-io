package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Test for {@link WriteOptionsBuilder#showTypeInfoAlways()}.
 */
public class WriteOptionsBuilder_showTypeInfoAlways_19_SDTest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable always‑show type information
        builder.showTypeInfoAlways();

        // Build the WriteOptions instance
        Object writeOptions = builder.build();   // returns com.cedarsoftware.io.WriteOptions

        // Use reflection to read the private 'typeInfo' field
        Field typeInfoField = writeOptions.getClass().getDeclaredField("typeInfo");
        typeInfoField.setAccessible(true);
        Object typeInfoValue = typeInfoField.get(writeOptions);

        // Assert: the enum value should be ALWAYS
        assertNotNull("typeInfo should not be null", typeInfoValue);
        assertThat("typeInfo should be ALWAYS", typeInfoValue.toString(), Matchers.is("ALWAYS"));
    }
}
