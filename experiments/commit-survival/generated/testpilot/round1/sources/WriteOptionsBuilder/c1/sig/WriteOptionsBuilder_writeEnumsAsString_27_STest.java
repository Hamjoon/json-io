package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_27_STest {

    @Test
    public void testWriteEnumsAsString() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable enum‑as‑string handling
        builder.writeEnumsAsString();

        // Use reflection to obtain the internal list of field filters
        Field filtersField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(builder);

        // Assert – the list must contain an EnumFieldFilter instance
        boolean containsEnumFilter = false;
        for (FieldFilter filter : filters) {
            if (filter instanceof EnumFieldFilter) {
                containsEnumFilter = true;
                break;
            }
        }
        assertTrue("WriteOptionsBuilder should contain an EnumFieldFilter after writeEnumsAsString()",
                containsEnumFilter);
    }
}
