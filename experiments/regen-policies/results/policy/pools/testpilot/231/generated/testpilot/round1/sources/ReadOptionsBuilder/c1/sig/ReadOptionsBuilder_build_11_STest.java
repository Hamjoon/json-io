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
import static org.junit.Assert.*;
import java.lang.reflect.Field;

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

        // Verify that the expected internal fields are present and non‑null.
        // The field names are based on the builder's typical configuration options.
        String[] fieldNames = {
                "arrayFactory",
                "enumClassFactory",
                "recordFactory",
                "throwableFactory",
                "injectorFactory",
                "fieldFilter",
                "metaUtils",
                "methodInjectorFactory"
        };

        Class<?> optClass = options.getClass();
        for (String name : fieldNames) {
            Field f = optClass.getDeclaredField(name);
            f.setAccessible(true);
            Object value = f.get(options);
            assertNotNull("Field '" + name + "' should be initialized by the builder", value);
        }

        // Additionally, verify that the concrete types of a few fields match the expected defaults.
        // These checks are defensive – they will still pass if the defaults change to a subclass.
        Field arrayFactoryField = optClass.getDeclaredField("arrayFactory");
        arrayFactoryField.setAccessible(true);
        assertTrue("arrayFactory should be an instance of ArrayFactory",
                arrayFactoryField.get(options) instanceof ArrayFactory);

        Field enumFactoryField = optClass.getDeclaredField("enumClassFactory");
        enumFactoryField.setAccessible(true);
        assertTrue("enumClassFactory should be an instance of EnumClassFactory",
                enumFactoryField.get(options) instanceof EnumClassFactory);

        Field fieldFilterField = optClass.getDeclaredField("fieldFilter");
        fieldFilterField.setAccessible(true);
        assertTrue("fieldFilter should be an instance of FieldFilter",
                fieldFilterField.get(options) instanceof FieldFilter);
    }
}
