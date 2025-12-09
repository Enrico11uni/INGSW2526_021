# 1. Usiamo l'immagine Eclipse Temurin (la nuova standard per Java 21)
FROM eclipse-temurin:21-jdk

# 2. Copiamo il file .jar (Il resto rimane uguale)
COPY target/*.jar app.jar

# 3. Avvio
ENTRYPOINT ["java", "-jar", "/app.jar"]