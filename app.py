from flask import Flask, request, jsonify
from flask_cors import CORS
import os
from dotenv import load_dotenv

load_dotenv()

app = Flask(__name__)
CORS(app)  # 👈 Allow browser to talk to backend

@app.route("/")
def home():
    return "AutoGLM Backend Running"

@app.route("/tasks", methods=["POST"])
def create_task():
    data = request.json
    return jsonify({"message": "Task received", "task": data})

if __name__ == "__main__":
    app.run(port=5000, debug=True)
