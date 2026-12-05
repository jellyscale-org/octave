#!/bin/sh
# Serves Octave Web. Only with JELLYSCALE_ADDRESS set, for running without an ingress, does it also pass /api
# to that server; that writes one file, so it needs a writable /tmp.
set -eu

proxy_conf=/tmp/octave-web/jellyscale.conf

if [ -z "${JELLYSCALE_ADDRESS:-}" ]; then
  # A /tmp kept across restarts must not keep an earlier run's proxy.
  rm -f "$proxy_conf"
  exec nginx -g 'daemon off;'
fi

# Only a scheme, a host and an optional port: anything else could change nginx's configuration.
# grep checks each line apart, so an address of more than one line is refused before it.
newline='
'
case "$JELLYSCALE_ADDRESS" in
  *"$newline"*)
    echo "JELLYSCALE_ADDRESS must be one line" >&2
    exit 1
    ;;
esac
if ! printf '%s' "$JELLYSCALE_ADDRESS" | grep -Eqx 'https?://([A-Za-z0-9.-]+|\[[0-9A-Fa-f:.]+\])(:[0-9]+)?'; then
  echo "JELLYSCALE_ADDRESS must be http:// or https://, a host and an optional port, such as http://jellyscale:8420" >&2
  exit 1
fi

mkdir -p "$(dirname "$proxy_conf")"
envsubst '${JELLYSCALE_ADDRESS}' < /etc/nginx/jellyscale.conf.template > "$proxy_conf"
exec nginx -g 'daemon off;'
