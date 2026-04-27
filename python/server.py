from flask import Flask, jsonify
from ultralytics import YOLO
import cv2
import threading
import time

app = Flask(__name__)
human_detected = False

def detect_loop():
    global human_detected
    print("Opening camera...")
    cap = cv2.VideoCapture(0)
    if not cap.isOpened():
        print("Failed to open camera")
        return
    print("Camera opened, loading model...")
    model = YOLO('best.pt')
    print("Model loaded, starting detection...")
    
    while True:
        try:
            ret, frame = cap.read()
            if not ret:
                print("Failed to read frame")
                time.sleep(0.1)
                continue

            results = model(frame, verbose=False)
            detected = False
            for result in results:
                if len(result.boxes) > 0:
                    detected = True
                    break
            human_detected = detected
            print("Human detected:", human_detected)

        except Exception as e:
            print("Error:", e)
            time.sleep(1)

thread = threading.Thread(target=detect_loop, daemon=True)
thread.start()

@app.route('/status')
def status():
    return jsonify({"human": human_detected})

if __name__ == '__main__':
    print("Starting server...")
    app.run(port=5000)