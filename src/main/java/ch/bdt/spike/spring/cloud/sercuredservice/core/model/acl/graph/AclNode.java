package ch.bdt.spike.spring.cloud.sercuredservice.core.model.acl.graph;


import java.util.List;

public record AclNode(Long id, Long parentId, String name, List<AclEntry> entries, boolean entriesInheriting) {
}

