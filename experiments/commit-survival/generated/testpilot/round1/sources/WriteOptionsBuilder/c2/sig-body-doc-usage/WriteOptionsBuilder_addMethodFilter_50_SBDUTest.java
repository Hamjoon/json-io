package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addMethodFilter_50_SBDUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a builder and a simple MethodFilter that excludes a method named "getSecret"
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter filter = new MethodFilter() {
            @Override
            public boolean shouldExclude(Method method) {
                return "getSecret".equals(method.getName());
            }
        };

        // Act – add the filter under a specific name
        builder.addMethodFilter("excludeSecret", filter);

        // Use reflection to reach the private WriteOptions instance inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside WriteOptions, retrieve the methodFilters map
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Assert – the map contains the filter under the given name and the stored instance is the same
        assertThat("methodFilters map should contain the added key", methodFilters, hasKey("excludeSecret"));
        assertSame("Stored filter should be the same instance that was added", filter, methodFilters.get("excludeSecret"));
    }
}
