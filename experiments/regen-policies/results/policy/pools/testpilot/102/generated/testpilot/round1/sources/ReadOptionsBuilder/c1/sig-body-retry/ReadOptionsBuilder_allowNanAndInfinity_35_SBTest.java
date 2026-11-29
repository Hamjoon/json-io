package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_35_SBTest {

    @Test
    public void testAllowNanAndInfinity() {
        // Verify that the builder returns itself (fluent API)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.allowNanAndInfinity(true);
        assertSame("allowNanAndInfinity should return the same builder instance", builder, returned);

        // When set to true, the built options must reflect that value
        ReadOptions optionsTrue = builder.allowNanAndInfinity(true).build();
        assertTrue("allowNanAndInfinity(true) should result in options.isAllowNanAndInfinity() == true",
                optionsTrue.isAllowNanAndInfinity());

        // When set to false, the built options must reflect that value
        ReadOptions optionsFalse = builder.allowNanAndInfinity(false).build();
        assertFalse("allowNanAndInfinity(false) should result in options.isAllowNanAndInfinity() == false",
                optionsFalse.isAllowNanAndInfinity());
    }
}
