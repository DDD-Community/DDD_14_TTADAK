package com.ttadak.member.infrastructure;

import com.ttadak.member.domain.Consent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsentRepository extends JpaRepository<Consent, Long> {

}
