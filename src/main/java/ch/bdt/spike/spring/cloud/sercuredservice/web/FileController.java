package ch.bdt.spike.spring.cloud.sercuredservice.web;

import ch.bdt.spike.spring.cloud.sercuredservice.core.dao.FileDAO;
import ch.bdt.spike.spring.cloud.sercuredservice.core.model.fs.File;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PostFilter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/file")
@Slf4j
public class FileController {
    @Resource
    private FileDAO fileDAO;

    @GetMapping("/all")
    public List<File> getAll() {
        return fileDAO.findAll();
    }

    @GetMapping("/allFromAcl")
    @PostFilter("hasPermission(filterObject, 'read')")
    public List<File> getAllFromAcl() {
        return fileDAO.findAll();
    }

    @GetMapping("/get/{id}")
    public File get(@PathVariable Long id) {
        return fileDAO.findById(id).orElse(null);
    }

    @GetMapping("/getpost/{id}")
    @PostAuthorize("hasPermission(returnObject, 'read')")
    public File getPost(@PathVariable Long id) {
        return fileDAO.findById(id).orElse(null);
    }

    @GetMapping("/getpre/{id}")
    @PreAuthorize("hasPermission(#id, 'ch.bdt.spike.spring.cloud.sercuredservice.core.model.fs.File', 'read')")
    public File getPre(@PathVariable Long id) {
        return fileDAO.findById(id).orElse(null);
    }


}
