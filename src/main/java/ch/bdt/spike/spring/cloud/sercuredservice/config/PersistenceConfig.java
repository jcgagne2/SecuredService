package ch.bdt.spike.spring.cloud.sercuredservice.config;

import ch.bdt.spike.spring.cloud.sercuredservice.core.dao.DirectoryDAO;
import ch.bdt.spike.spring.cloud.sercuredservice.core.dao.FileDAO;
import ch.bdt.spike.spring.cloud.sercuredservice.core.dao.ProductDAO;
import ch.bdt.spike.spring.cloud.sercuredservice.core.model.Category;
import ch.bdt.spike.spring.cloud.sercuredservice.core.model.Product;
import ch.bdt.spike.spring.cloud.sercuredservice.core.model.fs.Directory;
import ch.bdt.spike.spring.cloud.sercuredservice.core.model.fs.File;
import ch.bdt.spike.spring.cloud.sercuredservice.core.service.AclCreationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Configuration
@EnableJpaRepositories(basePackages = "ch.bdt.spike.spring.cloud.sercuredservice.core.dao")
@EnableTransactionManagement
@Slf4j
public class PersistenceConfig {

    @Bean
    @Order(1)
    CommandLineRunner persistenceRunner(ProductDAO repository,
                                        DirectoryDAO directoryDAO,
                                        FileDAO fileDAO,
                                        JdbcTemplate jdbcTemplate,
                                        AclCreationService aclCreationService) {
        return args -> {
            log.info("Creating tables");
            ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
            populator.addScript(new ClassPathResource("sql/init_product.sql"));
            populator.addScript(new ClassPathResource("sql/init_fs.sql"));
            populator.execute(jdbcTemplate.getDataSource());

            // On insère 10 Product avec name et price random
            //log.info("Inserting 10 products");
            //for (int i = 0; i < 10; i++) {
            //    Product product = new Product();
            //    product.setName("Product " + i);
            //    product.setDescription("Description " + i);
            //    product.setPrice(Math.round(Math.random() * 100 * 100) / 100.0);
            //    product.setCategory(Category.values()[i % Category.values().length]);
            //    repository.save(product);
            //
            //    aclCreationService.createAclFor(product);
            //}
            //log.info("10 products inserted");


            // On insère la structure suivante :
            //      root/
            //      ├── root_file.txt
            //      ├── subdir1/
            //      │   ├── subdir1_file1.txt
            //      │   ├── subdir1_file2.txt
            //      │   └── subdir1Child/
            //      │       └── subdir1_child_file.txt
            //      ├── subdir2/
            //      │   ├── subdir2_file1.txt
            //      │   ├── subdir2_file2.txt
            //      │   └── subdir2_child/
            //      │       └── subdir2_child_file.txt
            //      └── subdir3/
            //          ├── subdir3_file1.txt
            //          ├── subdir3_file2.txt
            //          └── subdir3_child/
            //              └── subdir3_child_file.txt

            // Un répertoire root
            Directory rootDirectory = new Directory("root", null);
            rootDirectory = directoryDAO.save(rootDirectory);
            aclCreationService.createAclFor(rootDirectory, null);

            // Un répertoire subdir1 pour role admin
            Directory subdir1 = new Directory("subdir1", rootDirectory);
            subdir1 = directoryDAO.save(subdir1);
            aclCreationService.createAclFor(subdir1, "ROLE_ADMIN");
            Directory subdir1Child = new Directory("subdir1Child", subdir1);
            subdir1Child = directoryDAO.save(subdir1Child);
            aclCreationService.createAclFor(subdir1Child, null);

            // subdir2 pour role user
            Directory subdir2 = new Directory("subdir2", rootDirectory);
            subdir2 = directoryDAO.save(subdir2);
            aclCreationService.createAclFor(subdir2, "ROLE_USER");
            Directory subdir2Child = new Directory("subdir2_child", subdir2);
            subdir2Child = directoryDAO.save(subdir2Child);
            aclCreationService.createAclFor(subdir2Child, null);

            // subdir3 pour role guest
            Directory subdir3 = new Directory("subdir3", rootDirectory);
            subdir3 = directoryDAO.save(subdir3);
            aclCreationService.createAclFor(subdir3, "ROLE_GUEST");
            Directory subdir3Child = new Directory("subdir3Child", subdir3);
            subdir3Child = directoryDAO.save(subdir3Child);
            aclCreationService.createAclFor(subdir3Child, null);

            File rootFile = new File("root_file.txt", rootDirectory);
            rootFile = fileDAO.save(rootFile);
            aclCreationService.createAclFor(rootFile);

            // Les fichiers sous subdir1
            File subdir1File1 = new File("subdir1_file1.txt", subdir1);
            subdir1File1 = fileDAO.save(subdir1File1);
            aclCreationService.createAclFor(subdir1File1);

            File subdir1File2 = new File("subdir1_file2.txt", subdir1);
            subdir1File2 = fileDAO.save(subdir1File2);
            aclCreationService.createAclFor(subdir1File2);

            // Les fichiers sous subdir2
            File subdir2File1 = new File("subdir2_file1.txt", subdir2);
            subdir2File1 = fileDAO.save(subdir2File1);
            aclCreationService.createAclFor(subdir2File1);

            File subdir2File2 = new File("subdir2_file2.txt", subdir2);
            subdir2File2 = fileDAO.save(subdir2File2);
            aclCreationService.createAclFor(subdir2File2);

            // Les fichiers sous subdir3
            File subdir3File1 = new File("subdir3_file1.txt", subdir3);
            subdir3File1 = fileDAO.save(subdir3File1);
            aclCreationService.createAclFor(subdir3File1);

            File subdir3File2 = new File("subdir3_file2.txt", subdir3);
            subdir3File2 = fileDAO.save(subdir3File2);
            aclCreationService.createAclFor(subdir3File2);

            // Les fichiers sous subdir1Child
            File subdir1ChildFile1 = new File("subdir1_child_file.txt", subdir1Child);
            subdir1ChildFile1 = fileDAO.save(subdir1ChildFile1);
            aclCreationService.createAclFor(subdir1ChildFile1);

            // Les fichiers sous subdir2_child
            File subdir2ChildFile1 = new File("subdir2_child_file.txt", subdir2Child);
            subdir2ChildFile1 = fileDAO.save(subdir2ChildFile1);
            aclCreationService.createAclFor(subdir2ChildFile1);

            // Les fichiers sous subdir3_child
            File subdir3ChildFile1 = new File("subdir3_child_file.txt", subdir3Child);
            subdir3ChildFile1 = fileDAO.save(subdir3ChildFile1);
            aclCreationService.createAclFor(subdir3ChildFile1);

            //// On regroupe tous les directory dans une liste
            //List<Directory> directories = List.of(rootDirectory, subdir1, subdir2, subdir3, subdir1Child, subdir2Child, subdir3Child);
            //// On ajoute 100 File en choisissant un directory random
            //Random vRandom = new Random();
            //for (int i = 0; i < 100; i++) {
            //    Directory directory = directories.get(vRandom.nextInt(directories.size()));
            //    File file = new File("file" + i + ".txt", directory);
            //    file = fileDAO.save(file);
            //    aclCreationService.createAclFor(file);
            //}
            //log.info("100 files inserted");

        };
    }
}