package dev.workshop.library;

import dev.workshop.library.adapter.in.cli.LibraryCli;
import dev.workshop.library.adapter.out.memory.InMemoryLoanRepository;
import dev.workshop.library.application.service.LoanService;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Scanner;

/** Composition root: the only class that knows all the adapters. */
public final class Main {

  private Main() {}

  public static void main(String[] args) {
    LoanService service = new LoanService(new InMemoryLoanRepository(), Clock.systemDefaultZone());
    LibraryCli cli = new LibraryCli(service, service);
    PrintStream out = System.out;
    try (Scanner in = new Scanner(System.in, StandardCharsets.UTF_8)) {
      while (in.hasNextLine()) {
        out.println(cli.handle(in.nextLine()));
      }
    }
  }
}
