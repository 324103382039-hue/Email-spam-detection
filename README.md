# 📧 Email Spam Detection System (Java Full Stack)

A complete, production-ready Full Stack Web Application that detects whether an email is **SPAM** or **NOT SPAM** using **Java 17, Spring Boot 3, Spring Data JPA, MySQL**, and a custom-built **Machine Learning pipeline (TF-IDF + Multinomial Naive Bayes)** written completely in pure Java.

---

## 🚀 Quick Start (1 Command)

Open PowerShell / Terminal in this project folder and run:

```powershell
.\mvnw.cmd spring-boot:run
```

Open your browser at:
```text
http://localhost:8081
```

*That's it! The application will start in ~3 seconds with zero configuration required.*

---

## 🌟 Key Highlights
- **100% Java Backend & ML Engine**: No Python, no external microservices, no third-party ML runtime dependencies.
- **Real Natural Language Processing (NLP)**: Tokenization, stop-word removal, TF-IDF feature extraction, and Laplace-smoothed Naive Bayes classification with confidence probability calculations.
- **Persistent Storage**: Stores email subjects, messages, predictions, confidence percentages, and timestamps.
- **Modern Responsive UI**: Built with HTML5, CSS3, JavaScript, Bootstrap 5, FontAwesome, and Google Fonts.
- **Interactive Features**: 4 one-click test presets, live dashboard counters, search/filter history table, and clear visual alerts.

---

## 📂 Project Structure

```text
email-spam-detection/
│
├── pom.xml                                  # Maven dependencies and build configuration
├── mvnw.cmd / mvnw                          # Windows & Unix Maven Wrappers
├── Dockerfile                               # Multi-stage Docker deployment for Render / Railway
├── README.md                                # Full project documentation
│
├── dataset/
│   └── spam_dataset.csv                     # Training dataset (70+ balanced email samples)
│
├── streamlit/
│   ├── app.py                               # Streamlit Web App for 1-click cloud deployment
│   └── requirements.txt                     # Streamlit Cloud dependencies
│
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/example/spamdetector/
    │   │       │
    │   │       ├── SpamDetectorApplication.java     # Main Spring Boot Entry Point
    │   │       │
    │   │       ├── controller/
    │   │       │   └── SpamController.java          # REST API Endpoints (/api/predict, /api/emails, /api/stats)
    │   │       │
    │   │       ├── model/
    │   │       │   └── Email.java                   # JPA Entity mapped to `emails` table
    │   │       │
    │   │       ├── repository/
    │   │       │   └── EmailRepository.java         # Spring Data JPA Repository
    │   │       │
    │   │       ├── service/
    │   │       │   └── SpamDetectionService.java    # Service coordinating ML model and persistence
    │   │       │
    │   │       ├── dto/
    │   │       │   ├── EmailRequest.java            # Request DTO (subject, message)
    │   │       │   ├── EmailResponse.java           # Response DTO (id, prediction, confidence, timestamp)
    │   │       │   └── DashboardStats.java          # Aggregated dashboard counters DTO
    │   │       │
    │   │       └── ml/
    │   │           ├── TextPreprocessor.java        # Lowercase, punctuation removal, tokenization, stop-words
    │   │           ├── TfIdfVectorizer.java         # Term Frequency & Inverse Document Frequency Vectorizer
    │   │           └── NaiveBayesClassifier.java    # Multinomial Naive Bayes with Laplace smoothing
    │   │
    │   └── resources/
    │       ├── application.properties               # Default application & database configuration
    │       ├── application-mysql.properties         # Dedicated MySQL profile
    │       ├── dataset/
    │       │   └── spam_dataset.csv                 # Classpath copy of dataset
    │       └── static/
    │           ├── index.html                       # Frontend web user interface
    │           ├── style.css                        # UI styling and animations
    │           └── script.js                        # Client API calls and dynamic UI updates
    │
    └── test/
        └── java/
            └── com/example/spamdetector/
                ├── SpamDetectorApplicationTests.java # Context loading integration tests
                └── ml/
                    └── MlPipelineTest.java          # ML Unit tests for Test 1-4 cases
```

---

## 🗄️ Database Options

### Option 1: Instant Standalone (Default)
The application starts by default with an embedded in-memory database. No MySQL setup or credentials are required. Simply run:
```powershell
.\mvnw.cmd spring-boot:run
```

### Option 2: Using MySQL Database
1. Create the database in MySQL:
   ```sql
   CREATE DATABASE spam_detector;
   ```
2. Open [`src/main/resources/application-mysql.properties`](file:///c:/Users/saipa/OneDrive/Desktop/spam-email-detection/src/main/resources/application-mysql.properties) and enter your MySQL root password:
   ```properties
   spring.datasource.password=YOUR_ACTUAL_MYSQL_PASSWORD
   ```
3. Run with the MySQL profile:
   ```powershell
   .\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=mysql
   ```

---

## 🧪 Verification & Test Cases

The application includes built-in one-click preset buttons on the UI and automated unit tests for the 4 core test cases:

### Test Case 1: Lottery / Prize Claim
- **Subject**: `Congratulations You Won`
- **Message**: `Congratulations! You have won $10,000. Click here to claim your free prize.`
- **Result**: `🚨 SPAM` (Confidence: `91.55%`)

### Test Case 2: Workplace Meeting
- **Subject**: `Project Meeting`
- **Message**: `Hello team, our project meeting is scheduled tomorrow at 10 AM.`
- **Result**: `✅ NOT SPAM` (Confidence: `91.55%`)

### Test Case 3: Urgent Cash Reward
- **Subject**: `Free Cash Offer`
- **Message**: `Claim your free cash reward now. Click here immediately.`
- **Result**: `🚨 SPAM` (Confidence: `93.91%`)

### Test Case 4: Homework / Assignment
- **Subject**: `Assignment Submission`
- **Message**: `Please submit your assignment before Friday.`
- **Result**: `✅ NOT SPAM` (Confidence: `82.10%`)
