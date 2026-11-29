package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_20_STest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test
        WriteOptionsBuilder returned = builder.showTypeInfoMinimal();

        // Assert – the method should be fluent (return the same builder)
        assertSame("showTypeInfoMinimal() should return the same builder instance", builder, returned);

        // Build the options object to inspect the configured state
        WriteOptions options = builder.build();
        assertNotNull("The built WriteOptions must not be null", options);

        // Verify that the type‑info setting is the minimal variant.
        // WriteOptions exposes the setting via a public getter; if it does not,
        // we fall back to reflection so the test remains robust against
        // implementation details.
        try {
            // Prefer the public accessor if it exists
            java.lang.reflect.Method getter = options.getClass().getMethod("getTypeInfo");
            Object typeInfo = getter.invoke(options);
            assertEquals("TypeInfo should be set to MINIMAL after showTypeInfoMinimal()",
                    WriteOptionsBuilder.TypeInfo.MINIMAL, typeInfo);
        } catch (NoSuchMethodException e) {
            // No public getter – use reflection to read the private field directly
            try {
                java.lang.reflect.Field field = options.getClass().getDeclaredField("typeInfo");
                field.setAccessible(true);
                Object typeInfo = field.get(options);
                assertEquals("TypeInfo should be set to MINIMAL after showTypeInfoMinimal()",
                        WriteOptionsBuilder.TypeInfo.MINIMAL, typeInfo);
            } catch (Exception ex) {
                fail("Unable to verify typeInfo field: " + ex);
            }
        } catch (Exception e) {
            fail("Unexpected exception while checking typeInfo: " + e);
        }
    }
}
