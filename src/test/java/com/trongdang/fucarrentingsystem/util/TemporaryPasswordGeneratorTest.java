package com.trongdang.fucarrentingsystem.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TemporaryPasswordGeneratorTest {
    @Test
    void generatesReadablePasswordsOfFixedLength() {
        String password = TemporaryPasswordGenerator.generate();

        assertThat(password).hasSize(TemporaryPasswordGenerator.LENGTH).matches("[A-Za-z2-9]+").doesNotContainPattern("[0O1lI]");
    }

    @Test
    void passwordsAreNotRepeated() {
        Set<String> passwords = new HashSet<>();
        for (int i = 0; i < 1_000; i++) {
            passwords.add(TemporaryPasswordGenerator.generate());
        }
        assertThat(passwords).hasSize(1_000);
    }
}
