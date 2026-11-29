package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.reflect.filters.field.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_49_SDTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // create a builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // mock a FieldFilter that reports a known name
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        Mockito.when(mockFilter.getName()).thenReturn("myTestFilter");
        // the accept method is not used in this test, but must be stubbed
        Mockito.when(mockFilter.accept(Mockito.any())).thenReturn(true);

        // add the mock filter to the builder
        builder.addFieldFilter(mockFilter);

        // verify the filter is present after addition
        List<FieldFilter> beforeRemoval = getFieldFilters(builder);
        assertTrue("Filter should be present after addition", beforeRemoval.contains(mockFilter));

        // remove the filter by its name
        builder.removeFieldFilter("myTestFilter");

        // verify the filter has been removed
        List<FieldFilter> afterRemoval = getFieldFilters(builder);
        assertFalse("Filter should be removed after removeFieldFilter call", afterRemoval.contains(mockFilter));

        // removing a non‑existent filter must not affect the list (and must not throw)
        builder.removeFieldFilter("nonExistentFilter");
        List<FieldFilter> afterNonExistent = getFieldFilters(builder);
        assertEquals("List size should stay the same after trying to remove a non‑existent filter",
                afterRemoval.size(), afterNonExistent.size());
    }

    @SuppressWarnings("unchecked")
    private List<FieldFilter> getFieldFilters(WriteOptionsBuilder builder) throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        field.setAccessible(true);
        return (List<FieldFilter>) field.get(builder);
    }
}
