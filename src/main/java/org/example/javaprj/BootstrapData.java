// org/example/javaprj/BootstrapData.java
package org.example.javaprj;

import org.example.javaprj.indexer.Indexer;
import org.example.javaprj.indexer.IndexerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BootstrapData {
    @Bean
    CommandLineRunner seed(IndexerRepository repo){
        return args -> {
            if (repo.count() == 0) {
                Indexer a = new Indexer(); a.setName("speed"); a.setValueMin(10); a.setValueMax(100);
                Indexer b = new Indexer(); b.setName("strength"); b.setValueMin(0);  b.setValueMax(10);
                Indexer c = new Indexer(); c.setName("accurate"); c.setValueMin(0);  c.setValueMax(1);
                repo.save(a); repo.save(b); repo.save(c);
            }
        };
    }
}
