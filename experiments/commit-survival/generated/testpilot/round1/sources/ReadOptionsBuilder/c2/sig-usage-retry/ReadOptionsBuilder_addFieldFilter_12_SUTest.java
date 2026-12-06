package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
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

        // The builder does not expose the filter list directly, so we obtain it from the
        // ReadOptions instance that the builder creates.
        ReadOptions beforeOptions = builder.build();
        List<FieldFilter> beforeList = getFieldFilterList(beforeOptions);
        int beforeSize = beforeList.size();

        // Act: add a mock FieldFilter
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        builder.addFieldFilter(mockFilter);

        // Build a new ReadOptions instance after the addition
        ReadOptions afterOptions = builder.build();
        List<FieldFilter> afterList = getFieldFilterList(afterOptions);
        int afterSize = afterList.size();

        // Assert: the internal list grew by one and contains the exact filter we added
        assertEquals("Field filter list size should increase by one after addFieldFilter",
                beforeSize + 1, afterSize);
        assertSame("The last filter in the list should be the one we added",
                mockFilter, afterList.get(afterSize - 1));
    }

    /**
     * Uses reflection to obtain the private List<FieldFilter> field from the given
     * object (ReadOptions or any other class that holds the list). The field name
     * in the current json‑io implementation is {@code fieldFilters}, but we also
     * try a few common alternatives to make the test robust against minor
     * implementation changes.
     */
    @SuppressWarnings("unchecked")
    private List<FieldFilter> getFieldFilterList(Object target) throws Exception {
        Class<?> clazz = target.getClass();
        String[] possibleNames = {"fieldFilters", "fieldFilter", "filters", "fieldFilterList"};
        Field field = null;
        for (String name : possibleNames) {
            try {
                field = clazz.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("Unable to locate a field holding the list of FieldFilter in " + clazz);
        }
        field.setAccessible(true);
        return (List<FieldFilter>) field.get(target);
    }
}
