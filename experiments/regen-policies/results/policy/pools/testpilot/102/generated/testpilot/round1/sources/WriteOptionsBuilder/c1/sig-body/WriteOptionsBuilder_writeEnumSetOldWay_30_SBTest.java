package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeEnumSetOldWay_30_SBTest {

    @Test
    public void testWriteEnumSetOldWay() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // ---- Test setting to true ----
        builder.writeEnumSetOldWay(true);

        // Access the private 'options' field
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("Options object should not be null", options);

        // Access the private 'enumSetWrittenOldWay' field inside the options object
        Field enumSetField = options.getClass().getDeclaredField("enumSetWrittenOldWay");
        enumSetField.setAccessible(true);
        boolean enumSetWrittenOldWay = (Boolean) enumSetField.get(options);
        assertTrue("enumSetWrittenOldWay should be true after writeEnumSetOldWay(true)", enumSetWrittenOldWay);

        // ---- Test setting to false ----
        builder.writeEnumSetOldWay(false);
        // Re‑read the field (same objects, just a new value)
        enumSetWrittenOldWay = (Boolean) enumSetField.get(options);
        assertFalse("enumSetWrittenOldWay should be false after writeEnumSetOldWay(false)", enumSetWrittenOldWay);
    }
}
