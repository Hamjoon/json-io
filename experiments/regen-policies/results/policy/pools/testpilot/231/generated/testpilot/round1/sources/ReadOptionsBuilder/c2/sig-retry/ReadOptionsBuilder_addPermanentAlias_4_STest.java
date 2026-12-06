package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_STest {

    // simple class used for aliasing
    public static class SampleClass {}

    @Test
    public void testAddPermanentAlias() {
        // Arrange: create a builder and define an alias for SampleClass
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String alias = "sample-alias";

        // Act: add a permanent alias and build the ReadOptions
        builder.addPermanentAlias(SampleClass.class, alias);
        ReadOptions options = builder.build();

        // Assert: the alias resolves to the original class via MetaUtils using the
        // class loader supplied to the builder (the same loader used for the global map).
        Class<?> resolved = MetaUtils.getClassForAlias(alias, builder.getClassLoader());
        assertNotNull("Alias should resolve to a class", resolved);
        assertEquals("Alias should resolve to SampleClass", SampleClass.class, resolved);

        // Additionally, verify that the alias is stored in the global (permanent) alias map.
        // The global map is also consulted via MetaUtils; we use the current thread's
        // context class loader which is the default loader for the global map.
        Class<?> globalResolved = MetaUtils.getClassForAlias(alias, Thread.currentThread().getContextClassLoader());
        assertNotNull("Global alias map should contain the alias", globalResolved);
        assertEquals("Global alias map should resolve to SampleClass", SampleClass.class, globalResolved);
    }
}
