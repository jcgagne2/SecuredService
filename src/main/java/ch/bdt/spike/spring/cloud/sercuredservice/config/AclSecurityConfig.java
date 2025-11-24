package ch.bdt.spike.spring.cloud.sercuredservice.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.cache.Cache;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.acls.AclPermissionEvaluator;
import org.springframework.security.acls.domain.AclAuthorizationStrategy;
import org.springframework.security.acls.domain.AclAuthorizationStrategyImpl;
import org.springframework.security.acls.domain.ConsoleAuditLogger;
import org.springframework.security.acls.domain.DefaultPermissionGrantingStrategy;
import org.springframework.security.acls.domain.SidRetrievalStrategyImpl;
import org.springframework.security.acls.domain.SpringCacheBasedAclCache;
import org.springframework.security.acls.jdbc.BasicLookupStrategy;
import org.springframework.security.acls.jdbc.JdbcMutableAclService;
import org.springframework.security.acls.jdbc.LookupStrategy;
import org.springframework.security.acls.model.AclCache;
import org.springframework.security.acls.model.AclService;
import org.springframework.security.acls.model.PermissionGrantingStrategy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import javax.sql.DataSource;

@Configuration
@Slf4j
@Order(0)
public class AclSecurityConfig {

    @Bean
    @Order(0)
    CommandLineRunner aclSecurityRunner(JdbcTemplate jdbcTemplate) {
        return args -> {
            // ACL tables
            log.info("Creating ACL tables");
            ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
            populator.addScript(new ClassPathResource("sql/drop_acl.sql"));
            populator.addScript(new ClassPathResource("createAclSchemaPostgres.sql"));
            populator.execute(jdbcTemplate.getDataSource());

            // SID
            log.info("Creating ACL SID");
            jdbcTemplate.execute("INSERT INTO ACL_SID (PRINCIPAL, SID) VALUES (true, 'admin');");
            jdbcTemplate.execute("INSERT INTO ACL_SID (PRINCIPAL, SID) VALUES (true, 'tutu');");
            jdbcTemplate.execute("INSERT INTO ACL_SID (PRINCIPAL, SID) VALUES (true, 'gaga');");
            jdbcTemplate.execute("INSERT INTO ACL_SID (PRINCIPAL, SID) VALUES (false, 'ROLE_SYSTEM');");
        };
    }

    @Bean
    static MethodSecurityExpressionHandler expressionHandler(AclPermissionEvaluator aclPermissionEvaluator,
                                                             RoleHierarchy roleHierarchy) {
        final DefaultMethodSecurityExpressionHandler expressionHandler = new DefaultMethodSecurityExpressionHandler();
        expressionHandler.setPermissionEvaluator(aclPermissionEvaluator);
        expressionHandler.setRoleHierarchy(roleHierarchy);
        return expressionHandler;
    }

    @Bean
    static AclPermissionEvaluator aclPermissionEvaluator(AclService aclService, RoleHierarchy roleHierarchy) {
        AclPermissionEvaluator vEvaluator = new AclPermissionEvaluator(aclService);
        // Brancher un SidRetrievalStrategyImpl avec le roleHierarchy
        vEvaluator.setSidRetrievalStrategy(new SidRetrievalStrategyImpl(roleHierarchy){});
        return vEvaluator;
    }

    @Bean
    static JdbcMutableAclService aclService(DataSource dataSource, LookupStrategy lookupStrategy, AclCache aclCache) {
        JdbcMutableAclService vService = new JdbcMutableAclService(dataSource, lookupStrategy, aclCache);
        // Tuning pour Postgres sinon erreur appel fonction identity()
        vService.setClassIdentityQuery("SELECT currval('acl_class_id_seq')"); // For PostgreSQL
        vService.setSidIdentityQuery("SELECT currval('acl_sid_id_seq')"); // For PostgreSQL
        return vService;
    }

    @Bean
    static LookupStrategy lookupStrategy(DataSource dataSource,
                                         AclCache cache,
                                         AclAuthorizationStrategy aclAuthorizationStrategy,
                                         PermissionGrantingStrategy permissionGrantingStrategy) {
        return new BasicLookupStrategy(dataSource, cache, aclAuthorizationStrategy, permissionGrantingStrategy);
    }

    @Bean
    static AclCache aclCache(PermissionGrantingStrategy permissionGrantingStrategy,
                             AclAuthorizationStrategy aclAuthorizationStrategy) {
        Cache cache = new ConcurrentMapCache("aclCache");
        return new SpringCacheBasedAclCache(cache, permissionGrantingStrategy, aclAuthorizationStrategy);
    }

    @Bean
    static AclAuthorizationStrategy aclAuthorizationStrategy(RoleHierarchy roleHierarchy) {
        AclAuthorizationStrategyImpl vStrategy = new AclAuthorizationStrategyImpl(new SimpleGrantedAuthority("ADMIN"));
        //vStrategy.setSidRetrievalStrategy(new SidRetrievalStrategyImpl(roleHierarchy){});
        return vStrategy;
    }

    @Bean
    static PermissionGrantingStrategy permissionGrantingStrategy() {
        return new DefaultPermissionGrantingStrategy(new ConsoleAuditLogger());
    }
}
