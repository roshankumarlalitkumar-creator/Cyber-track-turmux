from flask import Flask, render_template, request, redirect, url_for
import json
import os
from datetime import date

app = Flask(__name__)
DATA_FILE = "progress.json"

ROADMAP = [
    {"week": "1-2", "title": "Foundation", "topics": ["Networking Basics (TCP/IP, DNS, HTTP)", "Linux Commands"]},
    {"week": "3-4", "title": "Programming Basics", "topics": ["Python for Automation", "Basic Scripts"]},
    {"week": "5-6", "title": "Security Fundamentals", "topics": ["CIA Triad", "Malware Basics", "Cryptography"]},
    {"week": "7-8", "title": "Hands-on Practice", "topics": ["TryHackMe Pre Security", "Nmap Practice"]},
    {"week": "9-10", "title": "Web Security", "topics": ["OWASP Top 10", "PortSwigger Academy", "Burp Suite"]},
    {"week": "11-12", "title": "Advanced & Career", "topics": ["HackTheBox Easy Machines", "picoCTF", "Resume Prep"]},
]

RESOURCES = [
    {"name": "TryHackMe", "link": "https://tryhackme.com", "type": "Free/Paid"},
    {"name": "HackTheBox", "link": "https://hackthebox.com", "type": "Free/Paid"},
    {"name": "PortSwigger Web Security Academy", "link": "https://portswigger.net/web-security", "type": "Free"},
    {"name": "picoCTF", "link": "https://picoctf.org", "type": "Free"},
    {"name": "OverTheWire", "link": "https://overthewire.org", "type": "Free"},
]

def load_progress():
    if os.path.exists(DATA_FILE):
        with open(DATA_FILE, "r") as f:
            return json.load(f)
    return {"completed": [], "streak": 0, "last_date": ""}

def save_progress(data):
    with open(DATA_FILE, "w") as f:
        json.dump(data, f)
0

@app.route("/")
def home():
    progress = load_progress()
    total_topics = sum(len(w["topics"]) for w in ROADMAP)
    done = len(progress["completed"])
    percent = int((done / total_topics) * 100) if total_topics else 0
    return render_template("index.html", roadmap=ROADMAP, progress=progress, percent=percent)

@app.route("/toggle/<topic>")
def toggle(topic):
    progress = load_progress()
    today = str(date.today())
    if topic in progress["completed"]:
        progress["completed"].remove(topic)
    else:
        progress["completed"].append(topic)
        if progress["last_date"] != today:
            progress["streak"] += 1
            progress["last_date"] = today
    save_progress(progress)
    return redirect(url_for("home"))

@app.route("/resources")
def resources():
    return render_template("resources.html", resources=RESOURCES)

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=True)


