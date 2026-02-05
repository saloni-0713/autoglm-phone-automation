#!/usr/bin/env bash
# Run the backend (make sure .env is set)
export $(grep -v '^#' .env | xargs)
python app.py
