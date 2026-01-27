# 🐞 BugBoard - Sistema Distribuito di Bug Tracking

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![AWS](https://img.shields.io/badge/AWS-232F3E?style=for-the-badge&logo=amazon-aws&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)

**BugBoard** è un sistema software distribuito progettato per gestire il ciclo di vita delle segnalazioni software (Issue). Il progetto implementa una robusta **Architettura a Strati**, con una netta separazione tra il Client JavaFX e il Backend Spring Boot, containerizzato tramite Docker e progettato per il deployment in Cloud.

---

## 🏆 Stato del Progetto
**Corso:** Ingegneria del Software  
**Valutazione:** 30/30  
**Anno Accademico:** 2025/2026

### 👥 Autori
* **Antonio Renato Chieppa** - Matricola: N686005121
* **Enrico Ajese** - Matricola: N86005843

---

## 📸 Galleria
*Uno sguardo all'applicazione in esecuzione nell'ambiente di produzione.*

### Login & Autenticazione
<img src="screenshots/login.png" alt="Schermata di Login" width="800"/>

### Dashboard & Lista Issue
<img src="screenshots/dashboard.png" alt="Dashboard Principale" width="800"/>

### Creazione Nuova Segnalazione
<img src="screenshots/crea_issue.png" alt="Modale Creazione Issue" width="800"/>

### Visualizzazione Tabella Issue
<img src="screenshots/allissues.png" alt="Modale Creazione Issue" width="800"/>

### Visualizzazione Dettaglio Issue
<img src="screenshots/detail.png" alt="Modale Creazione Issue" width="800"/>

---

## 🏗 Architettura e Design
Il sistema è costruito seguendo le **best practices di Ingegneria del Software**, utilizzando **Design Pattern** per garantire scalabilità, manutenibilità e sicurezza.

### 1. Architettura High-Level (Cloud-Native)
Il progetto segue un'architettura **Client-Server** completamente disaccoppiata:
* **Frontend (Client):** Applicazione Desktop JavaFX che comunica via REST API (JSON). È stateless e gestisce esclusivamente la logica di presentazione.
* **Backend (Server):** Applicazione Spring Boot che espone gli endpoint REST.
* **Deployment su AWS:** Il sistema è stato progettato e deployato su **Amazon Web Services**:
    * **Computing:** Il Backend è containerizzato (Docker) ed eseguito su un'istanza **EC2** Linux.
    * **Persistence:** Il Database è ospitato su **AWS RDS** (PostgreSQL Managed Service) per garantire integrità dei dati, backup automatici e alta disponibilità, disaccoppiando la capacità di calcolo dalla persistenza.

### 2. Design Pattern Principali
* **Layered Architecture:** Rigorosa separazione tra *Controller* (Web), *Service* (Business Logic) e *Repository* (Accesso ai dati).
* **Facade Pattern:** Il Service Layer agisce da Facade, nascondendo la complessità del modello di dominio e delle repository al Controller.
* **Observer Pattern:** Utilizzato estensivamente nel Client JavaFX per gestire eventi asincroni e aggiornamenti reattivi dell'interfaccia.
* **DTO (Data Transfer Object):** Utilizzati per disaccoppiare le entità interne del database dal livello API esposto al client.

---

## 🛠 Tech Stack

### Backend
* **Linguaggio:** Java 21 LTS
* **Framework:** Spring Boot 3 (Web, Data JPA, Validation)
* **Sicurezza:** JWT (JSON Web Tokens) & BCrypt per l'hashing delle password
* **Database:** PostgreSQL 15

### Frontend
* **Framework:** JavaFX
* **Libreria UI:** MaterialFX (Componenti Material Design)
* **Comunicazione:** Java `HttpClient` (Richieste JSON Asincrone)

### DevOps & Tools
* **Containerizzazione:** Docker & Docker Compose
* **Cloud:** AWS (EC2, RDS, Security Groups)
* **Versioning:** Git & GitHub

---

## 🚀 Guida all'Installazione (Locale)
Poiché le istanze AWS sono state terminate dopo la presentazione del progetto, è possibile eseguire il sistema localmente utilizzando Docker.

### Prerequisiti
* Docker Desktop installato
* Git

### Passaggi
1.  **Clona la repository**
    ```bash
    git clone [https://github.com/Enrico11uni/INGSW2526_021.git](https://github.com/Enrico11uni/INGSW2526_021.git)
    cd INGSW2526_021
    ```

2.  **Configura le Variabili d'Ambiente**
    Crea un file chiamato `.env` nella cartella principale. Puoi usare il file `.env.example` fornito come modello.
    Se esegui in locale, dovrai puntare a un database locale (o aggiungere un servizio db al docker-compose).

    *Esempio .env per test locale:*
    ```ini
    DB_URL=jdbc:postgresql://host.docker.internal:5432/bugboard
    DB_USERNAME=postgres
    DB_PASSWORD=tua_password_locale
    JWT_SECRET=chiave_segreta_generata_casualmente
    ADMIN_PASSWORD=admin
    ```

3.  **Avvia con Docker Compose**
    ```bash
    docker-compose up -d --build
    ```

4.  **Accedi all'Applicazione**
    Il backend sarà disponibile all'indirizzo `http://localhost:8080`.
    Ora puoi avviare il Client JavaFX dal tuo IDE preferito.

---

## 📄 Licenza
Questo progetto è stato sviluppato a scopo didattico come parte del corso di Ingegneria del Software.
