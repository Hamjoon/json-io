package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addMethodFilter(String, MethodFilter)}.
 */
public class WriteOptionsBuilder_addMethodFilter_50_SBDUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a mock MethodFilter
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        Mockito.when(mockFilter.shouldExclude(Mockito.any())).thenReturn(false);

        // Act – add the filter to a new builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addMethodFilter("myTestFilter", mockFilter);

        // Use reflection to obtain the internal WriteOptions instance
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection to obtain the methodFilters map from the WriteOptions instance
        Field mapField = options.getClass().getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(options);

        // Assert – the map contains the filter under the correct key
        assertThat("Method filter map should contain the added filter",
                methodFilters, Matchers.hasEntry("myTestFilter", mockFilter));

        // Additionally verify that adding another filter with a different name works
        MethodFilter anotherFilter = Mockito.mock(MethodFilter.class);
        builder.addMethodFilter("secondFilter", anotherFilter);
        // Refresh the map reference (the same map instance is used)
        assertThat("Method filter map should contain the second filter as well",
                methodFilters, Matchers.hasEntry("secondFilter", anotherFilter));
    }
}
