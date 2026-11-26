# Cashflow (P6 PBO 2026)

Spring Boot 4.1.2 + Vaadin 25.3.4 + JDBC PostgreSQL, Clean Architecture
(`domain <- usecase <- adapter / framework`), autentikasi + role, upload bukti, dan Generate AI.

## 1. Ganti username
Placeholder `ifs18000` harus diganti dengan username Anda (nama folder, artifact, dan package).

    ./rename.sh ifs18005          # Linux/macOS/Git Bash/WSL

Tanpa bash: di IntelliJ gunakan *Refactor > Rename* pada package `org.delcom.ifs18000springbootcashflow`,
lalu ganti teks `ifs18000` di `pom.xml`, `application.yaml`, `Jenkinsfile`, dan nama folder proyek.

## 2. Database
    CREATE DATABASE pbo2026_cashflow;

## 3. Konfigurasi
Salin `.env.example` menjadi `.env`, lalu isi `DB_*`, `ROOT_*`, `OPENAI_ENDPOINT`, `OPENAI_KEY`, `OPENAI_MODEL`.

## 4. Jalankan
    ./mvnw spring-boot:run                  (Windows: .\mvnw.cmd spring-boot:run)
    ./mvnw clean package -Pproduction       # wajib -Pproduction untuk JAR
    java -jar target/<artifact>-0.0.1-SNAPSHOT.jar
    ./mvnw clean verify                     # tes + Jacoco

Wrapper `mvnw` belum disertakan: jalankan `mvn -N wrapper:wrapper` sekali, atau pakai Maven bawaan IntelliJ.

## Struktur
- `domain/` entity, exception, port (IRepository, ITransactionRepository, IUserRepository, IFinanceAiService), PasswordHasher
- `usecase/` AuthUseCase, FinanceUseCase, FinanceAiUseCase, UserUseCase
- `adapter/` repository (InMemory + JDBC + SchemaInitializer), ai (OpenAI + stub), presenter, storage
- `framework/` auth (AuthSession), view (Vaadin)
- `config/AppConfig.java` composition root

Login admin: nilai `ROOT_USERNAME` / `ROOT_PASSWORD` di `.env`.
