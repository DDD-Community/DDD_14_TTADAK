package com.ttadak.section.infrastructure;

import com.ttadak.section.domain.Sentence;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SentenceRepository extends JpaRepository<Sentence, Long> {

}
