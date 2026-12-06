package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeEnumSetOldWay_32_SBDTest {

    @Test
    public void testWriteEnumSetOldWay() throws Exception {
        // ----- Test setting the flag to true -----
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.writeEnumSetOldWay(true);

        // The method must return the same builder instance (fluent API)
        assertSame("writeEnumSetOldWay should return the same builder instance", builder, returned);

        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, verify the 'enumSetWrittenOldWay' flag is true
        Field enumSetFlag = options.getClass().getDeclaredField("enumSetWrittenOldWay");
        enumSetFlag.setAccessible(true);
        assertTrue("enumSetWrittenOldWay should be true after writeEnumSetOldWay(true)",
                (Boolean) enumSetFlag.get(options));

        // ----- Test setting the flag to false -----
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        builder2.writeEnumSetOldWay(false);
        Object options2 = optionsField.get(builder2);
        Boolean flagValue = (Boolean) enumSetFlag.get(options2);
        assertFalse("enumSetWrittenOldWay should be false after writeEnumSetOldWay(false)",
                flagValue);
    }
}
