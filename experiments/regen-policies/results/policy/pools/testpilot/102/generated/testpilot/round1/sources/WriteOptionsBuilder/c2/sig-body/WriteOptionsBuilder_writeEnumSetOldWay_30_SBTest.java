package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumSetOldWay_30_SBTest {

    @Test
    public void testWriteEnumSetOldWay() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Call the method with true and verify the returned instance is the same
        WriteOptionsBuilder returned = builder.writeEnumSetOldWay(true);
        assertSame("Method should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("Internal options object should not be null", optionsObj);

        // Inside the options object, the flag is named 'enumSetWrittenOldWay'
        Field flagField = optionsObj.getClass().getDeclaredField("enumSetWrittenOldWay");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(optionsObj);
        assertTrue("enumSetWrittenOldWay should be true after writeEnumSetOldWay(true)", flagValue);

        // Now set it to false and verify again
        builder.writeEnumSetOldWay(false);
        boolean flagValueAfterFalse = (boolean) flagField.get(optionsObj);
        assertFalse("enumSetWrittenOldWay should be false after writeEnumSetOldWay(false)", flagValueAfterFalse);
    }
}
