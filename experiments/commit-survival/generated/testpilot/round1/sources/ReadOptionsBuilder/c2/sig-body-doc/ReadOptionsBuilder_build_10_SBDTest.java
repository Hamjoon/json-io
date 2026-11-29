package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_10_SBDTest {

    @Test
    public void testBuild() {
        // Build a ReadOptions instance with the default (empty) configuration
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // Verify that each collection/map is unmodifiable by attempting a mutation
        // and expecting an UnsupportedOperationException.

        // aliasTypeNames
        try {
            options.aliasTypeNames.put("test", Object.class);
            fail("aliasTypeNames should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // coercedTypes
        try {
            options.coercedTypes.put(String.class, Integer.class);
            fail("coercedTypes should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // notCustomReadClasses
        try {
            options.notCustomReadClasses.add(Object.class);
            fail("notCustomReadClasses should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // customReaderClasses
        try {
            options.customReaderClasses.put(Object.class, null);
            fail("customReaderClasses should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // classFactoryMap
        try {
            options.classFactoryMap.put(Object.class, null);
            fail("classFactoryMap should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // nonRefClasses
        try {
            options.nonRefClasses.add(Object.class);
            fail("nonRefClasses should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // converterOptions.converterOverrides
        try {
            options.converterOptions.converterOverrides.put(Object.class, null);
            fail("converterOverrides should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // converterOptions.customOptions
        try {
            options.converterOptions.customOptions.put("key", "value");
            fail("converter customOptions should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // excludedFieldNames
        try {
            options.excludedFieldNames.put(Object.class, null);
            fail("excludedFieldNames should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // fieldsNotImported
        try {
            options.fieldsNotImported.put(Object.class, null);
            fail("fieldsNotImported should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // fieldFilters
        try {
            options.fieldFilters.add(null);
            fail("fieldFilters should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // injectorFactories
        try {
            options.injectorFactories.add(null);
            fail("injectorFactories should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // nonStandardSetters
        try {
            options.nonStandardSetters.put("setter", null);
            fail("nonStandardSetters should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // customOptions
        try {
            options.customOptions.put("opt", "val");
            fail("customOptions should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}
    }
}
