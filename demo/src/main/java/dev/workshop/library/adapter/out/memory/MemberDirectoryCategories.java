package dev.workshop.library.adapter.out.memory;

import dev.workshop.library.application.port.out.MemberCategories;
import dev.workshop.library.domain.MemberCategory;
import dev.workshop.library.domain.MemberId;

/** Reads member categories from the legacy {@link MemberDirectory}, so that all features agree. */
public class MemberDirectoryCategories implements MemberCategories {

  @Override
  public MemberCategory categoryOf(MemberId memberId) {
    return MemberCategory.valueOf(MemberDirectory.categoryOf(memberId.value()));
  }
}
