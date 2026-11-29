package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class Accessor_isPublic_12_SDTest {

    // Simple class with fields of different visibility to exercise Accessor#isPublic()
    private static class Sample {
        public int pubField;
        private int privField;
    }

    @Test
    public void testIsPublic() {
        // Obtain Accessor for the public field
        Accessor publicAccessor = MetaUtils.getAccessor(Sample.class, "pubField");
        assertNotNull("Accessor for public field should not be null", publicAccessor);
        assertTrue("public field accessor should report isPublic() == true", publicAccessor.isPublic());

        // Obtain Accessor for the private field
        Accessor privateAccessor = MetaUtils.getAccessor(Sample.class, "privField");
        assertNotNull("Accessor for private field should not be null", privateAccessor);
        assertFalse("private field accessor should report isPublic() == false", privateAccessor.isPublic());
    }
}
