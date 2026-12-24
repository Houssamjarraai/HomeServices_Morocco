package com.example.myapplication;

import org.junit.Test;
import static org.junit.Assert.*;

import com.example.myapplication.utils.PasswordUtils;

public class ExampleUnitTest {
    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }

    @Test
    public void passwordHashing_isSecure() {
        String rawPass = "admin123";
        String hash1 = PasswordUtils.hashPassword(rawPass);
        String hash2 = PasswordUtils.hashPassword(rawPass);

        assertNotNull(hash1);
        assertFalse(hash1.isEmpty());
        assertEquals(hash1, hash2);
        assertTrue(PasswordUtils.verifyPassword(rawPass, hash1));
        assertFalse(PasswordUtils.verifyPassword("wrongpass", hash1));
    }
}
