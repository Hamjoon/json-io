package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_11_SDTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a mock AccessorFactory to be registered permanently
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myTestFactory";

        // ----- act -----------------------------------------------------------
        // register the mock factory
        WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, mockFactory);

        // build a fresh WriteOptions instance – it should contain the permanent factory
        WriteOptions options = WriteOptionsBuilder.builder().build();

        // ----- assert ---------------------------------------------------------
        assertNotNull("WriteOptions should not be null", options);
        // the accessor‑factory map must contain the entry we added
        assertThat("Accessor factories map should contain the registered name",
                options.getAccessorFactories(), hasKey(factoryName));
        // the stored factory must be the same instance we supplied
        assertSame("Stored factory must be the same instance that was registered",
                mockFactory, options.getAccessorFactories().get(factoryName));

        // ----- cleanup --------------------------------------------------------
        // remove the test entry from the static permanent map so it does not affect other tests
        Field permanentField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ACCESSOR_FACTORIES");
        permanentField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> permanentMap = (Map<String, AccessorFactory>) permanentField.get(null);
        permanentMap.remove(factoryName);
    }
}
