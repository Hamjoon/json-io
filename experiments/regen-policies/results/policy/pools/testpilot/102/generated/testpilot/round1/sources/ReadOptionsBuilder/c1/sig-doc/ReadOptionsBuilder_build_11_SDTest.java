package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_build_11_SDTest {

    @Test
    public void testBuild() {
        // Arrange – create custom objects to inject into the builder
        ClassLoader customClassLoader = new ClassLoader() {};
        InjectorFactory mockInjectorFactory = Mockito.mock(InjectorFactory.class);
        FieldFilter customFilter = new StaticFieldFilter();

        // Act – configure the builder and build the ReadOptions instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .withClassLoader(customClassLoader)
                .withInjectorFactory(mockInjectorFactory)
                .withFieldFilter(customFilter);

        ReadOptions options = builder.build();

        // Assert – verify that the built options contain the supplied values
        assertNotNull("ReadOptions should not be null", options);
        assertSame("ClassLoader should be the one supplied to the builder",
                customClassLoader, options.getClassLoader());
        assertSame("InjectorFactory should be the mock supplied to the builder",
                mockInjectorFactory, options.getInjectorFactory());

        // The field‑filter list should contain the custom filter we added
        assertThat("FieldFilters should contain the custom filter",
                options.getFieldFilters(), hasItem(customFilter));
    }
}
