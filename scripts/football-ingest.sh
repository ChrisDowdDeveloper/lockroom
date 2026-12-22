#!/usr/bin/env bash
# Run at repository root with the built Compose API and healthy dev database.
set -euo pipefail
usage() {
  cat <<'USAGE'
Usage:
  bash scripts/football-ingest.sh teams
  bash scripts/football-ingest.sh week YEAR REGULAR|POSTSEASON WEEK [EXPECTED_GAMES] [--allow-corrections]
  bash scripts/football-ingest.sh history YEAR [POSTSEASON_WEEK_LIST]
  bash scripts/football-ingest.sh injuries
USAGE
  exit 2
}
command="${1:-}"
[[ -n "$command" ]] || usage
shift
args=(-e "LOCKROOM_FOOTBALL_INGEST_COMMAND=$command")
case "$command" in
  teams|injuries) [[ $# -eq 0 ]] || usage ;;
  week)
    [[ $# -ge 3 && $# -le 5 ]] || usage
    [[ "$1" =~ ^[0-9]{4}$ && "$2" =~ ^(REGULAR|POSTSEASON)$ && "$3" =~ ^[0-9]+$ ]] || usage
    args+=(-e "LOCKROOM_FOOTBALL_INGEST_YEAR=$1" -e "LOCKROOM_FOOTBALL_INGEST_PHASE=$2" -e "LOCKROOM_FOOTBALL_INGEST_WEEK=$3")
    shift 3
    if [[ $# -gt 0 && "$1" =~ ^[0-9]+$ ]]; then
      args+=(-e "LOCKROOM_FOOTBALL_INGEST_EXPECTED_GAMES=$1"); shift
    fi
    if [[ $# -eq 1 && "$1" == "--allow-corrections" ]]; then
      args+=(-e "LOCKROOM_FOOTBALL_INGEST_ALLOW_CORRECTIONS=true"); shift
    else
      args+=(-e "LOCKROOM_FOOTBALL_INGEST_ALLOW_CORRECTIONS=false")
    fi
    [[ $# -eq 0 ]] || usage
    ;;
  history)
    [[ $# -ge 1 && $# -le 2 && "$1" =~ ^[0-9]{4}$ ]] || usage
    args+=(-e "LOCKROOM_FOOTBALL_INGEST_YEAR=$1")
    if [[ $# -eq 2 ]]; then
      [[ "$2" =~ ^[0-9]+(,[0-9]+)*$ ]] || usage
      args+=(-e "LOCKROOM_FOOTBALL_INGEST_POSTSEASON_WEEKS=$2")
    fi
    ;;
  *) usage ;;
esac
# Compose run does not publish service ports, so the regular API can stay running.
docker compose run --rm --no-deps "${args[@]}" api
