package com.petmily.domain.family.service;

import java.util.List;
import org.springframework.stereotype.Service;

// Replace this bean when the family membership repository is available.
@Service
class PlaceholderFamilyService implements FamilyService {
    private UnsupportedOperationException pending() {
        return new UnsupportedOperationException("Family membership is not implemented yet");
    }

    @Override public Long getFamilyId(Long memberId) { throw pending(); }
    @Override public boolean isFamilyMember(Long familyId, Long memberId) { throw pending(); }
    @Override public List<Long> getFamilyMemberIds(Long familyId) { throw pending(); }
    @Override public void validateFamilyMember(Long familyId, Long memberId) { throw pending(); }
}
