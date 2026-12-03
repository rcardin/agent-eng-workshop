package dev.workshop.library.application.service;

import java.time.LocalDate;

public final class Today {

  private static LocalDate fixed;

  private Today() {}

  public static LocalDate get() {
    return fixed != null ? fixed : LocalDate.now();
  }

  public static void fix(LocalDate date) {
    fixed = date;
  }

  public static void reset() {
    fixed = null;
  }
}
