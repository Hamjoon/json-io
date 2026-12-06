package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReadOptionsBuilder_build_11_SDUTest {

    @Test
    public void testBuild() {
        // Arrange – create mocks and concrete objects for the builder
        InjectorFactory mockInjectorFactory = mock(InjectorFactory.class);
        FieldFilter customFilter = new StaticFieldFilter();
        ClassLoader customClassLoader = this.getClass().getClassLoader();

        // Act – configure the builder with a variety of options and build
        ReadOptions options = new ReadOptionsBuilder()
                .allowArrayFactory(true)
                .allowEnumClassFactory(true)
                .allowThrowableFactory(true)
                .returnAsJsonObjects()
                .injectorFactory(mockInjectorFactory)
                .fieldFilter(customFilter)
                .useClassLoader(customClassLoader)
                .build();

        // Assert – the built ReadOptions reflects the configuration
        assertNotNull("ReadOptions should not be null", options);
        assertTrue("ArrayFactory should be allowed", options.isAllowArrayFactory());
        assertTrue("EnumClassFactory should be allowed", options.isAllowEnumClassFactory());
        assertTrue("ThrowableFactory should be allowed", options.isAllowThrowableFactory());
        assertTrue("returnAsJsonObjects flag should be true", options.isReturnAsJsonObjects());

        assertSame("InjectorFactory should be the one supplied", mockInjectorFactory, options.getInjectorFactory());
        assertSame("FieldFilter should be the one supplied", customFilter, options.getFieldFilter());
        assertSame("ClassLoader should be the one supplied", customClassLoader, options.getClassLoader());
    }
}
