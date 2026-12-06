package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_skipNullFields_25_SBDTest {

    @Test
    public void testSkipNullFields() throws Exception {
        // ----- case 1: skipNullFields set to true -----
        WriteOptionsBuilder builderTrue = WriteOptionsBuilder.builder();
        builderTrue.skipNullFields(true);
        WriteOptions optionsTrue = builderTrue.build();

        Field fTrue = optionsTrue.getClass().getDeclaredField("skipNullFields");
        fTrue.setAccessible(true);
        boolean valueTrue = (boolean) fTrue.get(optionsTrue);
        assertTrue("skipNullFields should be true when set to true", valueTrue);

        // ----- case 2: skipNullFields set to false -----
        WriteOptionsBuilder builderFalse = WriteOptionsBuilder.builder();
        builderFalse.skipNullFields(false);
        WriteOptions optionsFalse = builderFalse.build();

        Field fFalse = optionsFalse.getClass().getDeclaredField("skipNullFields");
        fFalse.setAccessible(true);
        boolean valueFalse = (boolean) fFalse.get(optionsFalse);
        assertFalse("skipNullFields should be false when set to false", valueFalse);
    }
}
