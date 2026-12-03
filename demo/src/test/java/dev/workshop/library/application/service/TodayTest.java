package dev.workshop.library.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class TodayTest {

  @AfterEach
  void tearDown() {
    Today.reset();
  }

  @Test
  void testFixed() {
    Today.fix(LocalDate.of(2030, 3, 4));

    assertThat(Today.get()).isEqualTo(LocalDate.of(2030, 3, 4));
  }

  @Test
  void testNotFixed() {
    Today.fix(LocalDate.of(2030, 3, 4));
    Today.reset();

    assertThat(Today.get()).isBetween(LocalDate.now().minusDays(1), LocalDate.now());
  }
}
