package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasEntry;

public class WriteOptionsBuilder_addMethodFilter_50_STest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        String filterName = "myTestFilter";

        // Act
        WriteOptionsBuilder returned = builder.addMethodFilter(filterName, mockFilter);

        // Assert fluent return
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Build the WriteOptions instance – the actual map lives inside this object
        WriteOptions options = builder.build();

        // Try to locate the internal map that stores method filters.
        // The field name has changed in different library versions, so we attempt a few known names.
        Field mapField = null;
        String[] possibleNames = {"methodFilters", "methodFilterMap", "methodFiltersMap"};
        for (String name : possibleNames) {
            try {
                mapField = WriteOptions.class.getDeclaredField(name);
                mapField.setAccessible(true);
                break;
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }
        assertNotNull("Could not locate the internal method‑filters map in WriteOptions", mapField);

        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(options);
        assertNotNull("Internal methodFilters map should not be null", methodFilters);
        assertThat("Method filter should be stored under the given name",
                methodFilters, hasEntry(filterName, mockFilter));
    }
}
