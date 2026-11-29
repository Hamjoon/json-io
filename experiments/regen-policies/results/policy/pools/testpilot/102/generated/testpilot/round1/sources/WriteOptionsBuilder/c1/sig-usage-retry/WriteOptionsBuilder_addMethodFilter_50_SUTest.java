package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addMethodFilter(String, MethodFilter)}.
 */
public class WriteOptionsBuilder_addMethodFilter_50_SUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange: create a builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);

        // Act: add the filter under a specific name
        builder.addMethodFilter("myFilter", mockFilter);
        // Build the WriteOptions instance that actually holds the map
        WriteOptions options = builder.build();

        // Assert: the internal map of method filters contains the entry we added
        Field field = WriteOptions.class.getDeclaredField("methodFilters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) field.get(options);

        assertNotNull("Method filters map should not be null", methodFilters);
        assertThat("Method filters map should contain the added filter",
                methodFilters, hasEntry("myFilter", mockFilter));
    }
}
