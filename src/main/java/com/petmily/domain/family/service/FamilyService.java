package com.petmily.domain.family.service;

import com.petmily.domain.family.dto.FamilyMemberResponse;
import java.util.List;

public interface FamilyService {
    Long getFamilyId(Long memberId);
    boolean isFamilyMember(Long familyId, Long memberId);
    List<Long> getFamilyMemberIds(Long familyId);
    FamilyMemberResponse getFamilyMemberOrThrow(Long familyId, Long memberId);

    default void validateFamilyMember(Long familyId, Long memberId) {
        getFamilyMemberOrThrow(familyId, memberId);
    }
}
