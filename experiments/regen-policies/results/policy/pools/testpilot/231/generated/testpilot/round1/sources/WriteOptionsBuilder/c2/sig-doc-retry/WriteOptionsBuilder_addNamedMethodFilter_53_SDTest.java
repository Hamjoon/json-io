package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_53_SDTest {

    // Simple POJO used only to provide a class/method pair for the filter.
    static class Dummy {
        public String getValue() { return "value"; }
        private String value = "field";
    }

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // Arrange – create a fresh builder.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a NamedMethodFilter.
        builder.addNamedMethodFilter("myFilter", Dummy.class, "getValue");

        // -----------------------------------------------------------------
        // The internal list of method filters is private; obtain it via
        // reflection.  The exact field name may change between library
        // versions (e.g., "methodFilters", "filters", etc.).  To make the
        // test robust we locate the first field of type List that holds
        // MethodFilter instances.
        // -----------------------------------------------------------------
        Field filtersField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                // Heuristic: the field should be a List and its generic type
                // (erased at runtime) will hold MethodFilter objects.
                filtersField = f;
                break;
            }
        }
        assertNotNull("Could not locate the List field that stores method filters", filtersField);
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<MethodFilter> filters = (List<MethodFilter>) filtersField.get(builder);
        // -----------------------------------------------------------------

        // Look for a NamedMethodFilter that matches the parameters we supplied.
        NamedMethodFilter matchingFilter = null;
        for (MethodFilter filter : filters) {
            if (filter instanceof NamedMethodFilter) {
                NamedMethodFilter named = (NamedMethodFilter) filter;

                // The NamedMethodFilter stores its configuration in private fields.
                Field nameField = NamedMethodFilter.class.getDeclaredField("filterName");
                Field classField = NamedMethodFilter.class.getDeclaredField("clazz");
                Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
                nameField.setAccessible(true);
                classField.setAccessible(true);
                methodField.setAccessible(true);

                String filterName = (String) nameField.get(named);
                Class<?> filterClass = (Class<?>) classField.get(named);
                String filterMethod = (String) methodField.get(named);

                if ("myFilter".equals(filterName)
                        && Dummy.class.equals(filterClass)
                        && "getValue".equals(filterMethod)) {
                    matchingFilter = named;
                    break;
                }
            }
        }

        assertNotNull("The NamedMethodFilter should have been added to the builder", matchingFilter);
    }
}
