package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SBDTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange: create a builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);

        // Act: add the filter under a specific name
        builder.addMethodFilter("myFilter", mockFilter);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);

        // Inside the options object, retrieve the 'methodFilters' map
        Field methodFiltersField = optionsObj.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(optionsObj);

        // Assert: the map contains the filter with the correct key and value
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertThat("methodFilters should contain the added entry",
                methodFilters, hasEntry(equalTo("myFilter"), sameInstance(mockFilter)));
    }
}
