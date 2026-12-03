package dev.workshop.library.adapter.out.memory;

import static org.assertj.core.api.Assertions.assertThat;

import dev.workshop.library.domain.MemberCategory;
import dev.workshop.library.domain.MemberId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class MemberDirectoryCategoriesTest {

  private final MemberDirectoryCategories categories = new MemberDirectoryCategories();

  @AfterEach
  void tearDown() {
    MemberDirectory.clear();
  }

  @Test
  void aRegisteredStaffMemberIsStaff() {
    MemberDirectory.register("bob", "STAFF");

    assertThat(categories.categoryOf(new MemberId("bob"))).isEqualTo(MemberCategory.STAFF);
  }

  @Test
  void anUnknownMemberIsAStudent() {
    assertThat(categories.categoryOf(new MemberId("alice"))).isEqualTo(MemberCategory.STUDENT);
  }
}
