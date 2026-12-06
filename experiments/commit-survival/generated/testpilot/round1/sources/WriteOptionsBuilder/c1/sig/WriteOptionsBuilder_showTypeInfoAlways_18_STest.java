package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_18_STest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test and build the options
        WriteOptionsBuilder returned = builder.showTypeInfoAlways();
        WriteOptions options = builder.build();

        // Assert – the builder should be returned (fluent API)
        assertSame("showTypeInfoAlways should return the same builder instance", builder, returned);

        // Assert – the internal typeInfo field must be set to ALWAYS
        // The WriteOptions class stores the setting in a private field named "typeInfo"
        Field typeInfoField = options.getClass().getDeclaredField("typeInfo");
        typeInfoField.setAccessible(true);
        Object typeInfoValue = typeInfoField.get(options);

        // The enum is nested inside WriteOptions as WriteOptions.TypeInfo
        Class<?> typeInfoEnum = Class.forName("com.cedarsoftware.io.WriteOptions$TypeInfo");
        Object alwaysEnumConstant = Enum.valueOf((Class<Enum>) typeInfoEnum, "ALWAYS");

        assertEquals("typeInfo should be set to ALWAYS after calling showTypeInfoAlways()", alwaysEnumConstant, typeInfoValue);
    }
}
