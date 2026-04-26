# Study Timer 📚

A smart study timer that uses **AI-powered face detection** to automatically track your study sessions. The timer starts when you sit down at your desk and pauses when you walk away — no buttons needed.

---

## How the AI Works

The app uses **OpenCV's Haar Cascade Classifier**, a trained machine learning model, to detect your face through your webcam in real time.

- The model was trained on thousands of face images to learn what a human face looks like
- Every frame from your webcam is scanned by the classifier
- If a face is detected → the timer runs
- If no face is detected for ~1 second → the timer pauses
- This all happens automatically in a background thread so the UI stays smooth

This is the same type of computer vision technology used in cameras, security systems, and apps like Snapchat filters.

---

## How the Timer Works

1. You log in and are taken to the timer screen
2. The webcam starts automatically
3. **Sit in front of your camera** → "Session Running" appears in green and the timer counts up
4. **Walk away** → "Session Paused" appears and the timer stops
5. Come back and it resumes automatically
6. You can also manually Start/Pause using the button
7. Click **End Session** to reset the timer back to 00:00:00

---

## Setup Instructions

### Requirements
- Java 21 or higher
- IntelliJ IDEA
- A webcam

### Steps

**1. Clone the project**

**2. Open in IntelliJ**
- Open IntelliJ IDEA
- Click **File → Open** and select the `CAB302-Project` folder

**3. Load dependencies**
- Wait for IntelliJ to detect the project
- When prompted, click **Load Maven Project**
- Or right-click `pom.xml` → **Maven → Reload Project**
- ⚠️ This downloads OpenCV/JavaCV (~500MB) — it may take several minutes on first setup

**4. Run the app**
- Open `src/main/java/com/studytimer/studytimerapp.java`
- Click the green **Run** button at the top
- Log in with any username and password to reach the timer screen

**5. Allow camera access**
- Make sure your webcam is plugged in and not being used by another app
- Windows may ask for camera permission — click Allow

---

## Troubleshooting

| Problem | Fix |
|---|---|
| "Camera failed to start" | Make sure no other app (Teams, Zoom, etc.) is using your webcam |
| Timer doesn't start | Make sure your face is clearly visible and well-lit |
| Maven sync takes too long | Wait it out — JavaCV is large but only downloads once |
| App won't run after pulling | Re-run Maven Reload Project in IntelliJ |