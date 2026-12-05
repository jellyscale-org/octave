# Serves one Octave Web release and passes /api to jellyscale. Build it beside the archive:
#   cp octave-web-TAG.tar.gz web/release/ && docker build --build-arg ARCHIVE=octave-web-TAG.tar.gz web/release
# Run it with JELLYSCALE_ADDRESS set, such as http://jellyscale:8420; it listens on 8080.
FROM nginxinc/nginx-unprivileged:1.30.6-alpine-slim@sha256:5d8bb9437d74a600ec5dbf90c035451c724dc33eac8d3a71078f6f8612c345f6
ARG ARCHIVE
ADD ${ARCHIVE} /srv/
COPY default.conf.template /etc/nginx/templates/default.conf.template
USER root
# Each "Name: value" line of the release's headers becomes an add_header, sent with errors too.
RUN sed -E 's/^([^:]+): (.*)$/add_header \1 "\2" always;/' /srv/octave-web/headers > /etc/nginx/octave-headers.conf
USER 101
