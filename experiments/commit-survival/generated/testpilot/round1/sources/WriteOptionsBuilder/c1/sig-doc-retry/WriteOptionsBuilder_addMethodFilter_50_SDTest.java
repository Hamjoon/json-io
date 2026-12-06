package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SDTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange – create a builder and a simple MethodFilter implementation
        // The current API does not provide a static builder() method, so we use the public constructor.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // The MethodFilter interface now defines: boolean filter(Class<?> clazz, String methodName)
        MethodFilter filter = new MethodFilter() {
            @Override
            public boolean filter(Class<?> clazz, String methodName) {
                // filter out any method named "getFoo"
                return "getFoo".equals(methodName);
            }
        };

        // Act – add the filter to the builder
        builder.addMethodFilter("myTestFilter", filter);
        WriteOptions options = builder.build();

        // Assert – the internal map of method filters contains the entry we added
        // (WriteOptions does not expose the map publicly, so we use reflection)
        Field mapField = WriteOptions.class.getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) mapField.get(options);

        assertNotNull("Method filter map should not be null", methodFilters);
        assertTrue("Method filter map should contain the added filter name",
                methodFilters.containsKey("myTestFilter"));
        assertSame("Stored filter should be the same instance that was added",
                filter, methodFilters.get("myTestFilter"));

        // Additional sanity check – the filter behaves as expected
        class Dummy {
            public String getFoo() { return "foo"; }
            public String getBar() { return "bar"; }
        }

        assertTrue("Filter should reject getFoo()", filter.filter(Dummy.class, "getFoo"));
        assertFalse("Filter should accept getBar()", filter.filter(Dummy.class, "getBar"));
    }
}
