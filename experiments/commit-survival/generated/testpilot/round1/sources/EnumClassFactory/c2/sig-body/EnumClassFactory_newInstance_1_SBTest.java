package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import java.util.Optional;

/**
 * Tests for {@link EnumClassFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class EnumClassFactory_newInstance_1_SBTest {

    // Simple enum used for the tests
    private enum TestEnum { ONE, TWO }

    /**
     * Verifies the different execution paths of EnumClassFactory#newInstance:
     * <ul>
     *   <li>Enum name supplied via getEnumName()</li>
     *   <li>Enum value supplied via JsonObject.getValue() as a String</li>
     *   <li>Non‑enum target class causes JsonIoException</li>
     *   <li>Non‑String value for an enum also causes JsonIoException</li>
     * </ul>
     */
    @Test
    public void testNewInstance() {
        // -----------------------------------------------------------------
        // 1. Enum name supplied (via overridden getEnumName)
        // -----------------------------------------------------------------
        EnumClassFactory nameFactory = new EnumClassFactory() {
            @Override
            protected String getEnumName(JsonObject jObj) {
                return "ONE";
            }
        };
        JsonObject nameObj = Mockito.mock(JsonObject.class);
        // setFinishedTarget should simply return the object we pass to it
        Mockito.when(nameObj.setFinishedTarget(Mockito.any(), Mockito.anyBoolean()))
               .thenAnswer(invocation -> invocation.getArgument(0));
        // value is irrelevant for this branch
        Mockito.when(nameObj.getValue()).thenReturn(null);

        Object resultName = nameFactory.newInstance(TestEnum.class, nameObj, Mockito.mock(Resolver.class));
        assertThat(resultName, is(TestEnum.ONE));

        // -----------------------------------------------------------------
        // 2. Enum value supplied as a String (getEnumName returns null)
        // -----------------------------------------------------------------
        EnumClassFactory valueFactory = new EnumClassFactory() {
            @Override
            protected String getEnumName(JsonObject jObj) {
                return null; // force the code to look at the value
            }
        };
        JsonObject valueObj = Mockito.mock(JsonObject.class);
        Mockito.when(valueObj.getValue()).thenReturn("TWO");
        Mockito.when(valueObj.setFinishedTarget(Mockito.any(), Mockito.anyBoolean()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        Object resultValue = valueFactory.newInstance(TestEnum.class, valueObj, Mockito.mock(Resolver.class));
        assertThat(resultValue, is(TestEnum.TWO));

        // -----------------------------------------------------------------
        // 3. Non‑enum class should throw JsonIoException
        // -----------------------------------------------------------------
        EnumClassFactory nonEnumFactory = new EnumClassFactory() {
            @Override
            protected String getEnumName(JsonObject jObj) {
                return null;
            }
        };
        JsonObject nonEnumObj = Mockito.mock(JsonObject.class);
        Mockito.when(nonEnumObj.getValue()).thenReturn("anything");
        // setFinishedTarget will never be called, but we stub it anyway
        Mockito.when(nonEnumObj.setFinishedTarget(Mockito.any(), Mockito.anyBoolean()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        try {
            nonEnumFactory.newInstance(String.class, nonEnumObj, Mockito.mock(Resolver.class));
            fail("Expected JsonIoException for non‑enum target class");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("Unable to load enum"));
        }

        // -----------------------------------------------------------------
        // 4. Enum with non‑String value should also throw JsonIoException
        // -----------------------------------------------------------------
        EnumClassFactory badValueFactory = new EnumClassFactory() {
            @Override
            protected String getEnumName(JsonObject jObj) {
                return null;
            }
        };
        JsonObject badValueObj = Mockito.mock(JsonObject.class);
        Mockito.when(badValueObj.getValue()).thenReturn(123); // not a String
        Mockito.when(badValueObj.setFinishedTarget(Mockito.any(), Mockito.anyBoolean()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        try {
            badValueFactory.newInstance(TestEnum.class, badValueObj, Mockito.mock(Resolver.class));
            fail("Expected JsonIoException for non‑String enum value");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("Unable to instantiate enum"));
        }
    }
}
