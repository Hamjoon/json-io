package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.fail;

public class ReadOptionsBuilder_build_11_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // -----------------------------------------------------------------
        // 1. Reach into the builder's internal mutable ReadOptions instance
        // -----------------------------------------------------------------
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object internalOptions = optionsField.get(builder);

        // -----------------------------------------------------------------
        // 2. Populate a mutable map (aliasTypeNames) and a mutable list
        //    (fieldFilters) so we can later verify they become unmodifiable.
        // -----------------------------------------------------------------
        // aliasTypeNames map
        Field aliasMapField = internalOptions.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasMapField.get(internalOptions);
        aliasMap.put("myAlias", String.class); // mutable before build

        // fieldFilters list
        Field filtersField = internalOptions.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filterList = (List<FieldFilter>) filtersField.get(internalOptions);
        filterList.add(new StaticFieldFilter()); // mutable before build

        // -----------------------------------------------------------------
        // 3. Build the immutable ReadOptions instance
        // -----------------------------------------------------------------
        ReadOptions readOptions = builder.build();

        // -----------------------------------------------------------------
        // 4. Verify that aliasTypeNames is now an unmodifiable map
        // -----------------------------------------------------------------
        Field builtAliasMapField = readOptions.getClass().getDeclaredField("aliasTypeNames");
        builtAliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> builtAliasMap = (Map<String, Class<?>>) builtAliasMapField.get(readOptions);
        try {
            builtAliasMap.put("anotherAlias", Integer.class);
            fail("aliasTypeNames map should be unmodifiable after build()");
        } catch (UnsupportedOperationException ignored) {
            // expected – the map is unmodifiable
        }

        // -----------------------------------------------------------------
        // 5. Verify that fieldFilters is now an unmodifiable list
        // -----------------------------------------------------------------
        Field builtFiltersField = readOptions.getClass().getDeclaredField("fieldFilters");
        builtFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> builtFilters = (List<FieldFilter>) builtFiltersField.get(readOptions);
        try {
            builtFilters.add(new EnumFieldFilter());
            fail("fieldFilters list should be unmodifiable after build()");
        } catch (UnsupportedOperationException ignored) {
            // expected – the list is unmodifiable
        }
    }
}
