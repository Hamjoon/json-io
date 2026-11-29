package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link WriteOptionsBuilder#build()} method.
 */
public class WriteOptionsBuilder_build_55_SDTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – create a builder and configure it with custom components
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        AccessorFactory customAccessorFactory = new GetMethodAccessorFactory();
        FieldFilter customFieldFilter = new StaticFieldFilter();
        MethodFilter customMethodFilter = new DefaultMethodFilter();

        // The concrete builder API in json‑io uses “setXxx” style mutators.
        // If the library version you are testing uses a different naming convention,
        // adjust the calls accordingly (e.g., accessorFactory(...), fieldFilter(...), etc.).
        builder.setAccessorFactory(customAccessorFactory);
        builder.setFieldFilter(customFieldFilter);
        builder.setMethodFilter(customMethodFilter);

        // Act – build the immutable WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – the result is non‑null and contains the exact instances we supplied
        assertNotNull("WriteOptions should not be null", options);
        assertSame("AccessorFactory should be the one supplied to the builder",
                customAccessorFactory, getPrivateField(options, "accessorFactory"));
        assertSame("FieldFilter should be the one supplied to the builder",
                customFieldFilter, getPrivateField(options, "fieldFilter"));
        assertSame("MethodFilter should be the one supplied to the builder",
                customMethodFilter, getPrivateField(options, "methodFilter"));
    }

    /**
     * Utility that uses reflection to read a private field from an object.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field to read
     * @return the value of the field
     * @throws Exception if the field cannot be accessed
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
