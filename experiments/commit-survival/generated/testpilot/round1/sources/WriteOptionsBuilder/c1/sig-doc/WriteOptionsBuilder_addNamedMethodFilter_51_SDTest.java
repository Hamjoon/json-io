package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNamedMethodFilter_51_SDTest {

    // simple class used for the filter test
    public static class SampleClass {
        public String getValue() { return "value"; }
    }

    @Test
    public void testAddNamedMethodFilter() throws Exception {
        // create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // obtain the private methodFilters list via reflection
        Field filtersField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<MethodFilter> before = (List<MethodFilter>) filtersField.get(builder);
        int beforeSize = before.size();

        // add a named method filter
        builder.addNamedMethodFilter("myFilter", SampleClass.class, "getValue");

        // verify the list grew by one and contains a NamedMethodFilter with the expected data
        @SuppressWarnings("unchecked")
        List<MethodFilter> after = (List<MethodFilter>) filtersField.get(builder);
        assertEquals(beforeSize + 1, after.size());

        MethodFilter last = after.get(after.size() - 1);
        assertTrue("Last filter should be a NamedMethodFilter", last instanceof NamedMethodFilter);
        NamedMethodFilter namedFilter = (NamedMethodFilter) last;

        // inspect the internal fields of NamedMethodFilter
        Field nameField = NamedMethodFilter.class.getDeclaredField("filterName");
        nameField.setAccessible(true);
        assertEquals("myFilter", nameField.get(namedFilter));

        Field classField = NamedMethodFilter.class.getDeclaredField("clazz");
        classField.setAccessible(true);
        assertEquals(SampleClass.class, classField.get(namedFilter));

        Field methodField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodField.setAccessible(true);
        assertEquals("getValue", methodField.get(namedFilter));

        // verify the filter logic works as expected
        Accessor matchingAccessor = Mockito.mock(Accessor.class);
        Mockito.when(matchingAccessor.getMethodName()).thenReturn("getValue");
        Mockito.when(matchingAccessor.getDeclaringClass()).thenReturn(SampleClass.class);
        assertTrue("Filter should accept matching accessor", namedFilter.filter(matchingAccessor));

        Accessor nonMatchingAccessor = Mockito.mock(Accessor.class);
        Mockito.when(nonMatchingAccessor.getMethodName()).thenReturn("otherMethod");
        Mockito.when(nonMatchingAccessor.getDeclaringClass()).thenReturn(SampleClass.class);
        assertFalse("Filter should reject non‑matching accessor", namedFilter.filter(nonMatchingAccessor));
    }
}
