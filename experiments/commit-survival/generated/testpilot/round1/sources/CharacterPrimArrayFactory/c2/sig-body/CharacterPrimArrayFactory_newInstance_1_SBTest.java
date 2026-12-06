package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Tests for {@link CharacterPrimArrayFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class CharacterPrimArrayFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        Resolver resolver = Mockito.mock(Resolver.class); // not used by the method

        // ---------- Scenario 1: items == null ----------
        JsonObject nullObj = Mockito.mock(JsonObject.class);
        Mockito.when(nullObj.getJsonArray()).thenReturn(null);
        // capture setTarget argument
        AtomicReference<Object> nullTarget = new AtomicReference<>();
        Mockito.doAnswer(invocation -> {
            nullTarget.set(invocation.getArgument(0));
            return null;
        }).when(nullObj).setTarget(Mockito.any());
        Mockito.when(nullObj.getTarget()).thenAnswer(invocation -> nullTarget.get());

        char[] resultNull = factory.newInstance(char[].class, nullObj, resolver);
        assertNull("Result should be null when JsonObject contains null array", resultNull);
        assertNull("Target should be set to null", nullTarget.get());

        // ---------- Scenario 2: empty array ----------
        JsonObject emptyObj = Mockito.mock(JsonObject.class);
        Mockito.when(emptyObj.getJsonArray()).thenReturn(new Object[0]);
        AtomicReference<Object> emptyTarget = new AtomicReference<>();
        Mockito.doAnswer(invocation -> {
            emptyTarget.set(invocation.getArgument(0));
            return null;
        }).when(emptyObj).setTarget(Mockito.any());
        Mockito.when(emptyObj.getTarget()).thenAnswer(invocation -> emptyTarget.get());

        char[] resultEmpty = factory.newInstance(char[].class, emptyObj, resolver);
        assertNotNull("Result should not be null for empty array", resultEmpty);
        assertEquals("Result length should be 0 for empty array", 0, resultEmpty.length);
        assertThat("Target should be a char[0] array", emptyTarget.get(), Matchers.instanceOf(char[].class));
        assertEquals(0, ((char[]) emptyTarget.get()).length);

        // ---------- Scenario 3: single string ----------
        JsonObject singleObj = Mockito.mock(JsonObject.class);
        Mockito.when(singleObj.getJsonArray()).thenReturn(new Object[]{"hello"});
        AtomicReference<Object> singleTarget = new AtomicReference<>();
        Mockito.doAnswer(invocation -> {
            singleTarget.set(invocation.getArgument(0));
            return null;
        }).when(singleObj).setTarget(Mockito.any());
        Mockito.when(singleObj.getTarget()).thenAnswer(invocation -> singleTarget.get());

        char[] resultSingle = factory.newInstance(char[].class, singleObj, resolver);
        assertArrayEquals("Result should match characters of the string", new char[]{'h','e','l','l','o'}, resultSingle);
        assertArrayEquals("Target should be the same char[]", new char[]{'h','e','l','l','o'}, (char[]) singleTarget.get());

        // ---------- Scenario 4: multiple items (error case) ----------
        JsonObject multiObj = Mockito.mock(JsonObject.class);
        Mockito.when(multiObj.getJsonArray()).thenReturn(new Object[]{"a", "b"});
        Mockito.when(multiObj.getLine()).thenReturn(10);
        Mockito.when(multiObj.getCol()).thenReturn(20);

        try {
            factory.newInstance(char[].class, multiObj, resolver);
            fail("Expected JsonIoException due to multiple items in array");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(),
                    Matchers.containsString("char[] should only have one String in the [], found 2, line 10, col 20"));
        }
    }
}
