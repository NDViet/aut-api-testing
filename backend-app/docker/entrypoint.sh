#!/usr/bin/env sh

set -eu

JAVA_OPTS="${JAVA_OPTS:-}"
JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:-}"
JACOCO_AGENT_OPTIONS="${JACOCO_AGENT_OPTIONS:-}"

if [ -n "${JACOCO_AGENT_OPTIONS}" ]; then
  JAVA_OPTS="${JAVA_OPTS} -javaagent:/opt/app/jacocoagent.jar=${JACOCO_AGENT_OPTIONS}"
fi

exec java ${JAVA_TOOL_OPTIONS} ${JAVA_OPTS} -jar /opt/app/app.jar
