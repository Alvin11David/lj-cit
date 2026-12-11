package org.nexus.librarymanagementsystem.common.security.facade;

import org.nexus.librarymanagementsystem.common.security.dto.RegisterRequest;
import org.nexus.librarymanagementsystem.common.security.model.Role;
import org.nexus.librarymanagementsystem.member.dto.MemberRequest;
import org.nexus.librarymanagementsystem.member.dto.MemberResponse;
import org.nexus.librarymanagementsystem.member.facade.MemberFacade;
import org.springframework.stereotype.Service;

@Service
public class AuthFacade {
  private final MemberFacade memberFacade;

  public AuthFacade(
      MemberFacade memberFacade
      ) {

    this.memberFacade = memberFacade;

  }

  public MemberResponse createMember(RegisterRequest registerRequest) {
    MemberRequest memberRequest =
        new MemberRequest(
            registerRequest.username(),
            registerRequest.email(),
            registerRequest.password(),
            Role.MEMBER);

    return memberFacade.create(memberRequest);
  }
}
