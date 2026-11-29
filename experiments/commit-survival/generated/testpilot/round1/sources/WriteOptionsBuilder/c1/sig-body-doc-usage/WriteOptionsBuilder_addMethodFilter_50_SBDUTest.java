package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SBDUTest {

    // Simple POJO used to obtain Method objects for the filter test
    public static class Sample {
        public String getSecret() { return "secret"; }
        public String getPublic() { return "public"; }
    }

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a filter that excludes any method named "getSecret"
        MethodFilter excludeSecretFilter = new MethodFilter() {
            @Override
            public boolean shouldExclude(Method method) {
                return "getSecret".equals(method.getName());
            }
        };

        // Act – add the filter to a new builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addMethodFilter("excludeSecret", excludeSecretFilter);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'methodFilters' map
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        // Assert – the map contains the filter under the correct name
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertTrue("methodFilters should contain the key 'excludeSecret'", methodFilters.containsKey("excludeSecret"));
        assertSame("Stored filter should be the same instance that was added",
                excludeSecretFilter, methodFilters.get("excludeSecret"));

        // Additional sanity check – the filter behaves as expected on real Method objects
        Method secretMethod = Sample.class.getMethod("getSecret");
        Method publicMethod = Sample.class.getMethod("getPublic");

        assertTrue("Filter should exclude getSecret()", excludeSecretFilter.shouldExclude(secretMethod));
        assertFalse("Filter should not exclude getPublic()", excludeSecretFilter.shouldExclude(publicMethod));
    }
}
