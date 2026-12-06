package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#closeStream(boolean)}.
 */
public class WriteOptionsBuilder_closeStream_31_STest {

    @Test
    public void testCloseStream() throws Exception {
        // Arrange – create a fresh builder and an accessor that can read the private
        //   “closeStream” field (or its getter if present).  The AccessorFactory is
        //   configured with the standard Get/Is method factories used by the library.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory accessorFactory = new AccessorFactory(
                new GetMethodAccessorFactory(),
                new IsMethodAccessorFactory()
        );
        // The field name used inside WriteOptionsBuilder is “closeStream”.
        Accessor closeStreamAccessor = accessorFactory.createAccessor(WriteOptionsBuilder.class, "closeStream");

        // Act – set the flag to true and verify the internal state.
        WriteOptionsBuilder returned1 = builder.closeStream(true);
        assertSame("Method should return the same builder instance for chaining", builder, returned1);
        Object valueAfterTrue = closeStreamAccessor.get(builder);
        assertTrue("closeStream flag should be true after calling closeStream(true)", (Boolean) valueAfterTrue);

        // Act – set the flag to false and verify the internal state again.
        WriteOptionsBuilder returned2 = builder.closeStream(false);
        assertSame("Method should still return the same builder instance", builder, returned2);
        Object valueAfterFalse = closeStreamAccessor.get(builder);
        assertFalse("closeStream flag should be false after calling closeStream(false)", (Boolean) valueAfterFalse);
    }
}
