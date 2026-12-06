package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.RecordFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReadOptionsBuilder#getDefaultReadOptions()}.
 */
public class ReadOptionsBuilder_getDefaultReadOptions_1_SBTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default options twice
        ReadOptions opt1 = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions opt2 = ReadOptionsBuilder.getDefaultReadOptions();

        // The method must never return null
        assertNotNull("Default ReadOptions should not be null", opt1);

        // The default instance is cached – both calls should return the same object
        assertSame("Subsequent calls should return the same ReadOptions instance", opt1, opt2);

        // Verify that the default factories are the expected concrete implementations
        assertThat("ArrayFactory should be the default", opt1.getArrayFactory(),
                Matchers.instanceOf(ArrayFactory.class));
        assertThat("EnumClassFactory should be the default", opt1.getEnumClassFactory(),
                Matchers.instanceOf(EnumClassFactory.class));
        assertThat("RecordFactory should be the default", opt1.getRecordFactory(),
                Matchers.instanceOf(RecordFactory.class));
        assertThat("ThrowableFactory should be the default", opt1.getThrowableFactory(),
                Matchers.instanceOf(ThrowableFactory.class));
        assertThat("InjectorFactory should be the default MethodInjectorFactory", opt1.getInjectorFactory(),
                Matchers.instanceOf(MethodInjectorFactory.class));

        // The default field filter is null (no filtering)
        assertNull("Default field filter should be null", opt1.getFieldFilter());

        // A few boolean defaults that are part of ReadOptions – they should be true as per library defaults
        assertTrue("useMaps should be true by default", opt1.isUseMaps());
        assertTrue("useEnumNames should be true by default", opt1.isUseEnumNames());
        assertTrue("useConstructor should be true by default", opt1.isUseConstructor());
    }
}
