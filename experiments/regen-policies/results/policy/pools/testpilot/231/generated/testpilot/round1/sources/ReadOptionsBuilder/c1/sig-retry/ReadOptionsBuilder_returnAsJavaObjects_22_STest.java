package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptionsBuilder;
import com.cedarsoftware.util.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_STest {

    @Test
    public void testReturnAsJavaObjects() {
        // By default the builder should produce options that do NOT return Java objects
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("Default should not return Java objects", defaultOptions.isReturnAsJavaObjects());

        // After invoking returnAsJavaObjects() the built options must reflect the change
        ReadOptions javaObjectOptions = new ReadOptionsBuilder()
                                            .returnAsJavaObjects()
                                            .build();
        assertTrue("returnAsJavaObjects() must enable Java object return mode",
                   javaObjectOptions.isReturnAsJavaObjects());
    }
}
