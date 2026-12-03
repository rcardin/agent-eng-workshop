package dev.workshop.library;

import dev.workshop.library.adapter.in.cli.LibraryCli;
import dev.workshop.library.adapter.out.memory.InMemoryLoanRepository;
import dev.workshop.library.application.service.LoanService;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public final class Main {

  private Main() {}

  public static void main(String[] args) {
    LoanService service = new LoanService(new InMemoryLoanRepository());
    LibraryCli cli = new LibraryCli(service, service, service, service);
    PrintStream out = System.out;
    try (Scanner in = new Scanner(System.in, StandardCharsets.UTF_8)) {
      while (in.hasNextLine()) {
        out.println(cli.handle(in.nextLine()));
      }
    }
  }
}
