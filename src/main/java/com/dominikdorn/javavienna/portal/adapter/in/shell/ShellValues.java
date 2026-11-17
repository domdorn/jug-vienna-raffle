package com.dominikdorn.javavienna.portal.adapter.in.shell;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Helper for shell command text arguments. A value of the form {@code @path} is read from that file
 * (UTF-8), so multi-line, quote-containing text (talk abstracts, speaker bios) can be passed without
 * fighting shell quoting or the single-line interactive reader. Any other value is returned as-is.
 */
final class ShellValues {

  private ShellValues() {}

  static String resolve(String value) {
    if (value == null || !value.startsWith("@")) {
      return value;
    }
    Path path = Path.of(value.substring(1));
    try {
      return Files.readString(path, StandardCharsets.UTF_8).strip();
    } catch (IOException e) {
      throw new UncheckedIOException("Could not read value from file: " + path, e);
    }
  }
}
