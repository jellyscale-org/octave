# Serves one Octave Web release on port 8080, as a non-root user, with a read-only root filesystem allowed.
# Build it beside the archive:
#   cp octave-web-TAG.tar.gz web/release/ && docker build --build-arg ARCHIVE=octave-web-TAG.tar.gz web/release
# It needs no setting. To pass /api to jellyscale without an ingress, set JELLYSCALE_ADDRESS (see start.sh).
FROM nginxinc/nginx-unprivileged:1.30.6-alpine-slim@sha256:5d8bb9437d74a600ec5dbf90c035451c724dc33eac8d3a71078f6f8612c345f6
ARG ARCHIVE
ADD ${ARCHIVE} /srv/
COPY nginx.conf octave.conf jellyscale.conf.template /etc/nginx/
COPY --chmod=755 start.sh /usr/local/bin/octave-web
USER root
# Each "Name: value" line of the release's headers becomes an add_header, sent with errors too.
# The base image's start-up scripts and sample site go: the configuration is complete here.
RUN sed -E 's/^([^:]+): (.*)$/add_header \1 "\2" always;/' /srv/octave-web/headers > /etc/nginx/octave-headers.conf \
 && rm -rf /docker-entrypoint.sh /docker-entrypoint.d /etc/nginx/conf.d /etc/nginx/templates \
 && mkdir -p /var/cache/nginx/client_temp /var/cache/nginx/proxy_temp /var/cache/nginx/fastcgi_temp \
    /var/cache/nginx/uwsgi_temp /var/cache/nginx/scgi_temp \
 && chown -R 101:0 /var/cache/nginx
USER 101
ENTRYPOINT ["/usr/local/bin/octave-web"]
