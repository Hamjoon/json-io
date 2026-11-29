package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.RecordFactory;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class RecordFactory_isObjectFinal_2_SBTest {

    @Test
    public void testIsObjectFinal() {
        RecordFactory factory = new RecordFactory();
        boolean result = factory.isObjectFinal();
        assertTrue("RecordFactory.isObjectFinal() should return true", result);
    }
}
