#!/usr/bin/env bash

set -euo pipefail

base_ref="${1:-HEAD~1}"
head_ref="${2:-HEAD}"
all_tasks=":shared-kernel:test :catalog-service:test :ordering-service:test :backend-app:test :api-smoke-tests:test"

if ! git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  echo "${all_tasks}"
  exit 0
fi

if ! git rev-parse --verify "${head_ref}^{commit}" >/dev/null 2>&1; then
  echo "${all_tasks}"
  exit 0
fi

if ! git rev-parse --verify "${base_ref}^{commit}" >/dev/null 2>&1; then
  echo "${all_tasks}"
  exit 0
fi

changed_files="$(git diff --name-only "${base_ref}" "${head_ref}")"

if [[ -z "${changed_files}" ]]; then
  echo ":backend-app:test"
  exit 0
fi

task_list=""

mark_task() {
  case " ${task_list} " in
    *" $1 "*) ;;
    *)
      task_list="${task_list} $1"
      ;;
  esac
}

while IFS= read -r file; do
  case "${file}" in
    shared-kernel/*)
      mark_task ":shared-kernel:test"
      mark_task ":catalog-service:test"
      mark_task ":ordering-service:test"
      mark_task ":backend-app:test"
      mark_task ":api-smoke-tests:test"
      ;;
    catalog-service/*)
      mark_task ":catalog-service:test"
      mark_task ":ordering-service:test"
      mark_task ":backend-app:test"
      mark_task ":api-smoke-tests:test"
      ;;
    ordering-service/*)
      mark_task ":ordering-service:test"
      mark_task ":backend-app:test"
      mark_task ":api-smoke-tests:test"
      ;;
    backend-app/*)
      mark_task ":backend-app:test"
      mark_task ":api-smoke-tests:test"
      ;;
    api-smoke-tests/*)
      mark_task ":api-smoke-tests:test"
      ;;
    build.gradle|settings.gradle|gradle/*|gradlew|gradlew.bat|compose.yaml|.github/workflows/*|scripts/*)
      mark_task ":shared-kernel:test"
      mark_task ":catalog-service:test"
      mark_task ":ordering-service:test"
      mark_task ":backend-app:test"
      mark_task ":api-smoke-tests:test"
      ;;
  esac
done <<< "${changed_files}"

if [[ -z "${task_list// }" ]]; then
  mark_task ":backend-app:test"
fi

printf '%s\n' ${task_list} | sort | tr '\n' ' '
printf '\n'
