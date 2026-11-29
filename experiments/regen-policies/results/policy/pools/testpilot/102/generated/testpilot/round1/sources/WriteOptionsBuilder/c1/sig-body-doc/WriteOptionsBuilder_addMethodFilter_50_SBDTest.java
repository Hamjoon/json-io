package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SBDTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a fresh builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);

        // Act – add the filter and capture the returned builder for chaining verification
        WriteOptionsBuilder returned = builder.addMethodFilter("myFilter", mockFilter);

        // Assert – the returned builder should be the same instance (fluent API)
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, the map that holds method filters is named 'methodFilters'
        Field mapField = options.getClass().getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(options);

        // Verify that the map now contains the filter under the supplied name
        assertTrue("methodFilters map should contain the added filter name", methodFilters.containsKey("myFilter"));
        assertSame("The stored filter should be the same instance that was added", mockFilter, methodFilters.get("myFilter"));
    }
}
