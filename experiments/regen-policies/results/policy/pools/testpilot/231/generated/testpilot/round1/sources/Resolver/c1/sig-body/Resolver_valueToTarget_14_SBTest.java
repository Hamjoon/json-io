package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class Resolver_valueToTarget_14_SBTest {

    @Test
    public void testValueToTarget() throws Exception {
        // -------------------------------------------------
        // 1) When JsonObject.getType() returns null the method should return false
        //    and must not call setFinishedTarget on the JsonObject.
        // -------------------------------------------------
        JsonObject jsonNull = Mockito.mock(JsonObject.class);
        Mockito.when(jsonNull.getType()).thenReturn(null);

        Resolver resolver = new Resolver();

        boolean resultWhenNull = resolver.valueToTarget(jsonNull);
        assertFalse("Expected false when JsonObject type is null", resultWhenNull);
        Mockito.verify(jsonNull, Mockito.never())
               .setFinishedTarget(Mockito.any(), Mockito.anyBoolean());

        // -------------------------------------------------
        // 2) When a simple type conversion is supported the method should:
        //    - call the converter,
        //    - set the finished target on the JsonObject,
        //    - and return true.
        // -------------------------------------------------
        JsonObject json = Mockito.mock(JsonObject.class);
        Mockito.when(json.getType()).thenReturn("java.lang.String");
        Mockito.when(json.getRawType()).thenReturn(String.class);

        // Mock the internal converter used by Resolver
        JsonReader.Converter mockConverter = Mockito.mock(JsonReader.Converter.class);
        Mockito.when(mockConverter.isSimpleTypeConversionSupported(String.class, String.class))
               .thenReturn(true);
        Mockito.when(mockConverter.convert(json, String.class))
               .thenReturn("converted-value");

        // Inject the mock converter into the Resolver instance via reflection
        Field converterField = Resolver.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(resolver, mockConverter);

        // Execute the method under test
        boolean resultWhenSupported = resolver.valueToTarget(json);
        assertTrue("Expected true when simple type conversion is supported", resultWhenSupported);

        // Verify that the JsonObject received the converted value
        Mockito.verify(json).setFinishedTarget("converted-value", true);
    }
}
