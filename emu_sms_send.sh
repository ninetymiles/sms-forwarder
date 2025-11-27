#!/bin/sh

RECIPIENT="1234567890"
CONTENT="[抖音] HelloWorld - $(date)"

adb emu sms send "${RECIPIENT}" "${CONTENT}"

