package ch.bdt.spike.spring.cloud.sercuredservice.core.dao;

import ch.bdt.spike.spring.cloud.sercuredservice.core.model.fs.File;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileDAO extends JpaRepository<File, Long> {
}
