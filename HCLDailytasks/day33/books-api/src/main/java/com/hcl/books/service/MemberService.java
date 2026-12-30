package com.hcl.books.service;

import com.hcl.books.dto.MemberRequest;
import com.hcl.books.dto.MemberResponse;
import com.hcl.books.entity.Member;
import com.hcl.books.exception.DuplicateResourceException;
import com.hcl.books.exception.ResourceNotFoundException;
import com.hcl.books.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional
    public MemberResponse create(MemberRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("A member with email " + request.email() + " already exists");
        }
        Member saved = memberRepository.save(new Member(request.name(), request.email()));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public MemberResponse findById(Long id) {
        return toResponse(memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id " + id)));
    }

    private MemberResponse toResponse(Member m) {
        return new MemberResponse(m.getId(), m.getName(), m.getEmail());
    }
}
