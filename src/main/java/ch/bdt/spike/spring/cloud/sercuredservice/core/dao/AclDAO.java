package ch.bdt.spike.spring.cloud.sercuredservice.core.dao;

import ch.bdt.spike.spring.cloud.sercuredservice.core.model.acl.AclObjectIdentity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.security.acls.domain.BasePermission;

import java.util.Collection;
import java.util.List;

public interface AclDAO extends Repository<AclObjectIdentity, Long> {
    default List<Long> findAllReadableIds(String username) {
        return findAuthorizedObjectIds(username, List.of(), BasePermission.READ.getMask());
    }

    @Query("""
                select o.objectIdIdentity, ac.className from AclObjectIdentity o
                join o.entries e
                join e.sid s
                join o.aclClass ac
                where ((s.sid = :username and s.principal = true)
                    or (s.sid in :roles and s.principal = false))
                  and function('bitand', e.mask, :mask) <> 0
                  and e.granting = true
                ORDER BY ac.className, o.objectIdIdentity asc
            """)
    List<Object> findAuthorizedObjectIdsAndClassName(@Param("username") String username,
                                                     @Param("roles") Collection<String> roles,
                                                     @Param("mask") int mask);

    @Query("""
                select o.objectIdIdentity
                from AclObjectIdentity o
                join o.entries e
                join e.sid s
                where ((s.sid = :username and s.principal = true)
                    or (s.sid in :roles and s.principal = false))
                  and function('bitand', e.mask, :mask) <> 0
                  and e.granting = true
            """)
    List<Long> findAuthorizedObjectIds(@Param("username") String username,
                                       @Param("roles") Collection<String> roles,
                                       @Param("mask") int mask);


    @Query(value = """
                        WITH RECURSIVE
                        	ACL_HIERARCHY (ID) AS (
                        		SELECT
                        			AOI.ID
                        		FROM
                        			ACL_OBJECT_IDENTITY AOI
                        			JOIN ACL_ENTRY AE ON AOI.ID = AE.ACL_OBJECT_IDENTITY
                        			JOIN ACL_SID SID ON AE.SID = SID.ID
                        		WHERE
                        			(
                        				(
                        					SID.SID =:username
                        					AND SID.PRINCIPAL = TRUE
                        				)
                        				OR (
                        					SID.SID IN (:roles)
                        					AND SID.PRINCIPAL = FALSE
                        				)
                        			)
                        			AND AE.GRANTING = TRUE
                        			AND (AE.MASK &:mask) <> 0
                        		UNION ALL
                        		SELECT
                        			CHILD.ID
                        		FROM
                        			ACL_OBJECT_IDENTITY CHILD
                        			JOIN ACL_HIERARCHY H ON CHILD.PARENT_OBJECT = H.ID
                        	)
                        SELECT
                        	AOI.OBJECT_ID_IDENTITY
                        FROM
                        	ACL_HIERARCHY H
                        	JOIN ACL_OBJECT_IDENTITY AOI ON AOI.ID = H.ID;
            """, nativeQuery = true)
    List<Long> findAuthorizedObjectIdsRecursive(@Param("username") String username,
                                                @Param("roles") Collection<String> roles,
                                                @Param("mask") int mask);

    @Query(value = """
            WITH RECURSIVE
            	ACL_HIERARCHY (ID) AS (
            		SELECT
            			AOI.ID
            		FROM
            			ACL_OBJECT_IDENTITY AOI
            			JOIN ACL_ENTRY AE ON AOI.ID = AE.ACL_OBJECT_IDENTITY
            			JOIN ACL_SID SID ON AE.SID = SID.ID
            		WHERE
            			(
            				(
            					SID.SID =:username
            					AND SID.PRINCIPAL = TRUE
            				)
            				OR (
            					SID.SID IN (:roles)
            					AND SID.PRINCIPAL = FALSE
            				)
            			)
            			AND AE.GRANTING = TRUE
            			AND (AE.MASK &:mask) <> 0
            		UNION ALL
            		SELECT
            			CHILD.ID
            		FROM
            			ACL_OBJECT_IDENTITY CHILD
            			JOIN ACL_HIERARCHY H ON CHILD.PARENT_OBJECT = H.ID
            	)
            SELECT
            	AOI.OBJECT_ID_IDENTITY,
            	AC."class"
            FROM
            	ACL_HIERARCHY H
            	JOIN ACL_OBJECT_IDENTITY AOI ON AOI.ID = H.ID
            	JOIN ACL_CLASS AC ON AC.ID = AOI.OBJECT_ID_CLASS;
            """, nativeQuery = true)
    List<Object> findAuthorizedObjectIdsAndClassNameRecursive(@Param("username") String username,
                                                              @Param("roles") Collection<String> roles,
                                                              @Param("mask") int mask);

    @Query(value = """
            WITH RECURSIVE
            	ACL_HIERARCHY (ID) AS (
            		SELECT
            			AOI.ID
            		FROM
            			ACL_OBJECT_IDENTITY AOI
            			JOIN ACL_ENTRY AE ON AOI.ID = AE.ACL_OBJECT_IDENTITY
            			JOIN ACL_SID SID ON AE.SID = SID.ID
            		WHERE
            			(
            				(
            					SID.SID =:username
            					AND SID.PRINCIPAL = TRUE
            				)
            				OR (
            					SID.SID IN (:roles)
            					AND SID.PRINCIPAL = FALSE
            				)
            			)
            			AND AE.GRANTING = TRUE
            			AND (AE.MASK &:mask) <> 0
            		UNION ALL
            		SELECT
            			CHILD.ID
            		FROM
            			ACL_OBJECT_IDENTITY CHILD
            			JOIN ACL_HIERARCHY H ON CHILD.PARENT_OBJECT = H.ID
            	)
            SELECT
            	AOI.OBJECT_ID_IDENTITY
            FROM
            	ACL_HIERARCHY H
            	JOIN ACL_OBJECT_IDENTITY AOI ON AOI.ID = H.ID
                JOIN ACL_CLASS AC ON AC.ID = AOI.OBJECT_ID_CLASS
            WHERE AC.CLASS = :className;
            """, nativeQuery = true)
    List<Long> findAuthorizedObjectIdsRecursiveForType(@Param("username") String username,
                                                       @Param("roles") Collection<String> roles,
                                                       @Param("mask") int mask,
                                                       @Param("className") String className);


}
