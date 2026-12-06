package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.fail;

/**
 * Verifies that the collections/maps returned by {@link ReadOptions} are immutable.
 * The test uses the public accessor methods of {@link ReadOptions} rather than
 * accessing package‑private fields directly.
 */
public class ReadOptionsBuilder_build_10_SBDTest {

    @Test
    public void testBuild() {
        // Build a ReadOptions instance with the default (empty) configuration
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // -----------------------------------------------------------------
        // aliasTypeNames
        // -----------------------------------------------------------------
        try {
            options.getAliasTypeNames().put("test", Object.class);
            fail("aliasTypeNames should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // -----------------------------------------------------------------
        // coercedTypes
        // -----------------------------------------------------------------
        try {
            options.getCoercedTypes().put(String.class, Integer.class);
            fail("coercedTypes should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // -----------------------------------------------------------------
        // notCustomReadClasses
        // -----------------------------------------------------------------
        try {
            options.getNotCustomReadClasses().add(Object.class);
            fail("notCustomReadClasses should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // -----------------------------------------------------------------
        // customReaderClasses
        // -----------------------------------------------------------------
        try {
            options.getCustomReaderClasses().put(Object.class, null);
            fail("customReaderClasses should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // -----------------------------------------------------------------
        // classFactoryMap
        // -----------------------------------------------------------------
        try {
            options.getClassFactoryMap().put(Object.class, null);
            fail("classFactoryMap should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // -----------------------------------------------------------------
        // nonRefClasses
        // -----------------------------------------------------------------
        try {
            options.getNonRefClasses().add(Object.class);
            fail("nonRefClasses should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // -----------------------------------------------------------------
        // converterOptions.converterOverrides
        // -----------------------------------------------------------------
        try {
            options.getConverterOptions().getConverterOverrides().put(Object.class, null);
            fail("converterOverrides should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // -----------------------------------------------------------------
        // converterOptions.customOptions
        // -----------------------------------------------------------------
        try {
            options.getConverterOptions().getCustomOptions().put("key", "value");
            fail("converter customOptions should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // -----------------------------------------------------------------
        // excludedFieldNames
        // -----------------------------------------------------------------
        try {
            options.getExcludedFieldNames().put(Object.class, null);
            fail("excludedFieldNames should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // -----------------------------------------------------------------
        // fieldsNotImported
        // -----------------------------------------------------------------
        try {
            options.getFieldsNotImported().put(Object.class, null);
            fail("fieldsNotImported should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // -----------------------------------------------------------------
        // fieldFilters
        // -----------------------------------------------------------------
        try {
            options.getFieldFilters().add(null);
            fail("fieldFilters should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // -----------------------------------------------------------------
        // injectorFactories
        // -----------------------------------------------------------------
        try {
            options.getInjectorFactories().add(null);
            fail("injectorFactories should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // -----------------------------------------------------------------
        // nonStandardSetters
        // -----------------------------------------------------------------
        try {
            options.getNonStandardSetters().put("setter", null);
            fail("nonStandardSetters should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // -----------------------------------------------------------------
        // customOptions
        // -----------------------------------------------------------------
        try {
            options.getCustomOptions().put("opt", "val");
            fail("customOptions should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}
    }
}
