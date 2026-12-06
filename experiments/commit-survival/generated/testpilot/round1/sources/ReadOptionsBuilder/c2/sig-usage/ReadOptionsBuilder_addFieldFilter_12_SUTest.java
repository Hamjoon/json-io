package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_12_SUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a fresh builder and capture the initial number of filters
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        List<FieldFilter> beforeList = getFieldFilterList(builder);
        int beforeSize = beforeList.size();

        // Act: add a mock FieldFilter
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        builder.addFieldFilter(mockFilter);

        // Assert: the internal list grew by one and contains the exact filter we added
        List<FieldFilter> afterList = getFieldFilterList(builder);
        int afterSize = afterList.size();

        assertEquals("Field filter list size should increase by one after addFieldFilter",
                beforeSize + 1, afterSize);
        assertSame("The last filter in the list should be the one we added",
                mockFilter, afterList.get(afterSize - 1));
    }

    /**
     * Uses reflection to obtain the private List<FieldFilter> field from ReadOptionsBuilder.
     */
    @SuppressWarnings("unchecked")
    private List<FieldFilter> getFieldFilterList(ReadOptionsBuilder builder) throws Exception {
        Field f = ReadOptionsBuilder.class.getDeclaredField("fieldFilters");
        f.setAccessible(true);
        return (List<FieldFilter>) f.get(builder);
    }
}
