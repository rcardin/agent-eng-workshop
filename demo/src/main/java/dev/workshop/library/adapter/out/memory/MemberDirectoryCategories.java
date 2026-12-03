package dev.workshop.library.adapter.out.memory;

import dev.workshop.library.application.port.out.MemberCategories;
import dev.workshop.library.domain.MemberId;

public class MemberDirectoryCategories implements MemberCategories {

  @Override
  public boolean isStaff(MemberId memberId) {
    return "STAFF".equals(MemberDirectory.categoryOf(memberId.value()));
  }
}
