#!/usr/bin/env bash
set -euo pipefail

usage() {
  cat <<EOF
Usage: $0 <host|url> [alias-prefix]

Download the TLS certificate chain from the target host and import it into the Java cacerts truststore.

Arguments:
  host|url        hostname or URL of the HTTPS server, e.g. pdp-api.plk-sa.pl or https://pdp-api.plk-sa.pl
  alias-prefix    optional alias prefix for imported cert entries (default: java-cert)

Environment:
  JAVA_HOME       optional Java home directory; inferred from java command if omitted
  KEYSTORE_PASS   optional keystore password; default is changeit

Example:
  ./update-java-cert.sh pdp-api.plk-sa.pl pdp-api
  ./update-java-cert.sh https://pdp-api.plk-sa.pl
EOF
  exit 1
}

if [[ $# -lt 1 || $# -gt 2 ]]; then
  usage
fi

TARGET="$1"
ALIAS_PREFIX="${2:-java-cert}"
KEYSTORE_PASS="${KEYSTORE_PASS:-changeit}"

# Normalize host and port
TARGET="${TARGET#http://}"
TARGET="${TARGET#https://}"
HOST="${TARGET%%:*}"
PORT="${TARGET#*:}"
if [[ "$PORT" == "$HOST" ]]; then
  PORT=443
fi

if [[ -z "$HOST" ]]; then
  echo "ERROR: Invalid target host."
  usage
fi

if [[ -z "${JAVA_HOME:-}" ]]; then
  JAVA_BIN="$(command -v java || true)"
  if [[ -z "$JAVA_BIN" ]]; then
    echo "ERROR: java not found in PATH and JAVA_HOME is not set."
    exit 1
  fi
  JAVA_HOME="$(dirname "$(dirname "$(readlink -f "$JAVA_BIN")")")"
fi

KEYSTORE="$JAVA_HOME/lib/security/cacerts"
if [[ ! -f "$KEYSTORE" ]]; then
  echo "ERROR: Java cacerts keystore not found at $KEYSTORE"
  exit 1
fi

TMPDIR="$(mktemp -d)"
trap 'rm -rf "$TMPDIR"' EXIT
CERT_BUNDLE="$TMPDIR/certs.pem"

echo "Downloading certificate chain from $HOST:$PORT ..."
openssl s_client -servername "$HOST" -connect "$HOST:$PORT" -showcerts </dev/null 2>/dev/null | sed -ne '/-----BEGIN CERTIFICATE-----/,/-----END CERTIFICATE-----/p' > "$CERT_BUNDLE"

if [[ ! -s "$CERT_BUNDLE" ]]; then
  echo "ERROR: failed to download certificate chain from $HOST:$PORT"
  exit 1
fi

csplit -f "$TMPDIR/cert-" -b "%02d.pem" -z "$CERT_BUNDLE" '/-----BEGIN CERTIFICATE-----/' '{*}' >/dev/null 2>&1

count=0
for certfile in "$TMPDIR"/cert-*.pem; do
  if [[ ! -s "$certfile" ]]; then
    continue
  fi

  count=$((count + 1))
  alias="${ALIAS_PREFIX}-${count}"

  if sudo keytool -list -keystore "$KEYSTORE" -storepass "$KEYSTORE_PASS" -alias "$alias" >/dev/null 2>&1; then
    echo "Removing existing alias $alias ..."
    sudo keytool -delete -keystore "$KEYSTORE" -storepass "$KEYSTORE_PASS" -alias "$alias"
  fi

  echo "Importing certificate #$count as alias $alias ..."
  sudo keytool -importcert -trustcacerts -noprompt \
    -alias "$alias" \
    -file "$certfile" \
    -keystore "$KEYSTORE" \
    -storepass "$KEYSTORE_PASS"

done

if [[ $count -eq 0 ]]; then
  echo "ERROR: no certificates found in chain."
  exit 1
fi

echo "Successfully imported $count certificate(s) into Java truststore: $KEYSTORE"
