# 1. Usiamo l'immagine base (Eclipse Temurin è ottima per Java 21)
FROM eclipse-temurin:21-jdk

# (Opzionale) Creiamo una cartella di lavoro per ordine
WORKDIR /app

# 2. Documentiamo la porta (Buona norma!)
EXPOSE 8080

# 3. Copiamo il file .jar
# Nota: Copio in /app/app.jar perché ho impostato WORKDIR
COPY target/*.jar app.jar

# 4. Avvio
ENTRYPOINT ["java", "-jar", "app.jar"]