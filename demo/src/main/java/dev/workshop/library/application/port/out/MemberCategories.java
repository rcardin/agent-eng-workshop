package dev.workshop.library.application.port.out;

import dev.workshop.library.domain.MemberCategory;
import dev.workshop.library.domain.MemberId;

public interface MemberCategories {

  MemberCategory categoryOf(MemberId memberId);
}
