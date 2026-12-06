package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumSetOldWay_32_SBTest {

    @Test
    public void testWriteEnumSetOldWay() throws Exception {
        // Arrange: create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable the old‑way handling for EnumSet
        WriteOptionsBuilder returned = builder.writeEnumSetOldWay(true);

        // Assert: the method returns the same builder (fluent API)
        assertSame("writeEnumSetOldWay should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal state that the method is supposed to modify
        java.lang.reflect.Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        java.lang.reflect.Field flagField = options.getClass().getDeclaredField("enumSetWrittenOldWay");
        flagField.setAccessible(true);
        boolean flag = (boolean) flagField.get(options);
        assertTrue("enumSetWrittenOldWay should be true after writeEnumSetOldWay(true)", flag);

        // Act again: disable the old‑way handling
        builder.writeEnumSetOldWay(false);

        // Assert: the flag is now false
        boolean flagAfterReset = (boolean) flagField.get(options);
        assertFalse("enumSetWrittenOldWay should be false after writeEnumSetOldWay(false)", flagAfterReset);
    }
}
