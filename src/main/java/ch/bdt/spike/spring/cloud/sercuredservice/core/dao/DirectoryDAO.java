package ch.bdt.spike.spring.cloud.sercuredservice.core.dao;

import ch.bdt.spike.spring.cloud.sercuredservice.core.model.fs.Directory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DirectoryDAO extends JpaRepository<Directory, Long> {
}
