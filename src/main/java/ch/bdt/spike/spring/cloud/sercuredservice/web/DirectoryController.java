package ch.bdt.spike.spring.cloud.sercuredservice.web;

import ch.bdt.spike.spring.cloud.sercuredservice.core.dao.DirectoryDAO;
import ch.bdt.spike.spring.cloud.sercuredservice.core.model.fs.Directory;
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
@RequestMapping("/api/dir")
@Slf4j
public class DirectoryController {
    @Resource
    private DirectoryDAO directoryDAO;

    @GetMapping("/all")
    public List<Directory> getAll() {
        return directoryDAO.findAll();
    }

    @GetMapping("/allFromAcl")
    @PostFilter("hasPermission(filterObject, 'read')")
    public List<Directory> getAllFromAcl() {
        return directoryDAO.findAll();
    }

    @GetMapping("/get/{id}")
    public Directory get(@PathVariable Long id) {
        return directoryDAO.findById(id).orElse(null);
    }

    @GetMapping("/getpost/{id}")
    @PostAuthorize("hasPermission(returnObject, 'read')")
    public Directory getPost(@PathVariable Long id) {
        return directoryDAO.findById(id).orElse(null);
    }

    @GetMapping("/getpre/{id}")
    @PreAuthorize("hasPermission(#id, 'ch.bdt.spike.spring.cloud.sercuredservice.core.model.fs.Directory', 'read')")
    public Directory getPre(@PathVariable Long id) {
        return directoryDAO.findById(id).orElse(null);
    }


}
