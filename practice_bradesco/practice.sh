#!/usr/bin/env bash
# Roda os testes de uma questão de prática e mostra o tempo.
#
#   ./practice.sh <ID|all> [visible|hidden]
#
# Exemplos:
#   ./practice.sh J01            # todos os testes da J01
#   ./practice.sh S01 visible    # só os visíveis da S01
#   ./practice.sh F03 hidden     # só os ocultos da F03
#   ./practice.sh all visible    # todos os visíveis, backend e frontend
set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ID="${1:-}"
GROUP="${2:-}"

usage() {
  sed -n '2,11p' "$0" | sed 's/^# \{0,1\}//'
  exit 2
}

[[ -z "$ID" ]] && usage
[[ -n "$GROUP" && "$GROUP" != "visible" && "$GROUP" != "hidden" ]] && usage
ID="$(echo "$ID" | tr '[:lower:]' '[:upper:]')"

load_node() {
  # Prefere o Node do nvm (no WSL, o npx do PATH pode ser o do Windows)
  if [[ -s "$HOME/.nvm/nvm.sh" ]]; then
    # shellcheck disable=SC1091
    source "$HOME/.nvm/nvm.sh" >/dev/null
  fi
}

run_backend() { # $1 = padrão do -Dtest (vazio = todos os de prática)
  local args=(-Dsurefire.failIfNoSpecifiedTests=false)
  args+=("-Dtest=${1:-**/practice/**/*Test}")
  [[ -n "$GROUP" ]] && args+=("-Dgroups=$GROUP")
  (cd "$ROOT/backend" && ./mvnw -q test "${args[@]}")
}

run_frontend() { # $1 = filtro de nome (vazio = todos os de prática)
  load_node
  local filter="${1:-}"
  [[ -n "$GROUP" ]] && filter="$GROUP ${filter}"
  local args=(--watch=false --include src/app/practice)
  [[ -n "$filter" ]] && args+=(--filter "$filter")
  (cd "$ROOT/frontend" && npx ng test "${args[@]}")
}

start=$(date +%s.%N)
status=0
case "$ID" in
  J0[1-5] | E0[1-8] | S0[1-4] | D05 | D06) run_backend "${ID}*" || status=$? ;;
  D0[1-4]) run_backend "SqlQuestionsTest*#${ID}_*" || status=$? ;;
  F0[1-4]) run_frontend "${ID}_" || status=$? ;;
  J06 | D07)
    echo "$ID é conceitual: responda em docs/respostas/$ID.md (não há testes)."
    exit 0 ;;
  ALL)
    run_backend "" || status=$?
    run_frontend "" || status=$? ;;
  *) echo "ID desconhecido: $ID"; usage ;;
esac
end=$(date +%s.%N)

elapsed=$(awk -v s="$start" -v e="$end" 'BEGIN { printf "%.1f", e - s }')
echo
if [[ $status -eq 0 ]]; then
  echo "✅ $ID ${GROUP:+($GROUP) }passou em ${elapsed}s"
else
  echo "❌ $ID ${GROUP:+($GROUP) }falhou (exit $status) em ${elapsed}s"
fi
exit $status
