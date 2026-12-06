package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_53_SDTest {

    // a simple class used for the filter test
    public static class SampleClass {
        public String getValue() { return "value"; }
    }

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // act – add a named method filter for SampleClass.getValue()
        String filterName = "myFilter";
        builder.addNamedMethodFilter(filterName, SampleClass.class, "getValue");

        // locate the internal List<MethodFilter> that holds the filters.
        // The field name is known in the current implementation ("methodFilters").
        // If the name ever changes we fall back to a reflective search.
        Field filterListField;
        try {
            filterListField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        } catch (NoSuchFieldException e) {
            // fallback: search for any List<MethodFilter> field
            filterListField = null;
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object value = f.get(builder);
                    if (value instanceof List) {
                        List<?> list = (List<?>) value;
                        if (!list.isEmpty() && list.get(0) instanceof MethodFilter) {
                            filterListField = f;
                            break;
                        }
                    }
                }
            }
        }

        assertNotNull("Could not locate the internal method‑filter list in WriteOptionsBuilder", filterListField);
        filterListField.setAccessible(true);

        // retrieve the list and verify it contains exactly one filter – the NamedMethodFilter we added
        @SuppressWarnings("unchecked")
        List<MethodFilter> filters = (List<MethodFilter>) filterListField.get(builder);
        assertEquals("Expected exactly one method filter after addNamedMethodFilter", 1, filters.size());

        MethodFilter filter = filters.get(0);
        assertTrue("Filter should be an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // verify the internal state of the NamedMethodFilter matches the arguments we supplied
        // NamedMethodFilter stores the name, class and method name in private fields; we access them via reflection.
        Field nameField = NamedMethodFilter.class.getDeclaredField("filterName");
        nameField.setAccessible(true);
        assertEquals(filterName, nameField.get(namedFilter));

        Field classField = NamedMethodFilter.class.getDeclaredField("clazz");
        classField.setAccessible(true);
        assertEquals(SampleClass.class, classField.get(namedFilter));

        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        assertEquals("getValue", methodField.get(namedFilter));
    }
}
