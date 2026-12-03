package dev.workshop.library.adapter.out.memory;

import java.util.HashMap;
import java.util.Map;

public final class MemberDirectory {

  private static final Map<String, String> CATEGORIES = new HashMap<>();

  private MemberDirectory() {}

  public static void register(String memberId, String category) {
    CATEGORIES.put(memberId, category);
  }

  public static String categoryOf(String memberId) {
    return CATEGORIES.getOrDefault(memberId, "STUDENT");
  }

  public static void clear() {
    CATEGORIES.clear();
  }
}
