FROM postgres:17

HEALTHCHECK --interval=5s --timeout=5s --retries=10 \
  CMD ["pg_isready", "-h", "localhost"]
