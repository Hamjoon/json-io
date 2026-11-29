package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_10_SDTest {

    @Test
    public void testBuild() {
        // Arrange – create mocks / custom implementations
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // ArrayFactory requires a Class argument in its constructor
        ArrayFactory<Object> customArrayFactory = new ArrayFactory<Object>(Object.class) {
            @Override
            public Object createArray(Class<?> componentType, int length) {
                // simple implementation just for the test – returns a new Object array
                return java.lang.reflect.Array.newInstance(componentType, length);
            }
        };

        // Act – configure the builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .fieldFilter(mockFilter)          // method name in this version of the API
                .arrayFactory(customArrayFactory); // method name in this version of the API

        ReadOptions options = builder.build();

        // Assert – the built options must contain the values we supplied
        assertNotNull("ReadOptions should not be null", options);
        assertSame("FieldFilter should be the one supplied to the builder",
                mockFilter, options.fieldFilter());          // accessor name in this version
        assertSame("ArrayFactory should be the one supplied to the builder",
                customArrayFactory, options.arrayFactory()); // accessor name in this version
    }
}
