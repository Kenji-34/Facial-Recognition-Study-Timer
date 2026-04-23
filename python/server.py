from flask import Flask, jsonify
from ultralytics import YOLO
import cv2
import threading

app = Flask(__name__)
model = YOLO('best.pt')

human_detected = False

def detect_loop():
    global human_detected
    cap = cv2.VideoCapture(0)
    while True:
        ret, frame = cap.read()
        if not ret:
            continue
        results = model(frame, verbose=False)
        detected = False
        for result in results:
            if len(result.boxes) > 0:
                detected = True
                break
        human_detected = detected

thread = threading.Thread(target=detect_loop, daemon=True)
thread.start()

@app.route('/status')
def status():
    return jsonify({"human": human_detected})

if __name__ == '__main__':
    app.run(port=5000)