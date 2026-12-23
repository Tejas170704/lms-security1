#!/usr/bin/env bash
# Starts the app. Generates a throwaway JWT secret if none is set.
set -e
export JWT_SECRET="${JWT_SECRET:-$(openssl rand -base64 48)}"
if [ -z "$ADMIN_EMAIL" ]; then read -rp "Admin email: " ADMIN_EMAIL; fi
if [ -z "$ADMIN_PASSWORD" ]; then read -rsp "Admin password: " ADMIN_PASSWORD; echo; fi
export ADMIN_EMAIL ADMIN_PASSWORD
mvn spring-boot:run
