package com.dominikdorn.javavienna.portal.adapter.in.shell;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ShellValuesTest {

  @Test
  void returnsPlainValueUnchanged() {
    assertThat(ShellValues.resolve("hello")).isEqualTo("hello");
    assertThat(ShellValues.resolve(null)).isNull();
  }

  @Test
  void readsMultilineQuotedTextFromAtFile(@TempDir Path dir) throws Exception {
    Path f = dir.resolve("desc.txt");
    Files.writeString(f, "Line one with \"quotes\" and 'apostrophes'.\n\nSecond paragraph.\n");
    String resolved = ShellValues.resolve("@" + f);
    assertThat(resolved)
        .contains("\"quotes\"")
        .contains("'apostrophes'")
        .contains("\n\nSecond paragraph.");
  }
}
