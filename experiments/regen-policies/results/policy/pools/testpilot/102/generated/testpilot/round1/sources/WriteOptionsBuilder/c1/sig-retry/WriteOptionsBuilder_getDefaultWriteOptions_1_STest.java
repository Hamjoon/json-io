package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_getDefaultWriteOptions_1_STest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions instance
        WriteOptions options = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull("Default WriteOptions should not be null", options);

        // -----------------------------------------------------------------
        // Verify that the accessor factory is the expected default
        // (GetMethodAccessorFactory)
        // -----------------------------------------------------------------
        AccessorFactory accessorFactory = options.getAccessorFactory();
        assertTrue("AccessorFactory should be an instance of GetMethodAccessorFactory",
                accessorFactory instanceof GetMethodAccessorFactory);

        // -----------------------------------------------------------------
        // Verify that the method filter is the expected default
        // (DefaultMethodFilter)
        // -----------------------------------------------------------------
        Object methodFilter = options.getMethodFilter();
        assertTrue("MethodFilter should be an instance of DefaultMethodFilter",
                methodFilter instanceof DefaultMethodFilter);

        // -----------------------------------------------------------------
        // Verify that the field filter is the expected default
        // (StaticFieldFilter)
        // -----------------------------------------------------------------
        Object fieldFilter = options.getFieldFilter();
        assertTrue("FieldFilter should be an instance of StaticFieldFilter",
                fieldFilter instanceof StaticFieldFilter);

        // -----------------------------------------------------------------
        // Verify a few boolean defaults that are part of WriteOptions.
        // -----------------------------------------------------------------
        // writeTransient defaults to false
        assertFalse("writeTransient should be false by default", options.isWriteTransient());

        // writeNulls defaults to true
        assertTrue("writeNulls should be true by default", options.isWriteNulls());
    }
}
