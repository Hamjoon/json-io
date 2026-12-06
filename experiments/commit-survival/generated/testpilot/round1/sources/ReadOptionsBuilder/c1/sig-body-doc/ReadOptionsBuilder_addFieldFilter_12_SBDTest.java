package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#addFieldFilter(FieldFilter)}.
 */
public class ReadOptionsBuilder_addFieldFilter_12_SBDTest {

    @Test
    public void testAddFieldFilter() {
        // Arrange – create a builder and a simple field filter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter filter = new StaticFieldFilter();

        // Act – add the filter and verify the builder is returned for chaining
        assertSame("addFieldFilter should return the same builder instance for chaining",
                builder, builder.addFieldFilter(filter));

        // Build the ReadOptions instance
        Object readOptions = builder.build();   // the concrete type is ReadOptions

        // Assert – the internal fieldFilters list contains the filter we added
        try {
            Field fieldFiltersField = readOptions.getClass().getDeclaredField("fieldFilters");
            fieldFiltersField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<FieldFilter> fieldFilters = (List<FieldFilter>) fieldFiltersField.get(readOptions);
            assertNotNull("fieldFilters list should not be null", fieldFilters);
            assertThat("fieldFilters should contain the added filter", fieldFilters, Matchers.hasItem(filter));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access fieldFilters via reflection: " + e);
        }
    }
}
