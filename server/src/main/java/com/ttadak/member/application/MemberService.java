package com.ttadak.member.application;

import com.ttadak.member.domain.Member;
import com.ttadak.member.implement.MemberReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class MemberService {

    private final MemberReader memberReader;

    public Member findProfile(Long memberId) {
        return memberReader.find(memberId);
    }

}
