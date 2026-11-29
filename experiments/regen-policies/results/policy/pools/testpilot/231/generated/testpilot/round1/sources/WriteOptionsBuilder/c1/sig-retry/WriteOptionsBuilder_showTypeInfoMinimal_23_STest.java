package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link WriteOptionsBuilder#showTypeInfoMinimal()}.
 */
public class WriteOptionsBuilder_showTypeInfoMinimal_23_STest {

    @Test
    public void testShowTypeInfoMinimal() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable minimal type‑info handling
        WriteOptions options = builder.showTypeInfoMinimal().build();

        // -----------------------------------------------------------------
        // The public API of WriteOptions varies between library versions:
        //   * some versions expose a getTypeInfo() method,
        //   * others expose a public field named "typeInfo".
        // To keep the test robust we try the method first and fall back to
        // the field via reflection.
        // -----------------------------------------------------------------
        Object actualTypeInfo;
        try {
            Method getter = options.getClass().getMethod("getTypeInfo");
            actualTypeInfo = getter.invoke(options);
        } catch (NoSuchMethodException e) {
            Field field = options.getClass().getDeclaredField("typeInfo");
            field.setAccessible(true);
            actualTypeInfo = field.get(options);
        }

        // Assert: the resulting WriteOptions must have the MINIMAL TypeInfo setting
        assertEquals(
                "showTypeInfoMinimal() should configure the builder to use MINIMAL type info",
                WriteOptionsBuilder.TypeInfo.MINIMAL,
                actualTypeInfo
        );
    }
}
