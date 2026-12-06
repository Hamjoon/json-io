package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_43_SBTest {

    @Test
    public void testSetFalseCharacter() {
        // Create a new builder and set a false character
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setFalseCharacter('N');

        // Verify that the character was stored correctly
        ReadOptions opts = builder.build();
        assertEquals(Character.valueOf('N'), opts.converterOptions.falseChar);

        // Chain another call and verify the new value overwrites the previous one
        builder.setFalseCharacter('Y');
        opts = builder.build();
        assertEquals(Character.valueOf('Y'), opts.converterOptions.falseChar);

        // Set the false character to null and verify the field becomes null
        builder.setFalseCharacter(null);
        opts = builder.build();
        assertNull(opts.converterOptions.falseChar);

        // Finally, set a new non‑null character after null and verify it is applied
        builder.setFalseCharacter('Z');
        opts = builder.build();
        assertEquals(Character.valueOf('Z'), opts.converterOptions.falseChar);
    }
}
