package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_isTrue_1_STest {

    @Test
    public void testIsTrue() {
        // Positive cases – should be interpreted as true
        assertTrue("Boolean.TRUE should be true", ArgumentHelper.isTrue(Boolean.TRUE));
        assertTrue("\"true\" (lowercase) should be true", ArgumentHelper.isTrue("true"));
        assertTrue("\"TRUE\" (uppercase) should be true", ArgumentHelper.isTrue("TRUE"));

        // Negative cases – should be interpreted as false
        assertFalse("Boolean.FALSE should be false", ArgumentHelper.isTrue(Boolean.FALSE));
        assertFalse("\"false\" should be false", ArgumentHelper.isTrue("false"));
        assertFalse("\"FALSE\" should be false", ArgumentHelper.isTrue("FALSE"));
        assertFalse("\"yes\" should be false", ArgumentHelper.isTrue("yes"));
        assertFalse("\"YES\" should be false", ArgumentHelper.isTrue("YES"));
        assertFalse("\"on\" should be false", ArgumentHelper.isTrue("on"));
        assertFalse("\"ON\" should be false", ArgumentHelper.isTrue("ON"));
        assertFalse("\"no\" should be false", ArgumentHelper.isTrue("no"));
        assertFalse("\"NO\" should be false", ArgumentHelper.isTrue("NO"));
        assertFalse("\"off\" should be false", ArgumentHelper.isTrue("off"));
        assertFalse("\"OFF\" should be false", ArgumentHelper.isTrue("OFF"));
        assertFalse("null should be false", ArgumentHelper.isTrue(null));
        assertFalse("empty string should be false", ArgumentHelper.isTrue(""));
    }
}
