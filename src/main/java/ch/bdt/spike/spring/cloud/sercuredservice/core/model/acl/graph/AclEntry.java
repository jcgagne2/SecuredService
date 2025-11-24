package ch.bdt.spike.spring.cloud.sercuredservice.core.model.acl.graph;

public record AclEntry(String sid, int mask, boolean granting) {}