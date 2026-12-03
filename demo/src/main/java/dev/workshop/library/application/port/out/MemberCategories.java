package dev.workshop.library.application.port.out;

import dev.workshop.library.domain.MemberId;

public interface MemberCategories {

  boolean isStaff(MemberId memberId);
}
