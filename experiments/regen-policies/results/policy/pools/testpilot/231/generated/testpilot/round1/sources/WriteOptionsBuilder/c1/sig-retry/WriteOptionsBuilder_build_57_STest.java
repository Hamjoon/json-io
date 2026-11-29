package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.util.ClassValueMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_STest {

    @Test
    public void testBuild() throws Exception {
        // Build the default WriteOptions instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options1 = builder.build();

        // The result must not be null
        assertNotNull("WriteOptions should not be null", options1);

        // A second call must produce a distinct instance (builder is reusable)
        WriteOptions options2 = builder.build();
        assertNotSame("Two builds should produce different WriteOptions objects", options1, options2);

        // Verify that the accessorFactory field is initialised and of the correct type
        Field accessorFactoryField = WriteOptions.class.getDeclaredField("accessorFactory");
        accessorFactoryField.setAccessible(true);
        Object accessorFactory = accessorFactoryField.get(options1);
        assertNotNull("accessorFactory should be initialised", accessorFactory);
        assertTrue("accessorFactory should be an instance of AccessorFactory",
                accessorFactory instanceof AccessorFactory);

        // Verify that the fieldFilters collection is initialised (may be empty but not null)
        Field fieldFiltersField = WriteOptions.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        Object fieldFiltersObj = fieldFiltersField.get(options1);
        assertNotNull("fieldFilters collection should be initialised", fieldFiltersObj);
        // The actual type is ClassValueMap, which implements Map
        assertTrue("fieldFilters should be a Map (ClassValueMap)",
                fieldFiltersObj instanceof Map);
        assertTrue("fieldFilters should be an instance of ClassValueMap",
                fieldFiltersObj instanceof ClassValueMap);

        // Verify that the methodFilters collection is initialised (may be empty but not null)
        Field methodFiltersField = WriteOptions.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        Object methodFiltersObj = methodFiltersField.get(options1);
        assertNotNull("methodFilters collection should be initialised", methodFiltersObj);
        // The actual type is also ClassValueMap, which implements Map
        assertTrue("methodFilters should be a Map (ClassValueMap)",
                methodFiltersObj instanceof Map);
        assertTrue("methodFilters should be an instance of ClassValueMap",
                methodFiltersObj instanceof ClassValueMap);
    }
}
