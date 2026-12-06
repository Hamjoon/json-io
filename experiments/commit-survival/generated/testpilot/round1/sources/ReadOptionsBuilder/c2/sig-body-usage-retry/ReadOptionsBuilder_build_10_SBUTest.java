package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptionsBuilder;
import com.cedarsoftware.util.io.ReadOptions;
import com.cedarsoftware.util.io.ConverterOptions;
import com.cedarsoftware.util.io.JsonReader;
import com.cedarsoftware.util.io.Converter;
import com.cedarsoftware.util.io.factory.ArrayFactory;
import com.cedarsoftware.util.io.reflect.InjectorFactory;
import com.cedarsoftware.util.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.util.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;
import org.hamcrest.MatcherAssert;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_build_10_SBUTest {

    @Test
    public void testBuild() {
        // ------------------------------------------------------------
        // Build a ReadOptionsBuilder with a variety of configuration
        // ------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .alias("myAlias", String.class)
                .coerceType(Integer.class, Long.class)
                .notCustomRead(String.class)
                .customReader(String.class, (JsonReader.CustomReader) (jsonReader, type) -> "custom")
                .classFactory(String.class, new ArrayFactory(String.class))
                .nonRefClass(String.class)
                .converterOverride(String.class, (Converter) (obj, ctx) -> "converted")
                .customOption("optKey", "optValue")
                .excludeField("java.lang.String", "value")
                .fieldFilter(new EnumFieldFilter())
                .injectorFactory(new MethodInjectorFactory());

        // ------------------------------------------------------------
        // Build the ReadOptions instance
        // ------------------------------------------------------------
        ReadOptions options = builder.build();

        // ------------------------------------------------------------
        // Verify that the data we supplied is present
        // ------------------------------------------------------------
        assertEquals(String.class, options.aliasTypeNames.get("myAlias"));
        assertEquals(Long.class, options.coercedTypes.get(Integer.class));
        assertTrue(options.notCustomReadClasses.contains(String.class));
        assertTrue(options.customReaderClasses.containsKey(String.class));
        assertTrue(options.classFactoryMap.containsKey(String.class));
        assertTrue(options.nonRefClasses.contains(String.class));
        assertEquals("converted", options.converterOptions.converterOverrides.get(String.class));
        assertEquals("optValue", options.customOptions.get("optKey"));
        assertEquals("value", options.excludedFieldNames.get("java.lang.String"));
        MatcherAssert.assertThat(options.fieldFilters, hasItem(instanceOf(EnumFieldFilter.class)));
        MatcherAssert.assertThat(options.injectorFactories, hasItem(instanceOf(MethodInjectorFactory.class)));

        // ------------------------------------------------------------
        // Verify that all collections are unmodifiable
        // ------------------------------------------------------------
        // aliasTypeNames
        assertUnmodifiableMap(options.aliasTypeNames);
        // coercedTypes
        assertUnmodifiableMap(options.coercedTypes);
        // notCustomReadClasses
        assertUnmodifiableSet(options.notCustomReadClasses);
        // customReaderClasses
        assertUnmodifiableMap(options.customReaderClasses);
        // classFactoryMap
        assertUnmodifiableMap(options.classFactoryMap);
        // nonRefClasses
        assertUnmodifiableSet(options.nonRefClasses);
        // converterOverrides
        assertUnmodifiableMap(options.converterOptions.converterOverrides);
        // converter customOptions
        assertUnmodifiableMap(options.converterOptions.customOptions);
        // excludedFieldNames
        assertUnmodifiableMap(options.excludedFieldNames);
        // fieldsNotImported (should be empty but still unmodifiable)
        assertUnmodifiableMap(options.fieldsNotImported);
        // fieldFilters
        assertUnmodifiableList(options.fieldFilters);
        // injectorFactories
        assertUnmodifiableList(options.injectorFactories);
        // nonStandardSetters
        assertUnmodifiableMap(options.nonStandardSetters);
        // customOptions
        assertUnmodifiableMap(options.customOptions);
    }

    // -----------------------------------------------------------------
    // Helper assertions for unmodifiable collections
    // -----------------------------------------------------------------
    private static void assertUnmodifiableMap(Map<?, ?> map) {
        try {
            map.put(new Object(), new Object());
            fail("Expected UnsupportedOperationException for unmodifiable Map");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    private static void assertUnmodifiableSet(Set<?> set) {
        try {
            set.add(new Object());
            fail("Expected UnsupportedOperationException for unmodifiable Set");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    private static void assertUnmodifiableList(List<?> list) {
        try {
            list.add(new Object());
            fail("Expected UnsupportedOperationException for unmodifiable List");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
