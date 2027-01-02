package com.petmily.domain.family.service;

import com.petmily.domain.family.dto.FamilyMemberResponse;
import com.petmily.domain.family.exception.FamilyErrorCode;
import com.petmily.global.exception.BusinessException;
import java.util.List;
import org.springframework.stereotype.Service;

// Replace this bean when the family membership repository is available.
@Service
class PlaceholderFamilyService implements FamilyService {
    private BusinessException pending() {
        return new BusinessException(FamilyErrorCode.MEMBERSHIP_UNAVAILABLE);
    }

    @Override public Long getFamilyId(Long memberId) { throw pending(); }
    @Override public boolean isFamilyMember(Long familyId, Long memberId) { throw pending(); }
    @Override public List<Long> getFamilyMemberIds(Long familyId) { throw pending(); }
    @Override public FamilyMemberResponse getFamilyMemberOrThrow(Long familyId, Long memberId) { throw pending(); }
}
