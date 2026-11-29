package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_getDefaultWriteOptions_1_STest {

    @Test
    public void testGetDefaultWriteOptions() throws Exception {
        // Obtain the default WriteOptions instance
        WriteOptions options = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull("Default WriteOptions should not be null", options);

        // -----------------------------------------------------------------
        // Verify that the accessor factory is the expected default (GetMethodAccessorFactory)
        // -----------------------------------------------------------------
        Field accessorFactoryField = WriteOptions.class.getDeclaredField("accessorFactory");
        accessorFactoryField.setAccessible(true);
        Object accessorFactory = accessorFactoryField.get(options);
        assertTrue("AccessorFactory should be an instance of GetMethodAccessorFactory",
                accessorFactory instanceof GetMethodAccessorFactory);

        // -----------------------------------------------------------------
        // Verify that the method filter is the expected default (DefaultMethodFilter)
        // -----------------------------------------------------------------
        Field methodFilterField = WriteOptions.class.getDeclaredField("methodFilter");
        methodFilterField.setAccessible(true);
        Object methodFilter = methodFilterField.get(options);
        assertTrue("MethodFilter should be an instance of DefaultMethodFilter",
                methodFilter instanceof DefaultMethodFilter);

        // -----------------------------------------------------------------
        // Verify that the field filter is the expected default (StaticFieldFilter)
        // -----------------------------------------------------------------
        Field fieldFilterField = WriteOptions.class.getDeclaredField("fieldFilter");
        fieldFilterField.setAccessible(true);
        Object fieldFilter = fieldFilterField.get(options);
        assertTrue("FieldFilter should be an instance of StaticFieldFilter",
                fieldFilter instanceof StaticFieldFilter);

        // -----------------------------------------------------------------
        // Verify a few boolean defaults that are part of WriteOptions.
        // The exact field names are taken from the library's source; if they
        // change, the test will fail, which is appropriate for a regression test.
        // -----------------------------------------------------------------
        // writeTransient defaults to false
        Field writeTransientField = WriteOptions.class.getDeclaredField("writeTransient");
        writeTransientField.setAccessible(true);
        boolean writeTransient = (boolean) writeTransientField.get(options);
        assertFalse("writeTransient should be false by default", writeTransient);

        // writeNulls defaults to true
        Field writeNullsField = WriteOptions.class.getDeclaredField("writeNulls");
        writeNullsField.setAccessible(true);
        boolean writeNulls = (boolean) writeNullsField.get(options);
        assertTrue("writeNulls should be true by default", writeNulls);
    }
}
