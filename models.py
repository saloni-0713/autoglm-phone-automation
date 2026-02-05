from datetime import datetime, timezone
from flask_sqlalchemy import SQLAlchemy
import enum

db = SQLAlchemy()

class TaskStatus(enum.Enum):
    PENDING = "PENDING"
    ASSIGNED = "ASSIGNED"
    SUCCESS = "SUCCESS"
    FAILED = "FAILED"
    TIMEOUT = "TIMEOUT"

class Device(db.Model):
    __tablename__ = 'devices'
    # Use device_id as the primary key to match your app logic
    device_id = db.Column(db.String(100), primary_key=True)
    name = db.Column(db.String(100))
    platform = db.Column(db.String(50), default="android")
    status = db.Column(db.String(20), default="offline")
    # Python 3.13 compatible timestamp
    last_seen = db.Column(db.DateTime, default=lambda: datetime.now(timezone.utc))
    metadata_json = db.Column(db.JSON)

class Task(db.Model):
    __tablename__ = 'tasks'
    id = db.Column(db.Integer, primary_key=True)
    nl_text = db.Column(db.Text, nullable=False)
    autoglm_output = db.Column(db.JSON)
    status = db.Column(db.Enum(TaskStatus), default=TaskStatus.PENDING)
    assigned_device = db.Column(db.String(100), db.ForeignKey('devices.device_id'))
    result = db.Column(db.JSON)
    created_at = db.Column(db.DateTime, default=lambda: datetime.now(timezone.utc))
    last_update = db.Column(db.DateTime, default=lambda: datetime.now(timezone.utc))
    timeout_seconds = db.Column(db.Integer, default=300)