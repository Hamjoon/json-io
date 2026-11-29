package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_loadResourceAsString_24_SBTest {

    @Test
    public void testLoadResourceAsString() {
        // Load a well‑known resource that is always present on the classpath.
        String content = MetaUtils.loadResourceAsString("META-INF/MANIFEST.MF");
        assertNotNull("The loaded content should not be null", content);
        assertTrue("The loaded content should contain the Manifest-Version header",
                content.contains("Manifest-Version"));
    }
}
