package bo.edu.ucb.microservices.core.registration.ms_registration;

import bo.edu.ucb.microservices.core.registration.ms_registration.model.Registration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.mapping.context.MappingContext;
import org.springframework.data.mongodb.core.ReactiveMongoOperations;
import org.springframework.data.mongodb.core.index.IndexResolver;
import org.springframework.data.mongodb.core.index.MongoPersistentEntityIndexResolver;
import org.springframework.data.mongodb.core.index.ReactiveIndexOperations;
import org.springframework.data.mongodb.core.mapping.MongoPersistentEntity;
import org.springframework.data.mongodb.core.mapping.MongoPersistentProperty;

@SpringBootApplication
@ComponentScan({
        "bo.edu.ucb.microservices.core.registration.ms_registration",
        "bo.edu.ucb.microservices.util"
})
public class RegistrationServiceApplication {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrationServiceApplication.class);

    public static void main(String[] args) {
        ConfigurableApplicationContext ctx = SpringApplication.run(RegistrationServiceApplication.class, args);

        String mongoHost = ctx.getEnvironment().getProperty("spring.data.mongodb.host");
        String mongoPort = ctx.getEnvironment().getProperty("spring.data.mongodb.port");
        LOGGER.info("---- Connected to MongoDb: {}:{} ----", mongoHost, mongoPort);
    }

    @Autowired
    ReactiveMongoOperations mongoTemplate;

    @EventListener(ContextRefreshedEvent.class)
    public void initIndicesAfterStartup() {
        LOGGER.info("---- Ensuring MongoDB indexes are created (Registration) ----");

        MappingContext<? extends MongoPersistentEntity<?>, MongoPersistentProperty> mappingContext =
                mongoTemplate.getConverter().getMappingContext();
        IndexResolver resolver = new MongoPersistentEntityIndexResolver(mappingContext);

        ReactiveIndexOperations indexOps = mongoTemplate.indexOps(Registration.class);
        resolver.resolveIndexFor(Registration.class).forEach(index -> indexOps.ensureIndex(index).block());
    }
}
