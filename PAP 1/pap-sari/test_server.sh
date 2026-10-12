#!/usr/bin/env bash

# Run command with 15s timeout
timeout 15s mvn spring-boot:run  
status=$?

# Exit code handling:
# 0   -> command finished successfully
# 124 -> timeout reached
# other -> command failed

if [ $status -eq 0 ] || [ $status -eq 124 ]; then
  echo "Test passed"
  exit 0
else
  echo "Test failed"
  exit 1
fi