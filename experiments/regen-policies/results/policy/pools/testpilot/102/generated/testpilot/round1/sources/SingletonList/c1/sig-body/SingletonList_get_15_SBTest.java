package com.cedarsoftware.io.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

public class SingletonList_get_15_SBTest {

    @Test
    public void testGet() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create an empty SingletonList instance via reflection (no‑arg ctor)
        // --------------------------------------------------------------------
        Constructor<SingletonList> ctor = SingletonList.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        SingletonList<Object> list = ctor.newInstance();

        // --------------------------------------------------------------
        // 2. Inject a real element into the private 'element' field.
        // --------------------------------------------------------------
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        String expected = "hello";
        elementField.set(list, expected);

        // --------------------------------------------------------------
        // 3. Verify that get(0) returns the injected element.
        // --------------------------------------------------------------
        assertEquals("get(0) should return the stored element", expected, list.get(0));

        // --------------------------------------------------------------
        // 4. Verify that any index other than 0 throws IndexOutOfBoundsException.
        // --------------------------------------------------------------
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // --------------------------------------------------------------
        // 5. Reset the element to the sentinel UNINITIALIZED value and
        //    confirm that get(0) now throws IndexOutOfBoundsException.
        // --------------------------------------------------------------
        Field uninitField = SingletonList.class.getDeclaredField("UNINITIALIZED");
        uninitField.setAccessible(true);
        Object uninitialized = uninitField.get(null);
        elementField.set(list, uninitialized);

        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException when element is UNINITIALIZED");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
