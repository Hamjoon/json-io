package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.RecordFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Tests the {@link ReadOptionsBuilder#build()} method.
 */
public class ReadOptionsBuilder_build_11_STest {

    @Test
    public void testBuild() throws Exception {
        // Build a ReadOptions instance using the default builder.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // The result must not be null.
        assertNotNull("ReadOptions should not be null", options);

        // Verify that the expected public accessor methods return non‑null values.
        // The accessor names correspond to the typical getter naming convention.
        String[] getterNames = {
                "getArrayFactory",
                "getEnumClassFactory",
                "getRecordFactory",
                "getThrowableFactory",
                "getInjectorFactory",
                "getFieldFilter",
                "getMetaUtils",
                "getMethodInjectorFactory"
        };

        Class<?> optClass = options.getClass();
        for (String getterName : getterNames) {
            Method m = optClass.getMethod(getterName);
            Object value = m.invoke(options);
            assertNotNull("Result of " + getterName + "() should be non‑null", value);
        }

        // Additionally, verify that the concrete types of a few fields match the expected defaults.
        // These checks are defensive – they will still pass if the defaults change to a subclass.
        Method arrayFactoryGetter = optClass.getMethod("getArrayFactory");
        assertTrue("arrayFactory should be an instance of ArrayFactory",
                arrayFactoryGetter.invoke(options) instanceof ArrayFactory);

        Method enumFactoryGetter = optClass.getMethod("getEnumClassFactory");
        assertTrue("enumClassFactory should be an instance of EnumClassFactory",
                enumFactoryGetter.invoke(options) instanceof EnumClassFactory);

        Method fieldFilterGetter = optClass.getMethod("getFieldFilter");
        assertTrue("fieldFilter should be an instance of FieldFilter",
                fieldFilterGetter.invoke(options) instanceof FieldFilter);
    }
}
