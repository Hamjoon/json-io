package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SDUTest {

    @Test
    public void testBuild() {
        // Arrange – configure the builder with a mixture of options and filters
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .addFieldFilter(new StaticFieldFilter())
                .addMethodFilter(new DefaultMethodFilter());

        // Act – build the immutable WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – verify that the options reflect the builder configuration
        assertTrue("prettyPrint should be true", options.isPrettyPrint());
        assertTrue("writeLongsAsStrings should be true", options.isWriteLongsAsStrings());

        // The field filters list must contain the StaticFieldFilter we added
        List<?> fieldFilters = options.getFieldFilters();
        assertNotNull("fieldFilters list must not be null", fieldFilters);
        assertEquals("Exactly one field filter should be present", 1, fieldFilters.size());
        assertTrue("Field filter should be instance of StaticFieldFilter",
                fieldFilters.get(0) instanceof StaticFieldFilter);

        // The method filters list must contain the DefaultMethodFilter we added
        List<?> methodFilters = options.getMethodFilters();
        assertNotNull("methodFilters list must not be null", methodFilters);
        assertEquals("Exactly one method filter should be present", 1, methodFilters.size());
        assertTrue("Method filter should be instance of DefaultMethodFilter",
                methodFilters.get(0) instanceof DefaultMethodFilter);
    }
}
