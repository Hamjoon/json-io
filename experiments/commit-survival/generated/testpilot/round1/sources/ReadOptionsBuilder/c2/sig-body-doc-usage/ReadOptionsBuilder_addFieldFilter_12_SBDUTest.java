package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_12_SBDUTest {

    @Test
    public void testAddFieldFilter() {
        // Arrange – create a builder and a simple FieldFilter implementation
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter filter = new FieldFilter() {
            @Override
            public boolean shouldExclude(Field field) {
                // never exclude – the behaviour is irrelevant for this test
                return false;
            }
        };

        // Act – add the filter and build the ReadOptions instance
        builder.addFieldFilter(filter);
        Object readOptions = builder.build();   // returns a com.cedarsoftware.io.ReadOptions

        // Assert – the internal fieldFilters list contains the filter we added
        try {
            // The fieldFilters list is a private field inside ReadOptions
            Field ff = readOptions.getClass().getDeclaredField("fieldFilters");
            ff.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<FieldFilter> list = (List<FieldFilter>) ff.get(readOptions);

            assertNotNull("fieldFilters list should not be null", list);
            assertTrue("fieldFilters list should contain the added filter", list.contains(filter));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to inspect ReadOptions.fieldFilters via reflection: " + e);
        }
    }
}
