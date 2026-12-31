package com.petmily.domain.family.service;

import java.util.List;

public interface FamilyService {
    Long getFamilyId(Long memberId);
    boolean isFamilyMember(Long familyId, Long memberId);
    List<Long> getFamilyMemberIds(Long familyId);
    void validateFamilyMember(Long familyId, Long memberId);
}
