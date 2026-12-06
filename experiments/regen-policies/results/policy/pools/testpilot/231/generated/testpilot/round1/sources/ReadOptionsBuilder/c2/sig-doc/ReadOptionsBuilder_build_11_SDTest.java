package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.RecordFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SDTest {

    @Test
    public void testBuild() {
        // Create mock collaborators for all configurable parts of ReadOptions
        ArrayFactory arrayFactory = Mockito.mock(ArrayFactory.class);
        EnumClassFactory enumFactory = Mockito.mock(EnumClassFactory.class);
        RecordFactory recordFactory = Mockito.mock(RecordFactory.class);
        ThrowableFactory throwableFactory = Mockito.mock(ThrowableFactory.class);
        InjectorFactory injectorFactory = Mockito.mock(InjectorFactory.class);
        FieldFilter fieldFilter = Mockito.mock(FieldFilter.class);
        MetaUtils metaUtils = Mockito.mock(MetaUtils.class);

        // Build the ReadOptions using the builder, injecting the mocks
        ReadOptions options = new ReadOptionsBuilder()
                .withArrayFactory(arrayFactory)
                .withEnumClassFactory(enumFactory)
                .withRecordFactory(recordFactory)
                .withThrowableFactory(throwableFactory)
                .withInjectorFactory(injectorFactory)
                .withFieldFilter(fieldFilter)
                .withMetaUtils(metaUtils)
                .build();

        // Verify that the built ReadOptions contains exactly the objects we supplied
        assertSame("ArrayFactory should be the one supplied to the builder", arrayFactory, options.getArrayFactory());
        assertSame("EnumClassFactory should be the one supplied to the builder", enumFactory, options.getEnumClassFactory());
        assertSame("RecordFactory should be the one supplied to the builder", recordFactory, options.getRecordFactory());
        assertSame("ThrowableFactory should be the one supplied to the builder", throwableFactory, options.getThrowableFactory());
        assertSame("InjectorFactory should be the one supplied to the builder", injectorFactory, options.getInjectorFactory());
        assertSame("FieldFilter should be the one supplied to the builder", fieldFilter, options.getFieldFilter());
        assertSame("MetaUtils should be the one supplied to the builder", metaUtils, options.getMetaUtils());

        // Ensure that the builder does not return null for any of the required components
        assertNotNull("ReadOptions must not be null", options);
        assertNotNull("ArrayFactory must not be null", options.getArrayFactory());
        assertNotNull("EnumClassFactory must not be null", options.getEnumClassFactory());
        assertNotNull("RecordFactory must not be null", options.getRecordFactory());
        assertNotNull("ThrowableFactory must not be null", options.getThrowableFactory());
        assertNotNull("InjectorFactory must not be null", options.getInjectorFactory());
        assertNotNull("FieldFilter must not be null", options.getFieldFilter());
        assertNotNull("MetaUtils must not be null", options.getMetaUtils());
    }
}
