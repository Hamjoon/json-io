package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_10_SDTest {

    /** Simple bean used for the filter test. */
    public static class SampleBean {
        public String getValue() { return "value"; }
        // a second method to ensure the filter is *named* (i.e. only the specified method is filtered)
        public String anotherMethod() { return "another"; }
    }

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Register a permanent named method filter for SampleBean#getValue()
        // -----------------------------------------------------------------
        String filterName = "sampleGetValueFilter";
        WriteOptionsBuilder.addPermanentNamedMethodFilter(filterName, SampleBean.class, "getValue");

        // -----------------------------------------------------------------
        // 2. Build a fresh WriteOptions instance – it should contain the filter
        // -----------------------------------------------------------------
        // The builder can be instantiated directly; the previous `newBuilder()` factory
        // method no longer exists.
        WriteOptions options = new WriteOptionsBuilder().build();

        // -----------------------------------------------------------------
        // 3. Extract the internal list of MethodFilters via reflection.
        //    The WriteOptions class keeps its filters in a field named
        //    "methodFilters" (type List<MethodFilter>).
        // -----------------------------------------------------------------
        Field filtersField = options.getClass().getDeclaredField("methodFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<MethodFilter> filters = (List<MethodFilter>) filtersField.get(options);
        assertNotNull("methodFilters list must not be null", filters);
        assertFalse("methodFilters list must contain at least one filter", filters.isEmpty());

        // -----------------------------------------------------------------
        // 4. Locate the NamedMethodFilter we just added.
        // -----------------------------------------------------------------
        NamedMethodFilter found = null;
        for (MethodFilter mf : filters) {
            if (mf instanceof NamedMethodFilter) {
                NamedMethodFilter nmf = (NamedMethodFilter) mf;
                // NamedMethodFilter stores the name, target class and method name.
                // Use reflection to read those private fields (they are final and not exposed).
                Field nameField = NamedMethodFilter.class.getDeclaredField("name");
                Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
                Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
                nameField.setAccessible(true);
                clazzField.setAccessible(true);
                methodNameField.setAccessible(true);
                String name = (String) nameField.get(nmf);
                Class<?> clazz = (Class<?>) clazzField.get(nmf);
                String methodName = (String) methodNameField.get(nmf);
                if (filterName.equals(name) && SampleBean.class.equals(clazz) && "getValue".equals(methodName)) {
                    found = nmf;
                    break;
                }
            }
        }

        assertNotNull("The permanent NamedMethodFilter should be present in WriteOptions", found);
    }
}
