# small helper to serialize SQLAlchemy models for the API
from models import Device, Task
def device_to_dict(d: Device):
    return {
        "device_id": d.device_id,
        "name": d.name,
        "platform": d.platform,
        "last_seen": d.last_seen.isoformat(),
        "status": d.status,
        "metadata": d.metadata
    }

def task_to_dict(t: Task):
    return {
        "id": t.id,
        "nl_text": t.nl_text,
        "status": t.status.value,
        "assigned_device": t.assigned_device,
        "autoglm_output": t.autoglm_output,
        "result": t.result,
        "created_at": t.created_at.isoformat()
    }
