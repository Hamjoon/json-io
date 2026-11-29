package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.util.Collection;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_STest {

    @Test
    public void testBuild() throws Exception {
        // Build a ReadOptions instance using the default builder (no customisation)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // The result must not be null
        assertNotNull("ReadOptions should not be null", options);

        // Verify that the default ArrayFactory is present via its public accessor
        ArrayFactory arrayFactory = options.getArrayFactory();
        assertNotNull("Default ArrayFactory should be set", arrayFactory);
        assertTrue("Default ArrayFactory should be an instance of ArrayFactory",
                arrayFactory instanceof ArrayFactory);

        // Verify that the default InjectorFactory is present via its public accessor
        InjectorFactory injectorFactory = options.getInjectorFactory();
        assertNotNull("Default InjectorFactory should be set", injectorFactory);
        assertTrue("Default InjectorFactory should be an instance of InjectorFactory",
                injectorFactory instanceof InjectorFactory);

        // Verify that the default field filter collection is initialised (may be empty)
        Collection<FieldFilter> fieldFilters = options.getFieldFilters();
        assertNotNull("Field filter collection should be initialised", fieldFilters);
        assertTrue("Field filter collection should be a java.util.Collection",
                Collection.class.isAssignableFrom(fieldFilters.getClass()));
    }
}
