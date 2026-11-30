package org.delcom.ifs25004springbootcashflow.config;

import org.delcom.ifs25004springbootcashflow.adapter.ai.OpenAiFinanceService;
import org.delcom.ifs25004springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25004springbootcashflow.adapter.repository.JdbcTransactionRepository;
import org.delcom.ifs25004springbootcashflow.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25004springbootcashflow.adapter.repository.SchemaInitializer;
import org.delcom.ifs25004springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25004springbootcashflow.domain.repository.IFinanceAiService;
import org.delcom.ifs25004springbootcashflow.domain.repository.ITransactionRepository;
import org.delcom.ifs25004springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25004springbootcashflow.usecase.AuthUseCase;
import org.delcom.ifs25004springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs25004springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs25004springbootcashflow.usecase.UserUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.sql.DataSource;

/** Composition root: seluruh wiring bean ada di sini. */
@Configuration
public class AppConfig {

    @Bean
    public IUserRepository userRepository(DataSource dataSource) {
        SchemaInitializer.initialize(dataSource);
        return new JdbcUserRepository(dataSource);
    }

    // parameter IUserRepository memastikan schema sudah dibuat sebelum bean ini
    @Bean
    public ITransactionRepository transactionRepository(DataSource dataSource, IUserRepository users) {
        return new JdbcTransactionRepository(dataSource);
    }

    @Bean
    public IFinanceAiService financeAiService(@Value("${openai.endpoint:}") String endpoint,
                                              @Value("${openai.key:}") String key,
                                              @Value("${openai.model:}") String model) {
        return new OpenAiFinanceService(endpoint, key, model);
    }

    @Bean
    public FinanceUseCase financeUseCase(ITransactionRepository transactions) {
        return new FinanceUseCase(transactions);
    }

    @Bean
    public FinanceAiUseCase financeAiUseCase(IFinanceAiService ai, FinanceUseCase finance) {
        return new FinanceAiUseCase(ai, finance);
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository users) {
        return new AuthUseCase(users);
    }

    @Bean
    public UserUseCase userUseCase(IUserRepository users) {
        return new UserUseCase(users);
    }

    @Bean
    public FinancePresenter financePresenter() {
        return new FinancePresenter();
    }

    @Bean
    public FileStorage fileStorage(@Value("${app.upload-dir}") String uploadDir) {
        return new FileStorage(uploadDir);
    }

    @Bean
    public ApplicationRunner seedRootAdmin(AuthUseCase authUseCase,
                                           @Value("${app.root-username}") String rootUsername,
                                           @Value("${app.root-password}") String rootPassword) {
        return args -> authUseCase.ensureRootAdmin(rootUsername, rootPassword);
    }

    /** Layani gambar bukti & foto profil di /uploads/**. */
    @Bean
    public WebMvcConfigurer uploadsMapping(FileStorage fileStorage) {
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                String location = fileStorage.getRoot().toUri().toString();
                if (!location.endsWith("/")) {
                    location += "/";
                }
                registry.addResourceHandler("/uploads/**").addResourceLocations(location);
            }
        };
    }
}
