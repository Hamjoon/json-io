package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class WriteOptionsBuilder_addMethodFilter_52_SBTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);

        // Act – add the filter and capture the returned builder
        WriteOptionsBuilder returned = builder.addMethodFilter("myFilter", mockFilter);

        // Assert – the builder should be fluent (return itself)
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Use reflection to reach the private WriteOptions instance inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection again to obtain the private methodFilters map from WriteOptions
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Verify that the map contains the expected entry
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertThat("methodFilters should contain the added filter",
                methodFilters, hasEntry("myFilter", mockFilter));
    }
}
