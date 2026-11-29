package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SUTest {

    @Test
    public void testBuild() throws Exception {
        // ----- arrange -------------------------------------------------------
        // custom field filter
        FieldFilter customFieldFilter = new EnumFieldFilter();

        // custom method filter – the constructor requires a target class and a pattern
        MethodFilter customMethodFilter = new NamedMethodFilter(Object.class, "get*");

        // build the WriteOptions with a mixture of primitive flags and custom objects
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .closeStream(false)
                .withFieldFilter(customFieldFilter)
                .withMethodFilter(customMethodFilter);

        // ----- act -----------------------------------------------------------
        WriteOptions options = builder.build();

        // ----- assert --------------------------------------------------------
        // Use reflection to verify that the internal state of WriteOptions matches
        // what we supplied to the builder.

        Class<?> optClass = options.getClass();

        // prettyPrint flag
        Field prettyPrintField = optClass.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        assertTrue("prettyPrint should be true", (Boolean) prettyPrintField.get(options));

        // writeLongsAsStrings flag
        Field writeLongsField = optClass.getDeclaredField("writeLongsAsStrings");
        writeLongsField.setAccessible(true);
        assertTrue("writeLongsAsStrings should be true", (Boolean) writeLongsField.get(options));

        // closeStream flag
        Field closeStreamField = optClass.getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        assertFalse("closeStream should be false", (Boolean) closeStreamField.get(options));

        // fieldFilter reference
        Field fieldFilterField = optClass.getDeclaredField("fieldFilter");
        fieldFilterField.setAccessible(true);
        assertSame("fieldFilter should be the same instance supplied",
                customFieldFilter, fieldFilterField.get(options));

        // methodFilter reference
        Field methodFilterField = optClass.getDeclaredField("methodFilter");
        methodFilterField.setAccessible(true);
        assertSame("methodFilter should be the same instance supplied",
                customMethodFilter, methodFilterField.get(options));
    }
}
