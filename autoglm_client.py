import os
import requests
from requests.exceptions import RequestException

AUTOGLM_KEY = os.getenv("AUTOGLM_API_KEY")

AUTOGLM_ENDPOINT = "https://api.autoglm.example/v1/run"  # <-- replace with real endpoint if known

def call_autoglm(nl_text, retries=2):
    """Send the NL text to AutoGLM and expect structured steps in response.
    Return: dict with keys: success(bool), data(dict or msg)
    """
    if not AUTOGLM_KEY:
        return {"success": False, "error": "AUTOGLM_API_KEY not set in environment."}

    headers = {
        "Authorization": f"Bearer {AUTOGLM_KEY}",
        "Content-Type": "application/json"
    }

    # Prompt / instruction to AutoGLM: ask for JSON steps (strict format)
    payload = {
        "input": nl_text,
        "params": {
            "response_type": "structured",
            "schema": {
                "type": "object",
                "properties": {
                    "steps": {
                        "type": "array",
                        "items": {
                            "type": "object",
                            "properties": {
                                "action": {"type": "string"},
                                "args": {"type": "object"}
                            },
                            "required": ["action"]
                        }
                    }
                },
                "required": ["steps"]
            }
        }
    }

    last_exc = None
    for _ in range(retries + 1):
        try:
            r = requests.post(AUTOGLM_ENDPOINT, headers=headers, json=payload, timeout=20)
            r.raise_for_status()
            resp_json = r.json()
            # Here we assume the API returns `{"output": {"steps": [...]}}`
            output = resp_json.get("output") or resp_json
            return {"success": True, "data": output}
        except RequestException as e:
            last_exc = e
    return {"success": False, "error": str(last_exc)}
