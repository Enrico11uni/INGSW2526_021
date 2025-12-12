# -------------------------------------------------------------------
# STAGE 1: Build (Compilazione)
# Usiamo l'immagine JDK completa per avere gli strumenti per compilare
# -------------------------------------------------------------------
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /app

# 1. Copiamo il Wrapper e il pom.xml
# Questo serve a sfruttare la cache di Docker: se non cambi le dipendenze,
# Docker non riscaricherà internet ogni volta.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# 2. Rendiamo eseguibile lo script mvnw (fondamentale se vieni da Windows)
RUN chmod +x mvnw

# 3. Scarichiamo le dipendenze (Go Offline)
RUN ./mvnw dependency:go-offline

# 4. Copiamo il codice sorgente
COPY src ./src

# 5. Compiliamo usando il Wrapper!
# Saltiamo i test (-DskipTests) per velocizzare il deploy,
# tanto li dovresti aver già fatti tu in locale.
RUN ./mvnw clean package -DskipTests

# -------------------------------------------------------------------
# STAGE 2: Runtime (Esecuzione)
# Usiamo l'immagine JRE (più leggera) solo per eseguire
# -------------------------------------------------------------------
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# 6. Copiamo SOLO il file .jar generato nello Stage 1
# Non ci portiamo dietro codice sorgente, maven o file inutili
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]