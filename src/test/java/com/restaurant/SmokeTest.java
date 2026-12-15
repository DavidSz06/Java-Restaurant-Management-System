package com.restaurant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class SmokeTest {

    @Test
    void mainClassExists() {
        assertNotNull(new Main());
    }
}
