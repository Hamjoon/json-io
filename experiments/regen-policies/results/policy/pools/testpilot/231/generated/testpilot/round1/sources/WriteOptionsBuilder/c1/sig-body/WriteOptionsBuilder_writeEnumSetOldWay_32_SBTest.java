package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeEnumSetOldWay_32_SBTest {

    @Test
    public void testWriteEnumSetOldWay() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – set the flag to true
        builder.writeEnumSetOldWay(true);

        // Assert – internal option should be true
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Field enumSetWrittenOldWayField = options.getClass().getDeclaredField("enumSetWrittenOldWay");
        enumSetWrittenOldWayField.setAccessible(true);
        boolean flagValue = (boolean) enumSetWrittenOldWayField.get(options);
        assertTrue("enumSetWrittenOldWay should be true after writeEnumSetOldWay(true)", flagValue);

        // Act – set the flag to false
        builder.writeEnumSetOldWay(false);

        // Assert – internal option should be false
        boolean flagValueAfterReset = (boolean) enumSetWrittenOldWayField.get(options);
        assertFalse("enumSetWrittenOldWay should be false after writeEnumSetOldWay(false)", flagValueAfterReset);
    }
}
