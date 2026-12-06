package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SDTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – create a builder and configure a handful of options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        EnumFieldFilter enumFilter = new EnumFieldFilter();
        StaticFieldFilter staticFilter = new StaticFieldFilter();
        DefaultMethodFilter methodFilter = new DefaultMethodFilter();
        AccessorFactory accessorFactory = new GetMethodAccessorFactory();

        // NOTE: The WriteOptionsBuilder API uses fluent methods without the "with" prefix.
        builder.classLoader(cl)
               .enumFieldFilter(enumFilter)
               .staticFieldFilter(staticFilter)
               .methodFilter(methodFilter)
               .accessorFactory(accessorFactory)
               .includeClassVersion(true);

        // Act – build the first immutable options instance
        WriteOptions opts1 = builder.build();

        // Assert – the built instance reflects the configuration supplied to the builder
        assertNotNull("WriteOptions must not be null", opts1);
        assertSame("ClassLoader should be the one supplied", cl, getField(opts1, "classLoader"));
        assertSame("EnumFieldFilter should be the one supplied", enumFilter, getField(opts1, "enumFieldFilter"));
        assertSame("StaticFieldFilter should be the one supplied", staticFilter, getField(opts1, "staticFieldFilter"));
        assertSame("MethodFilter should be the one supplied", methodFilter, getField(opts1, "methodFilter"));
        assertSame("AccessorFactory should be the one supplied", accessorFactory, getField(opts1, "accessorFactory"));
        assertTrue("includeClassVersion should be true", (Boolean) getField(opts1, "includeClassVersion"));

        // Act – change the builder after the first build and build a second instance
        builder.includeClassVersion(false);
        WriteOptions opts2 = builder.build();

        // Assert – the first options instance remains unchanged (immutability) and the second reflects the new setting
        assertTrue("First options instance must retain original includeClassVersion value",
                (Boolean) getField(opts1, "includeClassVersion"));
        assertFalse("Second options instance must reflect the updated includeClassVersion value",
                (Boolean) getField(opts2, "includeClassVersion"));
    }

    /**
     * Helper that uses reflection to read a private field from WriteOptions.
     */
    private static Object getField(WriteOptions options, String fieldName) throws Exception {
        Field f = WriteOptions.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(options);
    }
}
