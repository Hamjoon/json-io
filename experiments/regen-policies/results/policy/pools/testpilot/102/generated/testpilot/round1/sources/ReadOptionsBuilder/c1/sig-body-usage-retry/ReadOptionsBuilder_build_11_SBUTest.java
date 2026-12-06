package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBUTest {

    @Test
    public void testBuild() {
        // Build a ReadOptions instance with the default builder configuration
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // Basic sanity check
        assertNotNull("ReadOptions should not be null", options);

        // 1. aliasTypeNames (Map)
        try {
            options.getAliasTypeNames().put("testAlias", String.class);
            fail("aliasTypeNames should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 2. fieldFilters (List)
        try {
            options.getFieldFilters().add(Mockito.mock(FieldFilter.class));
            fail("fieldFilters should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 3. injectorFactories (List)
        try {
            options.getInjectorFactories().add(Mockito.mock(InjectorFactory.class));
            fail("injectorFactories should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 4. customOptions (Map)
        try {
            options.getCustomOptions().put("key", "value");
            fail("customOptions should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 5. excludedFieldNames (Map)
        try {
            options.getExcludedFieldNames().put(String.class, Collections.singleton("field"));
            fail("excludedFieldNames should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 6. fieldsNotImported (Map)
        try {
            options.getFieldsNotImported().put(String.class, Collections.singleton("field"));
            fail("fieldsNotImported should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 7. classFactoryMap (Map)
        try {
            options.getClassFactoryMap().put(String.class,
                    Mockito.mock(JsonReader.ClassFactory.class));
            fail("classFactoryMap should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 8. customReaderClasses (Map)
        try {
            options.getCustomReaderClasses().put(String.class,
                    Mockito.mock(JsonReader.JsonClassReader.class));
            fail("customReaderClasses should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 9. nonRefClasses (Set) – accessed via the unmodifiable view
        try {
            options.getNonRefClasses().add(String.class);
            fail("nonRefClasses should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 10. notCustomReadClasses (Set)
        try {
            options.getNotCustomReadClasses().add(String.class);
            fail("notCustomReadClasses should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 11. converterOptions.converterOverrides (Map)
        try {
            options.getConverterOptions().getConverterOverrides().put("override", new Object());
            fail("converterOverrides should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 12. converterOptions.customOptions (Map)
        try {
            options.getConverterOptions().getCustomOptions().put("opt", new Object());
            fail("converterOptions.customOptions should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
