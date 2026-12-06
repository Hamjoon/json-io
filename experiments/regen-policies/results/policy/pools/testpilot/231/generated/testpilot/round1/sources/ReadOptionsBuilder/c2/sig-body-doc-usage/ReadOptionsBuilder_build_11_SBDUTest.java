package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.RecordFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBDUTest {

    @Test
    public void testBuild() {
        // -----------------------------------------------------------------
        // Arrange – configure a builder with a variety of options that will
        // populate the internal mutable collections of ReadOptions.
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // alias map
        builder.alias("myAlias", String.class);

        // coerced types map
        builder.coercedType(Number.class, Long.class);

        // not‑custom‑read set
        builder.notCustomRead(Throwable.class);

        // custom reader map (mocked)
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);
        builder.customReader(String.class, mockReader);

        // class‑factory map
        builder.classFactory(String.class, new ArrayFactory());

        // non‑reference set
        builder.nonReference(String.class);

        // converter‑override map (mocked)
        JsonReader.Converter mockConverter = Mockito.mock(JsonReader.Converter.class);
        builder.converterOverride(String.class, mockConverter);

        // custom options map
        builder.customOption("optKey", "optValue");

        // field‑filter list
        builder.fieldFilter(new StaticFieldFilter());

        // injector‑factory list
        builder.injectorFactory(new MethodInjectorFactory());

        // -----------------------------------------------------------------
        // Act – build the immutable ReadOptions instance.
        // -----------------------------------------------------------------
        ReadOptions opts = builder.build();

        // -----------------------------------------------------------------
        // Assert – each collection exposed by ReadOptions must be
        // unmodifiable.  Any attempt to mutate them should throw
        // UnsupportedOperationException.
        // -----------------------------------------------------------------
        assertUnsupported(() -> opts.aliasTypeNames.put("newAlias", Integer.class));
        assertUnsupported(() -> opts.coercedTypes.put(Number.class, Integer.class));
        assertUnsupported(() -> opts.notCustomReadClasses.add(Integer.class));
        assertUnsupported(() -> opts.customReaderClasses.put(Integer.class, mockReader));
        assertUnsupported(() -> opts.classFactoryMap.put(Integer.class, new RecordFactory()));
        assertUnsupported(() -> opts.nonRefClasses.add(Integer.class));
        assertUnsupported(() -> opts.converterOptions.converterOverrides.put(Integer.class, mockConverter));
        assertUnsupported(() -> opts.converterOptions.customOptions.put("newKey", "newVal"));
        assertUnsupported(() -> opts.excludedFieldNames.put(String.class, Collections.singleton("field")));
        assertUnsupported(() -> opts.fieldsNotImported.put(String.class, Collections.singleton("field")));
        assertUnsupported(() -> opts.fieldFilters.add(new EnumFieldFilter()));
        assertUnsupported(() -> opts.injectorFactories.add(Mockito.mock(InjectorFactory.class)));
        assertUnsupported(() -> opts.customOptions.put("anotherKey", "anotherVal"));
    }

    /**
     * Helper that asserts the supplied runnable throws
     * {@link UnsupportedOperationException}.  If no exception is thrown the test fails.
     */
    private void assertUnsupported(Runnable r) {
        try {
            r.run();
            fail("Expected UnsupportedOperationException but none was thrown");
        } catch (UnsupportedOperationException ignored) {
            // expected – collection is immutable
        }
    }
}
